package com.gregtechceu.gtceu.integration.recipeviewer.widgets;

import com.gregtechceu.gtceu.utils.FlyMovement;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import brachy.modularui.drawable.schema.BaseSchemaRenderer;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widgets.SchemaWidget;
import com.mojang.blaze3d.platform.InputConstants;
import org.joml.Vector3f;

/**
 * A structure scene the camera can fly through: while the mouse is over it, the player's movement keys move the
 * view forwards, backwards and sideways on the level, jump and sneak move it up and down, and sprint speeds it up.
 * Dragging still turns and pans it and scrolling still zooms. From the GTO edition's free camera in its structure
 * preview (b587e75d).
 */
public class FlyingSchemaWidget extends SchemaWidget {

    /** Blocks per second. */
    public static final float SPEED = 8;
    public static final float SPRINT_MULTIPLIER = 3;
    /** Longest frame counted, so a stall does not throw the camera away. */
    private static final float MAX_FRAME_SECONDS = 0.1f;

    private long lastFrame = -1;

    public FlyingSchemaWidget(BaseSchemaRenderer renderer) {
        super(renderer);
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        long now = System.nanoTime();
        float seconds = lastFrame < 0 ? 0 : Math.min((now - lastFrame) / 1e9f, MAX_FRAME_SECONDS);
        lastFrame = now;
        // a focused widget, such as a text field, takes the keys
        if (isHovering() && !context.isFocused() && seconds > 0) fly(seconds);
        super.draw(context, widgetTheme);
    }

    private void fly(float seconds) {
        var options = Minecraft.getInstance().options;
        float forward = axis(options.keyUp, options.keyDown);
        float strafe = axis(options.keyRight, options.keyLeft);
        float lift = axis(options.keyJump, options.keyShift);
        if (forward == 0 && strafe == 0 && lift == 0) return;

        Vector3f move = FlyMovement.direction(getSchemaRenderer().camera().getLookVec(new Vector3f()), forward, strafe, lift);
        float step = SPEED * seconds * (isDown(options.keySprint) ? SPRINT_MULTIPLIER : 1);
        getOffset().add(move.mul(step));
    }

    private static float axis(KeyMapping positive, KeyMapping negative) {
        return Mth.sign((isDown(positive) ? 1 : 0) - (isDown(negative) ? 1 : 0));
    }

    /** Key mappings are not updated while a screen is open, so this reads the key itself. */
    private static boolean isDown(KeyMapping mapping) {
        InputConstants.Key key = mapping.getKey();
        return key.getType() == InputConstants.Type.KEYSYM &&
                key.getValue() != InputConstants.UNKNOWN.getValue() &&
                InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key.getValue());
    }
}
