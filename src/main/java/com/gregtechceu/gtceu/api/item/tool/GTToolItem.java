package com.gregtechceu.gtceu.api.item.tool;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.common.item.tool.behavior.DisableShieldBehavior;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.core.component.DataComponents;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import com.gregtechceu.gtceu.api.item.IGTTool;
import com.gregtechceu.gtceu.api.sound.SoundEntry;
import com.gregtechceu.gtceu.client.model.runtimegen.ToolItemModelGenerator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GTToolItem extends Item implements IGTTool {

    @Getter
    protected final GTToolType toolType;
    @Getter
    protected final int electricTier;
    @Getter
    protected final Material material;
    @Getter
    private final IGTToolDefinition toolStats;
    @Getter
    private final MaterialToolTier tier;

    public GTToolItem(GTToolType toolType, MaterialToolTier tier, Material material, IGTToolDefinition definition,
                      Properties properties) {
        super(toolProperties(tier, material, definition, properties));
        this.tier = tier;
        this.toolType = toolType;
        this.material = material;
        this.electricTier = toolType.electricTier;
        this.toolStats = definition;
        if (GTCEu.isClientSide()) {
            ToolItemModelGenerator.add(this, toolType);
        }
        definition$init();
    }

    /**
     * Adds what 26.1 keeps in item components: durability (TieredItem, removed in 26.1, took it from the tier),
     * enchantability, and the weapon component that makes hits count and lets axes disable shields. GT tools take
     * their own damage per hit, so the weapon component deals none.
     */
    private static Properties toolProperties(MaterialToolTier tier, Material material, IGTToolDefinition definition,
                                             Properties properties) {
        if (material.hasFlag(MaterialFlags.FIRE_RESISTANT)) {
            properties.fireResistant();
        }
        properties.durability(tier.getUses());
        if (definition.isEnchantable(ItemStack.EMPTY) && tier.getEnchantmentValue() > 0) {
            properties.enchantable(tier.getEnchantmentValue());
        }
        boolean disablesShields = definition.getBehaviors().stream()
                .anyMatch(behavior -> behavior instanceof DisableShieldBehavior);
        properties.component(DataComponents.WEAPON,
                new Weapon(0, disablesShields ? DisableShieldBehavior.DISABLE_SECONDS : 0.0F));
        return properties;
    }

    @Override
    public ItemStack getDefaultInstance() {
        return get();
    }

    @Override
    public boolean canPerformAction(ItemInstance instance, ItemAbility action) {
        return definition$canPerformAction(GTUtil.asStack(instance), action);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack itemStack, UseOnContext context) {
        return definition$onItemUseFirst(itemStack, context);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return definition$onItemUse(context);
    }

    public Component getDescription() {
        return Component.translatable(toolType.getUnlocalizedName(), material.getLocalizedName());
    }

    @Override
    public Component getName(ItemStack stack) {
        return this.getDescription();
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        definition$mineBlock(stack, level, state, pos, miningEntity);
        return true;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget,
                                                  InteractionHand usedHand) {
        return definition$interactLivingEntity(stack, player, interactionTarget, usedHand);
    }

    @Override
    public boolean isElectric() {
        return electricTier > -1;
    }

    @Nullable
    @Override
    public Holder<SoundEntry> getSound() {
        return toolType.soundEntry;
    }

    @Override
    public boolean playSoundOnBlockDestroy() {
        return toolType.playSoundOnBlockDestroy;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        definition$hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltipAdder, TooltipFlag isAdvanced) {
        List<Component> tooltipComponents = new ArrayList<>();
        definition$appendHoverText(stack, context, tooltipComponents, isAdvanced);
        tooltipComponents.forEach(tooltipAdder);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return definition$isFoil(stack);
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        return definition$getAllEnchantments(stack, lookup);
    }

    @Override
    public int getEnchantmentLevel(ItemInstance instance, Holder<Enchantment> enchantment) {
        return definition$getEnchantmentLevel(GTUtil.asStack(instance), enchantment);
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return definition$doesSneakBypassUse(stack, level, pos, player);
    }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return definition$shouldCauseBlockBreakReset(oldStack, newStack);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        ItemStack stack = GTUtil.asStack(instance);
        if (!definition$hasCraftingRemainingItem(stack)) return null;
        ItemStack remainder = definition$getCraftingRemainingItem(stack);
        return remainder.isEmpty() ? null : ItemStackTemplate.fromNonEmptyStack(remainder);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return definition$shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand usedHand) {
        return definition$use(level, player, usedHand);
    }
}
