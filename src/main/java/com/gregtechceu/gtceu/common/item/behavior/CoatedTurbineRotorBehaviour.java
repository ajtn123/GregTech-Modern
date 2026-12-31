package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.item.component.IEnchantableItem;
import com.gregtechceu.gtceu.api.item.datacomponents.RotorCoating;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.turbineBlade;

/**
 * A turbine rotor with a coating, from the GTO edition (bf08e3877, d4e313050, 4ee855cf7, b9fa15715). The coating
 * recipes and the magical materials come from GTOCore.
 * <p>
 * Let A be the rotor's maximum durability and B that of a plain rotor of the coating material. The coating can take
 * {@code 4 * max(min(B - A, B / 2), B / 10)} damage.
 * <ul>
 * <li>An ordinary coating takes each bit of wear instead of the rotor with a 95% chance, until it is worn out.</li>
 * <li>A {@linkplain MaterialFlags#MAGICAL magical} coating does not protect the rotor. It adds 30% of the coating's
 * own rotor efficiency and power above 100%, and wears along with the rotor. Unbreaking (up to III) reduces that wear,
 * Efficiency adds 10% efficiency per level and Power 5% power per level (up to V each), as separate multipliers.
 * Mending lets a large turbine repair the rotor with experience fluid, as GTOCore's turbines do.</li>
 * </ul>
 * A worn-out coating comes off, leaving a plain rotor with the same damage.
 */
public class CoatedTurbineRotorBehaviour extends TurbineRotorBehaviour implements IEnchantableItem {

    /** The durability each level of Mending restores at once. */
    public static final int MENDING_PER_LEVEL = 10;
    /** The experience fluid, in mB, that restores one durability: ten times what Mending costs a tool. */
    public static final int MENDING_FLUID = 100;

    /** The coating a rotor without coating data is treated as having. */
    private static Material defaultCoating() {
        return GTMaterials.Neutronium.value();
    }

    private final RandomSource random = RandomSource.create();

    public static @Nullable CoatedTurbineRotorBehaviour getCoatedBehaviour(ItemStack stack) {
        return getBehaviour(stack) instanceof CoatedTurbineRotorBehaviour coated ? coated : null;
    }

    /**
     * Coats the rotor and sets the coating's maximum durability. Keeps any damage the coating already has.
     */
    public static void setCoatMaterial(ItemStack stack, Material coating) {
        var behaviour = getCoatedBehaviour(stack);
        if (behaviour == null) return;
        int bonus = getRotorMaxDurability(coating);
        int original = behaviour.getPartMaxDurability(stack);
        int result = Math.min(bonus, original + bonus / 2) - original;
        int damage = behaviour.getCoatDamage(stack);
        stack.set(GTDataComponents.ROTOR_COATING, new RotorCoating(coating, damage, 4 * Math.max(result, bonus / 10)));
    }

    /** The maximum durability of a plain rotor of the material. */
    public static int getRotorMaxDurability(Material material) {
        var property = material.getProperty(PropertyKey.ROTOR);
        return property == null ? -1 : 800 * (int) Math.pow(property.getDurability(), 0.65);
    }

    public static Material getCoatMaterial(ItemStack stack) {
        var coating = stack.get(GTDataComponents.ROTOR_COATING);
        if (coating == null || !coating.material().hasProperty(PropertyKey.INGOT)) return defaultCoating();
        return coating.material();
    }

    public static boolean isCoatingMagical(ItemStack stack) {
        return getCoatMaterial(stack).hasFlag(MaterialFlags.MAGICAL);
    }

    public int getCoatDamage(ItemStack stack) {
        var coating = stack.get(GTDataComponents.ROTOR_COATING);
        return coating == null ? 0 : coating.damage();
    }

    public int getCoatMaxDamage(ItemStack stack) {
        var coating = stack.get(GTDataComponents.ROTOR_COATING);
        return coating == null ? 0 : coating.maxDamage();
    }

    public void setCoatDamage(ItemStack stack, int damage) {
        var coating = stack.get(GTDataComponents.ROTOR_COATING);
        stack.set(GTDataComponents.ROTOR_COATING, coating == null ?
                new RotorCoating(defaultCoating(), damage, 0) : coating.withDamage(damage));
    }

    // Magical coating bonuses

    public int getRotorBonusEfficiency(ItemStack stack) {
        if (!isCoatingMagical(stack)) return 0;
        var property = getCoatMaterial(stack).getProperty(PropertyKey.ROTOR);
        return property == null ? 0 : (int) ((property.getEfficiency() - 100) * 0.3f);
    }

    public int getRotorBonusPower(ItemStack stack) {
        if (!isCoatingMagical(stack)) return 0;
        var property = getCoatMaterial(stack).getProperty(PropertyKey.ROTOR);
        return property == null ? 0 : (int) ((property.getPower() - 100) * 0.3f);
    }

    public double getEnchBonusEfficiency(ItemStack stack) {
        return isCoatingMagical(stack) ? Math.min(enchantmentLevel(stack, Enchantments.EFFICIENCY), 5) * 0.1 : 0;
    }

    public double getEnchBonusPower(ItemStack stack) {
        return isCoatingMagical(stack) ? Math.min(enchantmentLevel(stack, Enchantments.POWER), 5) * 0.05 : 0;
    }

