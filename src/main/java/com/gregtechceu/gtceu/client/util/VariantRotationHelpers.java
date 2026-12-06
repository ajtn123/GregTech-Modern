package com.gregtechceu.gtceu.client.util;

import com.google.common.base.Preconditions;
import com.mojang.math.OctahedralGroup;
import com.mojang.math.Quadrant;

/**
 * Converts GT's old blockstate rotations to vanilla ones.
 * <p>
 * GT's {@code gtceu:z} variant rotation applied Z first, then X, then Y. 26.1 variants support {@code z} themselves,
 * but apply X first, then Y, then Z. {@link #toVanillaAngles} finds the vanilla angles for the same rotation.
 */
public final class VariantRotationHelpers {

    private static final Quadrant[] QUADRANTS = Quadrant.values();
    private static final int[][] VANILLA_ANGLES = new int[OctahedralGroup.values().length][];

    static {
        // prefer the angles with the fewest rotations, to keep x/y-only rotations as they were
        for (int z = 0; z < 4; z++) {
            for (int x = 0; x < 4; x++) {
                for (int y = 0; y < 4; y++) {
                    OctahedralGroup group = Quadrant.fromXYZAngles(QUADRANTS[x], QUADRANTS[y], QUADRANTS[z]);
                    if (VANILLA_ANGLES[group.ordinal()] == null) {
                        VANILLA_ANGLES[group.ordinal()] = new int[] { x * 90, y * 90, z * 90 };
                    }
                }
            }
        }
    }

    private VariantRotationHelpers() {}

    /**
     * @return the rotation GT's old variant angles describe: Z first, then X, then Y
     */
    public static OctahedralGroup legacyRotation(int xRot, int yRot, int zRot) {
        return quadrant(yRot).rotationY.compose(quadrant(xRot).rotationX.compose(quadrant(zRot).rotationZ));
    }

    /**
     * @return the vanilla {@code {x, y, z}} variant angles for GT's old variant angles
     */
    public static int[] toVanillaAngles(int xRot, int yRot, int zRot) {
        return VANILLA_ANGLES[legacyRotation(xRot, yRot, zRot).ordinal()].clone();
    }

    private static Quadrant quadrant(int angle) {
        angle = Math.floorMod(angle, 360);
        Preconditions.checkArgument(angle % 90 == 0, "Invalid rotation: %s", angle);
        return QUADRANTS[angle / 90];
    }
}
