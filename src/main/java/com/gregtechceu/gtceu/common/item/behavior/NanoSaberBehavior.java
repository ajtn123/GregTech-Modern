package com.gregtechceu.gtceu.common.item.behavior;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.item.component.IEnchantableItem;
import com.gregtechceu.gtceu.api.item.component.IItemAttributes;
import com.gregtechceu.gtceu.api.item.component.IItemComponent;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The Nano Saber in four grades, from the GTO edition (3a6ba0234). Grades I to IV run at MV, EV, LuV and UV.
 * <ul>
 * <li>Capacity: one amp of its voltage for 1, 3, 9 or 27 hours. It charges at up to 16 A.</li>
 * <li>Sneak and use to switch the energy blade on or off. That always works; an enabled blade with no energy is
 * inactive until the saber is charged again.</li>
 * <li>Active blade: 20, 40, 60 or 80 attack damage, reach 3, 3, 4 or 5 blocks, and after armour a bonus of 0.1%,
 * 0.15%, 0.2% or 0.3% of the target's maximum health. Otherwise 30% of that damage and normal reach.</li>
 * <li>Attack speed 2, 2.3, 2.6 or 3 either way.</li>
 * <li>The enabled blade draws 1 A only while held in the main hand.</li>
 * </ul>
 */
public class NanoSaberBehavior extends ToggleEnergyConsumerBehavior implements IItemAttributes, IEnchantableItem {

    public static final Identifier OVERRIDE_KEY_LOCATION = GTCEu.id("nano_saber_active");
    private static final Identifier REACH_MODIFIER = GTCEu.id("nano_saber_reach");

    /** Index 0 is unused so that grades read as I to IV. */
    public static final int[] TIERS = { 0, GTValues.MV, GTValues.EV, GTValues.LuV, GTValues.UV };
    public static final int[] HOURS = { 0, 1, 3, 9, 27 };
    private static final double[] ACTIVE_DAMAGE = { 0, 20, 40, 60, 80 };
    private static final double[] ATTACK_SPEED = { 0, 2.0, 2.3, 2.6, 3.0 };
    private static final double[] ATTACK_RANGE = { 0, 3, 3, 4, 5 };
    /** Bonus damage as a percentage of the target's maximum health. */
    private static final double[] HEALTH_PERCENT = { 0, 0.1, 0.15, 0.2, 0.3 };

    public static final long TRANSFER_AMPS = 16;
    public static final double INACTIVE_DAMAGE_RATIO = 0.3;
    // A player's own base attack damage, attack speed and entity reach; the modifiers add the difference
    private static final double PLAYER_ATTACK_DAMAGE = 1.0;
    private static final double PLAYER_ATTACK_SPEED = 4.0;
    private static final double PLAYER_ENTITY_REACH = 3.0;

    private final int grade;

    public NanoSaberBehavior(int grade) {
        // 1 A/s of its own voltage
        super((int) Math.round(GTValues.V[TIERS[grade]] / 20.0));
        this.grade = grade;
    }

    /** One amp of the grade's voltage for its number of hours. */
    public static long capacity(int grade) {
        return GTValues.V[TIERS[grade]] * 20L * 3600L * HOURS[grade];
    }

    public static @Nullable NanoSaberBehavior get(ItemStack stack) {
        if (stack.getItem() instanceof ComponentItem item) {
            for (IItemComponent component : item.getComponents()) {
                if (component instanceof NanoSaberBehavior saber) return saber;
            }
        }
        return null;
    }

    public int getGrade() {
        return grade;
    }

    public int getEnergyPerTick() {
        return energyUsagePerTick;
    }

    public double getActiveDamage() {
        return ACTIVE_DAMAGE[grade];
    }

    public double getAttackDamage(boolean powered) {
        return powered ? ACTIVE_DAMAGE[grade] : ACTIVE_DAMAGE[grade] * INACTIVE_DAMAGE_RATIO;
    }

    public double getAttackSpeed() {
        return ATTACK_SPEED[grade];
    }

    public double getAttackRange(boolean powered) {
        return powered ? ATTACK_RANGE[grade] : PLAYER_ENTITY_REACH;
    }