    private static int enchantmentLevel(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        for (var entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(enchantment)) return entry.getIntValue();
        }
        return 0;
    }

    @Override
    public int getRotorEfficiency(ItemStack stack) {
        return (int) ((super.getRotorEfficiency(stack) + getRotorBonusEfficiency(stack)) *
                (1.0 + getEnchBonusEfficiency(stack)));
    }

    @Override
    public int getRotorPower(ItemStack stack) {
        return (int) ((super.getRotorPower(stack) + getRotorBonusPower(stack)) * (1.0 + getEnchBonusPower(stack)));
    }

    /** Only a magical coating makes use of enchantments, and only of these. */
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return isCoatingMagical(stack) && (enchantment.is(Enchantments.EFFICIENCY) ||
                enchantment.is(Enchantments.POWER) || enchantment.is(Enchantments.UNBREAKING) ||
                enchantment.is(Enchantments.MENDING));
    }

    /** The durability Mending would restore now; 0 without Mending, without wear or with an ordinary coating. */
    public int getMendingRepair(ItemStack stack) {
        if (!isCoatingMagical(stack)) return 0;
        return Math.min(enchantmentLevel(stack, Enchantments.MENDING) * MENDING_PER_LEVEL,
                Math.max(getPartDamage(stack), getCoatDamage(stack)));
    }

    /** Restores durability to both the rotor and its coating. */
    public void repair(ItemStack stack, int amount) {
        super.setPartDamage(stack, Math.max(0, getPartDamage(stack) - amount));
        setCoatDamage(stack, Math.max(0, getCoatDamage(stack) - amount));
    }

    // Wear

    /**
     * Shares wear that did not break the rotor between the coating and the rotor; see the class description.
     *
     * @param resultDamage the rotor's new total damage, not the added damage
     */
    @Override
    public void setPartDamage(ItemStack stack, int resultDamage) {
        int added = resultDamage - getPartDamage(stack);
        if (isCoatingMagical(stack)) {
            int unbreaking = Math.min(enchantmentLevel(stack, Enchantments.UNBREAKING), 3);
            added = (int) Math.ceil(added * (1.0f / (unbreaking + 1)));
            setCoatDamage(stack, getCoatDamage(stack) + added);
            super.setPartDamage(stack, getPartDamage(stack) + added);
            return;
        }
        if (added > 0 && getCoatDamage(stack) < getCoatMaxDamage(stack) && random.nextInt(100) < 95) {
            setCoatDamage(stack, Math.min(getCoatDamage(stack) + added, getCoatMaxDamage(stack)));
            return;
        }
        super.setPartDamage(stack, resultDamage);
    }

    /** Wears the rotor, then strips a worn-out coating, leaving a plain rotor with the same damage. */
    @Override
    public ItemStack applyRotorDamage(ItemStack stack, int damageApplied) {
        var result = super.applyRotorDamage(stack, damageApplied);
        if (!result.isEmpty() && getCoatDamage(result) >= getCoatMaxDamage(result)) {
            var plain = GTItems.TURBINE_ROTOR.asStack();
            var behaviour = getBehaviour(plain);
            if (behaviour != null) {
                behaviour.setPartMaterial(plain, getPartMaterial(result));
                behaviour.setPartDamage(plain, getPartDamage(result));
            }
            return plain;
        }
        return result;
    }

    // Display

    @Override
    public @Nullable Component getItemName(ItemStack stack) {
        return Component.translatable(stack.getItem().getDescriptionId(), getCoatMaterial(stack).getLocalizedName(),
                getPartMaterial(stack).getLocalizedName());
    }

    @Override
    public void fillItemCategory(Item item, CreativeModeTab category, NonNullList<ItemStack> items) {
        // One of each rotor, with the coating a rotor without coating data is treated as having
        for (Material material : GTRegistries.MATERIALS) {
            if (material == defaultCoating() || !material.shouldGenerateRecipesFor(turbineBlade) ||
                    !material.hasProperty(PropertyKey.INGOT)) {
                continue;
            }
            var stack = new ItemStack(item);
            setPartMaterial(stack, material);
            setCoatMaterial(stack, defaultCoating());
            items.add(stack);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, context, tooltip, isAdvanced);
        boolean magical = isCoatingMagical(stack);
        tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.coating_durability",
                FormattingUtil.formatNumbers(getCoatMaxDamage(stack) - getCoatDamage(stack)),
                        FormattingUtil.formatNumbers(getCoatMaxDamage(stack)))
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.coating",
                getCoatMaterial(stack).getLocalizedName()));
        if (magical) {
            // How the efficiency and power above are made up
            tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.efficiency_formula",
                    formula(super.getRotorEfficiency(stack), getRotorBonusEfficiency(stack),
                            1 + getEnchBonusEfficiency(stack))));
            tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.power_formula",
                    formula(super.getRotorPower(stack), getRotorBonusPower(stack), 1 + getEnchBonusPower(stack))));
            int unbreaking = Math.min(enchantmentLevel(stack, Enchantments.UNBREAKING), 3);
            if (unbreaking > 0) {
                tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.coating.ench.unbreaking",
                        FormattingUtil.formatNumber2Places(100f / (unbreaking + 1))));
            }
        }
        if (!GTUtil.isShiftDown()) {
            tooltip.add(Component.translatable("gtceu.tooltip.hold_shift"));
            return;
        }
        String suffix = magical ? ".magic" : "";
        for (int line = 0; line < 3; line++) {
            tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.coating.tooltip." + line + suffix));
        }
        if (magical) {
            for (int line = 3; line < 9; line++) {
                tooltip.add(Component.translatable("metaitem.tool.tooltip.rotor.coating.tooltip." + line + suffix));
            }
        }
    }

    /** {@code (base + bonus) × multiplier}, showing only the parts that apply. */
    private static MutableComponent formula(int base, int bonus, double multiplier) {
        var text = Component.literal(base + "%").withStyle(ChatFormatting.GRAY);
        if (bonus != 0) text.append(Component.literal(" + " + bonus + "%").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (multiplier != 1) {
            text.append(Component.literal(" × " + FormattingUtil.formatNumber2Places(multiplier * 100) + "%")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        return text;
    }
}
