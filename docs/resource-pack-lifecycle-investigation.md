# Minecraft 26.4.1 Resource-Pack Lifecycle Investigation

## Finding

The normal resource-pack menu path does **not** reload all resources merely
because the menu is opened. Closing it without changing the effective selected
pack IDs/order also does not start a resource-manager reload: vanilla compares
the saved resource-pack ID list with the newly selected list and calls
`Minecraft.reloadResourcePacks()` only when those lists differ.

No Helium code change is justified for suppressing an unchanged menu reload;
the no-op is already present in Minecraft 26.4.1. A distinct external-content
invalidation gap exists: repository refreshes from the menu's file watcher can
leave the active resource manager unchanged when pack IDs/order are unchanged.
The watcher does not provide enough public information to distinguish an
active pack's content change from an unselected pack-list change. This report
does not add a fragile Mixin to guess at that distinction.

## Traced lifecycle

### Opening and inspecting the screen

1. `OptionsScreen` creates `PackSelectionScreen`, passing the current
   `PackRepository`, a callback to `OptionsScreen.applyPacks`, and the
   resource-pack directory.
2. `PackSelectionScreen` constructs a `PackSelectionModel` and a directory
   watcher. Its constructor does not call `Minecraft.reloadResourcePacks()`
   or `PackRepository.reload()`.
3. Screen initialization builds and displays the available/selected lists and
   loads pack icons. These are screen/list/icon operations, not a full
   `ReloadableResourceManager` reload.
4. `PackSelectionScreen.tick` polls its watcher. Only a detected filesystem
   event schedules a repository/list refresh after a 20-tick debounce.

Thus merely opening the screen does not initiate a resource reload in the
inspected vanilla path.

### Closing and applying

1. `PackSelectionScreen.onClose()` calls `PackSelectionModel.commit()`.
2. `commit()` writes the model's selected order to `PackRepository`, then
   invokes the output callback.
3. `OptionsScreen.applyPacks(repository)` calls
   `Options.updateResourcePacks(repository)` and returns to the previous
   options screen.
4. `Options.updateResourcePacks` copies the old `resourcePacks` list, rebuilds
   it from selected non-fixed-position packs (preserving order), updates the
   incompatible-pack list, and saves options.
5. It calls `Minecraft.reloadResourcePacks()` only if the rebuilt
   `resourcePacks` list is not equal to the old list.

This comparison covers enabling/disabling packs and priority/order changes.
An unchanged selection does not call the full reload API. A changed
incompatible-pack list by itself does not satisfy this comparison.

### Directory refresh and external changes

- The screen watcher registers the resource-pack directory and directories
  found immediately inside it. It adds a watch for a newly created immediate
  child directory.
- A polled event sets the screen's reload countdown. When it expires,
  `PackSelectionScreen.reload()` calls
  `PackSelectionModel.findNewPacks()`.
- `findNewPacks()` calls `PackRepository.reload()`, which rediscovers
  repository packs and rebuilds the selected pack objects by ID. The screen
  then repopulates its lists.
- This operation refreshes repository discovery and screen state; it does not
  itself call `Minecraft.reloadResourcePacks()` or replace active resources.
- The watcher reports only that changes occurred, not which pack or content
  path changed. Its registrations are not recursively extended through
  arbitrary nested directories, so edits deep inside a folder-based pack may
  not be observed by this watcher.
- If a watched archive or pack directory changes while the screen is open but
  the selected ID/order list remains identical, the subsequent
  `Options.updateResourcePacks` comparison can skip the resource-manager
  reload. Active resources may therefore remain stale for that case. Changes
  made before the screen watcher starts are not tracked by this screen watcher.

An unselected pack being added or removed changes repository/list state but
does not necessarily change effective resources. Treating every watcher event
as a reason for a full reload would avoid some stale-resource cases but would
also reload for unselected-list changes.

### What a real reload does

`Minecraft.reloadResourcePacks()` enters the private reload flow. Unless an
existing pending reload is being deferred, that flow:

1. Reloads `PackRepository`.
2. `PackRepository.reload()` rediscovers available packs from its repository
   sources. `FolderRepositorySource` scans the pack directory's immediate
   entries and reads pack metadata for detected packs.
3. Opens the selected pack resources.
4. Creates a reload through `ReloadableResourceManager.createReload`, using a
   background resource-load executor and the client executor.
5. Shows the loading overlay and completes or rolls back through Minecraft's
   reload completion/failure handling.

