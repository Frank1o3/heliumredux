# Minecraft 26.4.1 Native Rendering Pipeline Investigation

## Executive summary

This began as a source-level investigation of Minecraft 26.4.1's chunk
rendering and buffer-upload path. Follow-up client smoke tests confirmed
standalone Vulkan startup and Iris's OpenGL fallback, but no code or rendering
behavior was changed and no controlled performance capture was obtained.

The mapped client implementation exposes useful built-in chunk metrics and
profiler zones, but no controlled runtime capture was obtained. Consequently,
there are **no measured bottlenecks or performance rankings** in this report:
the findings below are structural candidates, not demonstrated frame-time or
memory regressions.

The strongest candidate for the next measurement is chunk-worker backpressure
when the shared staging buffer is full. A worker retries the append in a
`Thread.onSpinWait()` loop until the render thread drains staged uploads. This
is explicit CPU work, but its frequency and duration are unknown. Profile it
externally before changing the synchronization or staging design.

## Scope and evidence

- Inspected Minecraft 26.4.1 mapped client bytecode, including
  `LevelRenderer`, `SectionRenderDispatcher`, `SectionTaskDynamicQueue`,
  `SectionCompiler`, `SectionBufferBuilderPool`, `UberGpuBuffer`, and the
  client metrics sampler provider.
- Used source structure and profiler labels to identify observable stages.
  Findings about cost are not inferred from bytecode shape alone.
- Earlier startup observations in this worktree identified an Intel HD
  Graphics 4600 using Vulkan 1.2.363 with Mesa 26.3.1. Mesa reported incomplete
  Haswell Vulkan support. These are environment observations, **not benchmark
  measurements**.
- The current options observed earlier were render distance 8, simulation
  distance 6, and `prioritizeChunkUpdates: 0`.
- A repeatable in-world profiling capture was not obtained. The standalone
  smoke test loaded a temporary world, but there was no controlled camera route
  or comparable baseline. No rebuild counts, upload sizes, frame-time
  percentiles, or memory comparisons are reported.

## Pipeline map

```text
LevelRenderer.compileSections
  -> RenderSection.compileAsync / compileSync
  -> SectionRenderDispatcher.schedule
  -> SectionTaskDynamicQueue.add / poll (camera-distance priority)
  -> SectionRenderDispatcher.runTask
       -> acquire SectionBufferBuilderPack
       -> CompileTask.doTask
            -> SectionCompiler.compile
            -> produce per-layer mesh data and block-entity results
            -> addSectionBuffersToUberBuffer
                 -> shared copyLock
                 -> StagingBuffer.tryAppend
       -> clear/discard and release builder pack
       -> schedule next worker task

Render thread:
  SectionRenderDispatcher.uploadTerrainBuffersToGpu
    -> one command encoder and staging uploader
    -> upload staged vertex/index allocations across terrain layers
    -> UberGpuBuffer TLSF allocations / lazy GPU heaps

LevelRenderer.prepareChunkRenders / prepareChunkRendersIndirect
  -> collect section draw groups and issue terrain rendering
```

### Scheduling and rebuilds

- `LevelRenderer.compileSections` consumes dirty section updates. Depending on
  the update priority and distance, work can be compiled synchronously or
  submitted asynchronously.
- `RenderSection` keeps atomic current compile/resort task references and
  cancels superseded work. This is an important safeguard against duplicate or
  stale rebuild results.
- `SectionTaskDynamicQueue` synchronizes `add` and `poll`. Polling scans queued
  work to select nearby tasks and applies a recompile quota; cancelled entries
  are removed. A changing camera position makes a simple fixed-priority queue
  an unsafe drop-in replacement.
- `SectionRenderDispatcher.runTask` obtains a builder pack, runs the task,
  returns the pack, and schedules more work. If the pool has no available pack,
  the task is requeued.
- `CompileTask` records `startTimeNs` when constructed and passes it into the
  compiled mesh. That timestamp can support task-age instrumentation, but the
  vanilla metrics do not expose queue-wait duration separately.

### Mesh generation

- `CompileTask.doTask` wraps `SectionCompiler.compile` in the `Compile Section`
  profiler zone.
- The compiler produces per-layer mesh data, block-entity results, and
  translucency information. Compiled layer buffers are then submitted to the
  shared staging path.
- The built-in profiler can therefore show aggregate time spent in the compile
  zone, but it does not by itself provide per-task p50/p95, queue wait, or
  allocation-by-task data.
- Caching compiler intermediates would need careful invalidation for changed
  blocks, model/resource reloads, and modded block renderers. No evidence
  currently establishes that such caching would pay off.

### Buffers, uploads, and synchronization

