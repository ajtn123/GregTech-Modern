package com.gregtechceu.gtceu.api.item.tool;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ToolMaterial;


/**
 * The tool tier of a material. Minecraft 26.1 replaced the {@code Tier} interface with the {@link ToolMaterial} record;
 * {@link #toToolMaterial()} converts to it.
 */
public class MaterialToolTier {

    public final Material material;

    public final ToolProperty property;

    public MaterialToolTier(Material material) {
        this.material = material;
        if (!material.hasProperty(PropertyKey.TOOL)) {
            throw new IllegalArgumentException("material %s hasn't got Tool Property".formatted(material));
        }
        this.property = material.getProperty(PropertyKey.TOOL);
    }

    public int getUses() {
        return property.getDurability() * property.getDurabilityMultiplier();
    }

    public float getSpeed() {
        return property.getHarvestSpeed();
    }

    public float getAttackDamageBonus() {
        return property.getAttackDamage();
    }

    public TagKey<Block> getIncorrectBlocksForDrops() {
        return CustomTags.INCORRECT_TOOL_TIERS[property.getHarvestLevel()];
    }

    public int getEnchantmentValue() {
        return property.getEnchantability();
    }

    /**
     * GT tools are repaired through their own recipes, so the repair tag is never used for them.
     */
    public ToolMaterial toToolMaterial() {
        return new ToolMaterial(getIncorrectBlocksForDrops(), getUses(), getSpeed(), getAttackDamageBonus(),
                getEnchantmentValue(), ChemicalHelper.getTag(TagPrefix.ingot, material));
    }
}