    public double getHealthPercent() {
        return HEALTH_PERCENT[grade];
    }

    private boolean hasEnergy(ItemStack stack) {
        var electricItem = GTCapabilityHelper.getElectricItem(stack);
        return electricItem != null && electricItem.canUse(energyUsagePerTick);
    }

    /** Whether the blade is switched on and the saber has energy for it. */
    public boolean isPowered(ItemStack stack) {
        return isItemActive(stack) && hasEnergy(stack);
    }

    public static boolean isPoweredStack(ItemStack stack) {
        var saber = get(stack);
        return saber != null && saber.isPowered(stack);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        boolean powered = isPowered(stack);
        var builder = ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                getAttackDamage(powered) - PLAYER_ATTACK_DAMAGE,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, ATTACK_SPEED[grade] - PLAYER_ATTACK_SPEED,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND);
        // Extra reach comes only with the active blade
        double reach = getAttackRange(powered) - PLAYER_ENTITY_REACH;
        if (reach > 0) {
            builder.add(Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(REACH_MODIFIER, reach, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND);
        }
        return builder.build();
    }

    /** The charge changes every tick while held, so do not replay the re-equip animation for it. */
    @Override
    public boolean suppressReequipOnDataChange() {
        return true;
    }

    /** Sneak and use: switch the blade, even without energy. */
    @Override
    public InteractionResult use(ItemStack stack, Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        boolean enabled = !isItemActive(stack);
        setItemActive(stack, enabled);
        if (!level.isClientSide()) {
            var message = Component.translatable(enabled ? "behaviour.nano_saber.enabled" :
                    "behaviour.nano_saber.disabled", stack.getHoverName());
            if (enabled && !hasEnergy(stack)) {
                message.append(Component.translatable("behaviour.nano_saber.no_energy")
                        .withStyle(ChatFormatting.YELLOW));
            }
            player.sendSystemMessage(message);
        }
        return InteractionResult.SUCCESS;
    }

    /** The enabled blade draws energy only while held in the main hand, and stays enabled without it. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND || !isItemActive(stack)) return;
        var electricItem = GTCapabilityHelper.getElectricItem(stack);
        if (electricItem != null && electricItem.canUse(energyUsagePerTick)) {
            electricItem.discharge(energyUsagePerTick, electricItem.getTier(), true, false, false);
        }
    }

    /** An active blade adds a share of the target's maximum health to melee hits, after armour. */
    public static void applyHealthPercentDamage(LivingDamageEvent.Pre event) {
        var source = event.getSource();
        if (event.getNewDamage() <= 0 || !(source.getEntity() instanceof LivingEntity attacker) ||
                source.getDirectEntity() != attacker) {
            return;
        }
        var weapon = attacker.getMainHandItem();
        var saber = get(weapon);
        if (saber == null || !saber.isPowered(weapon)) return;
        var target = event.getEntity();
        event.setNewDamage(event.getNewDamage() + (float) (target.getMaxHealth() * saber.getHealthPercent() / 100));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
                                TooltipFlag isAdvanced) {
        boolean enabled = isItemActive(stack);
        boolean powered = enabled && hasEnergy(stack);
        tooltip.add(Component.translatable(!enabled ? "behaviour.nano_saber.state.off" :
                powered ? "behaviour.nano_saber.state.on" : "behaviour.nano_saber.state.no_energy")
                .withStyle(!enabled ? ChatFormatting.RED : powered ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("behaviour.nano_saber.blade",
                FormattingUtil.formatNumbers(getActiveDamage()), FormattingUtil.formatNumbers(ATTACK_RANGE[grade]),
                getHealthPercent() + "%").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("behaviour.nano_saber.drain",
                FormattingUtil.formatNumbers(energyUsagePerTick), GTValues.VNF[TIERS[grade]])
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("behavior.toggle_energy_consumer.tooltip"));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value().getEffects(EnchantmentEffectComponents.REPAIR_WITH_XP).isEmpty() &&
                enchantment.value().getEffects(EnchantmentEffectComponents.ITEM_DAMAGE).isEmpty() &&
                Items.IRON_SWORD.getDefaultInstance().supportsEnchantment(enchantment);
    }
}
