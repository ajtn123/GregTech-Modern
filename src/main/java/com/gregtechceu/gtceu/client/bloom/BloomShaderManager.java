package com.gregtechceu.gtceu.client.bloom;

import lombok.experimental.UtilityClass;

/**
 * Bloom's shader state. Bloom waits for a port to the 26.1 renderer, so it is never active: bloom renders fall
 * back to their normal rendering, and bloom tickets are not registered.
 * <p>
 * The 1.21.1 implementation (post chain, bloom target and shaders) is in the git history of this file.
 */
@UtilityClass
public class BloomShaderManager {

    public static boolean isBloomActive() {
        return false;
    }

    public static boolean isBloomAvailable() {
        return false;
    }
}
