package com.frank1o3.heliumredux.render;

/** Capability levels for future GPU batching paths; these are not performance rankings. */
public enum GraphicsCapabilityTier {
    BASELINE,
    MULTI_DRAW,
    INDIRECT_BATCHING;

    public static GraphicsCapabilityTier from(
            boolean multiDrawDirectInterleaved,
            boolean multiDrawDirectSeparate,
            int maxMultiDrawDirectInterleavedDrawCount,
            boolean multiDrawIndirect,
            boolean drawIndirect,
            int maxDrawIndirectDrawCount,
            boolean multiDrawIndirectHasKnownIssues
    ) {
        if (multiDrawIndirect
                && drawIndirect
                && maxDrawIndirectDrawCount > 1
                && !multiDrawIndirectHasKnownIssues) {
            return INDIRECT_BATCHING;
        }
        if (multiDrawDirectSeparate
                || (multiDrawDirectInterleaved && maxMultiDrawDirectInterleavedDrawCount > 1)) {
            return MULTI_DRAW;
        }
        return BASELINE;
    }
}