- `SectionRenderDispatcher` creates a shared staging buffer with a size capped
  by a device limit and 64 MiB. `UberGpuBuffer` uses TLSF allocators for
  section allocations and creates GPU heaps lazily when existing heaps cannot
  fit a staged allocation. Completely free heaps can be closed during upload
  processing.
- `uploadTerrainBuffersToGpu` creates one command encoder/uploader and drains
  staged vertex and index allocations across the terrain layers. This already
  batches uploads; replacing it with a new upload path is not justified by the
  source inspection.
- `UberGpuBuffer.uploadStagedAllocations` has profiler zones named
  `uploadStagedAllocations` and `createNewHeap`. Their occurrence and duration
  are measurable in a profiler capture; bytes uploaded and retained heap
  capacity are not directly included in the identified client metrics.
- **Staging backpressure candidate:** `StagingBuffer.tryAppend` can fail when
  capacity is unavailable. The section-worker path returns failure and retries
  from `CompileTask.doTask`, calling `Thread.onSpinWait()` off the render
  thread. The render-thread path can upload staged buffers to make room. This
  makes the worker retry loop a concrete synchronization/CPU measurement
  target, but does not establish that it is frequent or costly in normal play.
- `copyLock` coordinates staging and section-mesh ownership. Any change to
  retries, deferred uploads, or cancellation must preserve lock ordering,
  upload callbacks, and mesh-buffer lifetime.

### CPU buffer-pool memory

- The three terrain-layer builder capacities are 4 MiB, 4 MiB, and 0.75 MiB:
  a nominal 8.75 MiB per `SectionBufferBuilderPack`.
- `SectionBufferBuilderPool.allocate` caps the requested pack count using
  30% of `Runtime.maxMemory()` divided by the pack capacity, with at least one
  pack. It catches allocation failure and reduces the attempted pool size.
- `GameRenderer` requests `Runtime.availableProcessors()` packs when creating
  `RenderBuffers`. The pool caps this request using the formula above, then
  may allocate fewer packs after an allocation failure. This is a requested
  pool size, not proof of the actual worker-thread count or number of packs
  allocated at runtime.
- This is a **CPU-side mesh-builder pool policy**, not a GPU memory budget.
  Pool capacity is not equivalent to measured resident memory. The requested
  and actual pack counts, worker utilization, and native allocation behavior
  should be recorded in a runtime capture before proposing a change.

### Per-frame section rendering

- `LevelRenderer` has direct and indirect chunk-preparation paths and gathers
  section draw groups before terrain rendering.
- The source establishes that there is per-frame collection and grouping work,
  but not that it is a CPU bottleneck or a meaningful source of allocation
  pressure.
- Minecraft's renderer already batches section geometry in shared per-layer
  buffers. Any further batching or culling must avoid duplicating work already
  provided by Sodium and must preserve translucent ordering and visual output.

## Metrics and profiling

### Available without Helium instrumentation

The client metrics sampler provider includes:

- `totalChunks`
- `renderedChunks`
- `lastViewDistance`
- `freeBufferCount`
- `compileQueueSize`
- `gpuUtilization`

`Minecraft.debugClientMetricsStart` controls the metrics capture. The
identified active recorder has a 10-second maximum profiling duration.
`Compile Section`, `uploadStagedAllocations`, and `createNewHeap` profiler
zones provide additional stage-level evidence.

These are useful for time-series comparisons, but they do not directly report
rebuild counts and durations per task, queue-wait time, staged bytes, append
retry counts, GPU heap bytes, or frame-time p50/p95.

### External measurements for a defensible decision

Use Spark or JFR rather than adding a Helium profiler. Sample section-worker
stacks for sustained `Thread.onSpinWait()` time, correlate those samples with
Minecraft's `Compile Section`, `uploadStagedAllocations`, and `createNewHeap`
zones, and record the built-in queue/chunk/buffer metrics. JFR allocation and
thread-state events can distinguish allocation pressure and worker waiting.
These tools will not report exact failed-append counts or per-task queue wait;
do not infer those values from aggregate profiles. Use GPU timing only when the
active backend exposes it reliably, and do not infer GPU saturation from CPU
samples alone.

## Candidate bottlenecks (not yet impact-ranked)