`ReloadableResourceManager.createReload` closes the previous closeable
resource manager, creates a `MultiPackResourceManager` for the newly opened
packs, and passes its registered listeners to `SimpleReloadInstance`. The
reload instance schedules listener preparation on the background executor and
listener application on the client executor, with preparation barriers
preserving listener dependencies. Fabric listeners are integrated into this
listener lifecycle; bypassing a real reload would also bypass their normal
prepare/apply callbacks. Explicit Minecraft or mod calls to
`Minecraft.reloadResourcePacks()` are separate from the options-screen
comparison and remain real reload requests.

## Resource-loading optimization assessment

The source establishes the stages below, but no stage timings or allocation
profiles were captured:

| Stage | Source path | Evidence still needed |
|---|---|---|
| Pack discovery and metadata | `PackRepository.reload` -> repository sources -> `FolderRepositorySource` / `Pack.readMetaAndCreate` | Wall time, number of entries and packs, metadata reads, bytes and allocations. |
| Opening packs and indexing resources | `PackRepository.openAllSelected` -> `MultiPackResourceManager` | Pack-open time, file/ZIP access, resource count, duplicate/overridden resource work. |
| Listener preparation | `SimpleReloadInstance` background executor and each listener's `prepare` work | Per-listener duration, thread utilization, JSON/metadata parsing, image/texture decode, allocation and GC. |
| Listener application | `SimpleReloadInstance` client executor and listener barriers | Per-listener main-thread time, frame stalls, ordering dependencies. |

Preparation can use the background executor, but the listener barrier and
client-executor application sequence are part of reload correctness. No
listener parallelism, parsing cache, identifier cache, or resource-object reuse
was added. Reload listeners supplied by mods may retain generation-bound
objects, and the previous manager is closed during a real reload; reusing
objects from its resource generation without a listener-specific invalidation
contract would be unsafe.

No before/after reload-time or allocation result is available. The next
resource-loading optimization should be selected from a JFR allocation/CPU
recording and per-listener reload timings, not from assumptions about JSON,
textures, or pack discovery. Record at least three equivalent real reloads
before and after any later change.

## Safety assessment

- No change was made to `Minecraft.reloadResourcePacks()` or the resource
  manager. Explicit requests and listener semantics are therefore untouched.
- The existing options comparison already avoids unnecessary reloads for an
  unchanged selected ID/order list.
- A general fix for external content changes needs to know whether a change
  affects a currently selected pack, and whether it changes active content
  rather than only the available-pack listing.
- The screen watcher exposes a boolean change result, not affected paths or
  pack identities. The public `Pack`/`PackLocationInfo` data exposes identity
  and source metadata, not a content generation or a portable filesystem
  location for arbitrary mod-provided pack implementations.
- Forcing reload after every watcher refresh would be safe against stale
  active resources for observed events, but would reload when only an
  unselected pack is added/removed. It still would not cover unobserved nested
  or pre-screen changes.
- A targeted Mixin/accessor or a persistent, recursive invalidation tracker
  could provide stronger coverage, but it needs lifecycle, overflow, custom
  pack-source, and selected-pack matching behavior. Implementing one without
  that design and runtime tests would be fragile and could either miss changes
  or introduce redundant reloads.

Accordingly, no reload-suppression Mixin or content cache was added. The
external invalidation gap is recorded for a dedicated implementation decision.

## Tests and measurements

- Source-level verification: unchanged selected IDs/order do not call the
  full reload API; changed IDs/order do.
- Runtime menu interaction tests were not performed. The prior available
  environment could not reliably interact with the SDL Wayland game window.
- No reload timing, allocation, or listener-duration measurements were
  collected. This investigation establishes call paths, not reload performance.
- No regression test was added because this phase introduces no runtime
  behavior. A future invalidation implementation should test unchanged menu
  close, enable/disable, order changes, added/removed packs, archive edits,
  nested folder-pack edits, edits before opening the screen, reload failure,
  and execution of Fabric/mod listeners on real reloads.

## Recommended next work

Do not optimize the unchanged-menu path; vanilla already gates it. Before
changing external-pack invalidation, decide on an explicit invalidation source
that can distinguish active pack content from repository-list changes and
covers nested folder packs. Then test that mechanism with real file-backed,
mod-provided, and downloaded packs. Separately profile genuine reload stages
before adding resource parsing or metadata caches. The rendering pipeline
investigation remains in
[native-rendering-pipeline-investigation.md](./native-rendering-pipeline-investigation.md).
