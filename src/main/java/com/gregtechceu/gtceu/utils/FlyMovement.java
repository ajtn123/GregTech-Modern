package com.gregtechceu.gtceu.utils;

import org.joml.Vector3f;

/**
 * Creative-flight style movement for a free camera: forward and strafe stay on the level whatever the pitch, lift is
 * straight up.
 */
public final class FlyMovement {

    private FlyMovement() {}

    /**
     * The direction to move in, of length 1 unless all inputs are 0.
     *
     * @param look    the camera's look direction
     * @param forward 1 forwards, -1 backwards
     * @param strafe  1 right, -1 left
     * @param lift    1 up, -1 down
     */
    public static Vector3f direction(Vector3f look, float forward, float strafe, float lift) {
        Vector3f flat = new Vector3f(look.x, 0, look.z);
        if (flat.lengthSquared() < 1e-6f) flat.set(0, 0, 1);
        flat.normalize();
        Vector3f right = new Vector3f(-flat.z, 0, flat.x);
        Vector3f move = flat.mul(forward).add(right.mul(strafe)).add(0, lift, 0);
        float length = move.length();
        return length < 1e-6f ? move.zero() : move.div(length);
    }
}