| Candidate | Source evidence | What would demonstrate impact | Compatibility and risk |
|---|---|---|---|
| Staging-buffer backpressure | Failed append can retry with `Thread.onSpinWait()` on a section worker. | JFR/Spark worker CPU samples in the retry loop correlated with upload-zone time and frame-time spikes. Exact failed-append counts require code instrumentation and are not currently exposed. | Deferred staging can retain more CPU mesh data. Preserve bounded memory, task cancellation, render-thread upload ownership, and callback lifetimes. |
| Queue scanning and synchronization | Synchronized queue polling scans pending work and removes cancelled tasks. | Queue-depth distribution, poll duration, lock contention, cancellation rate, and worker idle time. | Priority depends on the current camera; changes can delay nearby work or alter rebuild order. |
| Mesh compilation and allocation | `Compile Section` includes compiler work; per-layer output is built before staging. | Repeated profiles separating compiler CPU time, allocation/GC, and rebuild frequency. | Caches risk stale output after resource reloads or modded block/model changes. |
| GPU heap growth and upload work | Heap creation and staged upload have profiler zones; heap allocations are demand-driven. | Heap count/bytes, create/destroy churn, staged bytes, upload duration, and backend memory-budget data. | GPU allocation behavior differs by backend and driver; retain a generic fallback and test Vulkan and non-Vulkan paths. |
| Per-frame section grouping | Direct/indirect chunk preparation builds draw groups. | Render-thread CPU samples and allocation data attributed to preparation, at fixed visibility and scene conditions. | Changes can affect draw ordering, culling correctness, translucent rendering, and Sodium compatibility. |

There is not enough runtime evidence to order these by demonstrated impact.
The staging retry is the clearest source-level inefficiency to investigate
first, not a confirmed highest-cost bottleneck.

## Recommended next step

**Profile staging-buffer backpressure externally, then change it only if
material.** If Spark/JFR shows section workers spending sustained CPU in the
retry loop during upload stalls, evaluate a bounded wait/backoff or deferred
staging approach. Preserve cancellation and upload ownership, and cap any
retained mesh data. Do not add profiling infrastructure or change the retry
path based only on source inspection.

Do not change queue data structures, mesh caching, or GPU heap policy before
their corresponding measurements. This recommendation identifies the best
next investigation target; it is not a claim that the optimization has already
been proven or implemented.

## Repeatable test plan

1. Use the same saved world, fixed camera route/viewpoint, render and simulation
   distances, graphics settings, shader state, and workload duration. Record
   game commit/mod list, Java version and heap, CPU, GPU/device identifiers,
   driver, rendering backend, display resolution, and power state.
2. Warm the world and shader/pipeline caches consistently before captures.
   Separate a stationary visibility/rendering run from a repeatable movement
   route that triggers chunk rebuilds. Repeat each capture at least three
   times.
3. Capture vanilla/no-Helium, Helium standalone, and Helium with Sodium as
   separate configurations. Confirm Sodium is absent in the standalone run;
   in the Sodium run, verify the adapter activates and do not attribute
   Sodium-owned work to Helium.
4. For each run, record the available chunk/queue/buffer metrics, built-in
   profiler zones, external Spark/JFR CPU and allocation samples, and frame-time
   distribution. Report p50/p95 only from actual frame-time samples; do not
   convert synthetic microbenchmarks into FPS claims.
5. Run native Vulkan separately and record the selected device/backend and
   Vulkan driver. Test Iris Vulkan with and without a shader pack as a separate
   compatibility workload. Also test a non-Vulkan backend where available;
   shared Minecraft APIs do not prove backend-equivalent performance.
6. For unavailable devices, use simulated capability profiles only for
   correctness and fallback selection tests. Label these as simulated and
   do not report them as hardware benchmarks.
7. Check visual correctness after movement and resource reload: chunk meshes,
   translucent surfaces, block entities, culling boundaries, and shader output.

## Results and limitations

- **Measured chunk rebuild frequency/duration:** not captured.
- **Queue wait and worker utilization:** not captured.
- **Mesh-generation duration and allocation pressure:** not captured.
- **Buffer allocation/upload frequency and upload bytes:** not captured.
- **Frame-time p50/p95 or GPU/CPU-bound attribution:** not captured.
- **Vanilla vs standalone vs Sodium comparison:** not captured in this phase.
- **Native Vulkan / Iris visual and performance comparison:** smoke tests
  confirmed standalone Vulkan startup and Iris+Sodium fallback to OpenGL after
  the missing-feature rejection. No Iris Vulkan shader-pack test, visual
  correctness inspection, or performance comparison was captured.
- **Hardware coverage:** the earlier startup environment was Intel HD Graphics
  4600 with Mesa Vulkan. No measured results are available for Intel UHD/Iris,
  AMD integrated graphics, or discrete GPUs. Capability-profile simulations
  are not physical-device results.
- **Vulkan scope:** the inspected Minecraft code uses generic device, command
  encoder, and buffer APIs. The findings do not establish that a Vulkan-only
  optimization is needed or that a native Vulkan-specific path has been
  exercised.

No separate Helium Vulkan backend is justified by this investigation. The
current evidence instead supports collecting measurements on Minecraft's
existing renderer before considering any architectural expansion.
