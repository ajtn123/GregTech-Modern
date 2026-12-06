package com.gregtechceu.gtceu.client.util;

/**
 * GT models mark the tinted layers of emissive faces with tint index {@code -(layer + 101)}. Up to 1.21.1 these
 * reached the block and item color handlers, which treated them like {@code layer}. In 26.1 the tint index is a
 * position in the list of tint sources, so these indices must be normalized when models are read or quads baked.
 */
public final class TintIndices {

    private TintIndices() {}

    /**
     * @return {@code layer} for an emissive layer index {@code -(layer + 101)}; any other index unchanged
     */
    public static int normalize(int tintIndex) {
        return tintIndex <= -101 ? -tintIndex - 101 : tintIndex;
    }
}
