package com.gregtechceu.gtceu.integration.ae2.slot;

import com.gregtechceu.gtceu.api.sync_system.INBTSerializable;
import com.gregtechceu.gtceu.api.transfer.resource.TransferJournal;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import appeng.api.stacks.GenericStack;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

/**
 * An export only slot to hold {@link appeng.api.stacks.GenericStack}
 */
public abstract class ExportOnlyAESlot implements IConfigurableSlot, INBTSerializable<CompoundTag> {

    protected final static String CONFIG_TAG = "config";
    protected final static String STOCK_TAG = "stock";

    @Getter
    @Setter
    protected Runnable onContentsChanged = () -> {};

    @Getter
    @Setter
    @Nullable
    protected GenericStack config;
    @Getter
    @Setter
    @Nullable
    protected GenericStack stock;

    private final TransferJournal<@Nullable GenericStack> changes = new TransferJournal<>(
            () -> stock, previous -> stock = previous, () -> onContentsChanged.run());

    /** This slot owns its buffered stock. Stocking ports only mirror an external ME inventory. */
    protected int extractStored(int amount, TransactionContext tx) {
        if (stock == null || amount <= 0) return 0;
        int taken = (int) Math.min(amount, stock.amount());
        if (taken > 0) {
            changes.updateSnapshots(tx);
            stock = taken == stock.amount() ? null : copy(stock, stock.amount() - taken);
        }
        return taken;
    }

    public ExportOnlyAESlot(@Nullable GenericStack config, @Nullable GenericStack stock) {
        this.config = config;
        this.stock = stock;
    }

    public ExportOnlyAESlot() {
        this(null, null);
    }

    @Nullable
    public GenericStack requestStack() {
        if (this.stock != null && this.stock.amount() <= 0) {
            this.stock = null;
        }
        if (this.config == null || (this.stock != null && !this.config.what().matches(this.stock))) {
            return null;
        }
        if (this.stock == null) {
            return copy(this.config);
        }
        if (this.stock.amount() <= this.config.amount()) {
            return copy(this.config, this.config.amount() - this.stock.amount());
        }
        return null;
    }

    @Nullable
    public GenericStack exceedStack() {
        if (this.stock != null && this.stock.amount() <= 0) {
            this.stock = null;
        }
        if (this.config == null && this.stock != null) {
            return copy(this.stock);
        }
        if (this.config != null && this.stock != null) {
            if (this.config.what().matches(this.stock) && this.config.amount() < this.stock.amount()) {
                return copy(this.stock, this.stock.amount() - this.config.amount());
            }
            if (!this.config.what().matches(this.stock)) {
                return copy(this.stock);
            }
        }
        return null;
    }

    protected abstract void addStack(GenericStack stack);

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        if (this.config != null) {
            CompoundTag configTag = GTUtil.writeToTag(provider, out -> GenericStack.writeTag(out, this.config));
            tag.put(CONFIG_TAG, configTag);
        }
        if (this.stock != null) {
            CompoundTag stockTag = GTUtil.writeToTag(provider, out -> GenericStack.writeTag(out, this.stock));
            tag.put(STOCK_TAG, stockTag);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        if (tag.contains(CONFIG_TAG)) {
            this.config = GenericStack.readTag(GTUtil.readFromTag(provider, tag.getCompoundOrEmpty(CONFIG_TAG)));
        }
        if (tag.contains(STOCK_TAG)) {
            this.stock = GenericStack.readTag(GTUtil.readFromTag(provider, tag.getCompoundOrEmpty(STOCK_TAG)));
        }
    }

    public static GenericStack copy(GenericStack stack) {
        return new GenericStack(stack.what(), stack.amount());
    }

    public static GenericStack copy(GenericStack stack, long amount) {
        return new GenericStack(stack.what(), amount);
    }
}
