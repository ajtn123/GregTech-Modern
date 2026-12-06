package com.gregtechceu.gtceu.api.item.armor;

import net.minecraft.resources.Identifier;

/**
 * A worn armor layer, used to generate the equipment asset of a material's armor. It replaces the
 * {@code ArmorMaterial.Layer} that Minecraft 26.1 moved into client-side equipment assets.
 *
 * @param texture the texture, resolved like an equipment asset layer
 * @param suffix  a suffix appended to the texture path, or an empty string
 * @param dyeable whether the layer is tinted with the dye color
 */
public record ArmorLayer(Identifier texture, String suffix, boolean dyeable) {

    public ArmorLayer(Identifier texture) {
        this(texture, "", false);
    }
}
