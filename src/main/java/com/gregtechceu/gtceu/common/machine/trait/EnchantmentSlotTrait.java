package com.gregtechceu.gtceu.common.machine.trait;

import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;
import com.gregtechceu.gtceu.api.machine.trait.feature.IAttachConfiguratorsTrait;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.data.lang.LangHandler;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.sync.ItemSlotSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import lombok.Getter;

/**
 * A slot for one enchanted book, whose Fortune, Efficiency, Unbreaking and Silk Touch a miner uses. The book is
 * read, never used up. From the GTO edition (49eb2549).
 */
public class EnchantmentSlotTrait extends MachineTrait implements IAttachConfiguratorsTrait {

    @SaveField
    @Getter
    private final CustomItemStackHandler storage;

    public EnchantmentSlotTrait() {
        storage = new CustomItemStackHandler(1);
        storage.setFilter(stack -> stack.is(Items.ENCHANTED_BOOK));
    }

    /** The level of {@code enchantment} on the book, or 0. */
    public int getLevel(ResourceKey<Enchantment> enchantment) {
        var stored = storage.getStackInSlot(0).get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null) return 0;
        for (var entry : stored.entrySet()) {
            if (entry.getKey().is(enchantment)) return entry.getIntValue();
        }
        return 0;
    }

    public int getFortuneLevel() {
        return getLevel(Enchantments.FORTUNE);
    }

    public int getEfficiencyLevel() {
        return getLevel(Enchantments.EFFICIENCY);
    }

    public int getUnbreakingLevel() {
        return getLevel(Enchantments.UNBREAKING);
    }

    public boolean hasSilkTouch() {
        return getLevel(Enchantments.SILK_TOUCH) > 0;
    }

    @Override
    public void onMachineDestroyed() {
        storage.dropInventoryInWorld(getLevel(), getBlockPos());
    }

    @Override
    public void attachRightConfigurators(Flow flow, ModularPanel<?> panel, PanelSyncManager syncManager) {
        flow.child(createSlot(syncManager).background(GTGuiTextures.SLOT));
    }

    /** The book slot with its tooltip, for screens without trait configurators such as steam machines'. */
    public ItemSlot createSlot(PanelSyncManager syncManager) {
        var handler = new ItemSlotSyncHandler(new ModularSlot(storage, 0).singletonSlotGroup(10));
        syncManager.syncValue("enchantment_slot", handler);
        var slot = new ItemSlot().syncHandler("enchantment_slot");
        LangHandler.getMultiLang("gtceu.gui.enchantment_slot.tooltip").forEach(line -> slot.addTooltipLine(Text.of(line)));
        return slot;
    }
}
