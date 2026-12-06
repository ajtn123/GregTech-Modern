package com.gregtechceu.gtceu.api.registry.registrate.builder;

import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.client.color.GTBlockTint;
import com.gregtechceu.gtceu.data.GTProviderTypes;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.BlockEntityBuilder;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.providers.*;
import com.tterrag.registrate.providers.generators.RegistrateBlockModelGenerator;
import com.tterrag.registrate.providers.generators.RegistrateRecipeProvider;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.nullness.*;

import java.util.function.Supplier;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class GTBlockBuilder<T extends Block, P> extends BlockBuilder<T, P> {

    // spotless:off
    public static <T extends Block, P> GTBlockBuilder<T, P> create(AbstractRegistrate<?> owner, P parent, String name,
                                                                   BuilderCallback callback,
                                                                   NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return new GTBlockBuilder<>(owner, parent, name, callback, factory, BlockBehaviour.Properties::of)
                .defaultBlockstate().defaultLoot().defaultLang();
    }

    protected GTBlockBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
                             NonNullFunction<BlockBehaviour.Properties, T> factory,
                             NonNullSupplier<BlockBehaviour.Properties> initialProperties) {
        super(owner, parent, name, callback, factory, initialProperties);
    }

    /**
     * Generates this block's blockstate and models with GT's builders, in place of Registrate's.
     */
    @SuppressWarnings("unchecked")
    public GTBlockBuilder<T, P> exBlockstate(NonNullBiConsumer<DataGenContext<Block, ? extends Block>, GTBlockstateProvider> cons) {
        return gtBlockstate((NonNullBiConsumer<DataGenContext<Block, ? extends T>, GTBlockstateProvider>) (Object) cons);
    }

    /**
     * Generates this block's blockstate and models with GT's builders, in place of Registrate's.
     */
    public GTBlockBuilder<T, P> gtBlockstate(NonNullBiConsumer<DataGenContext<Block, ? extends T>, GTBlockstateProvider> cons) {
        setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop());
        return setData(GTProviderTypes.GT_BLOCKSTATE, (ctx, prov) -> cons.accept(ctx, prov));
    }

    /**
     * Generates this block's blockstate and models with GT's builders. Registrate's own generators are reached through
     * {@link #blockstate(NonNullSupplier)}.
     */
    @SuppressWarnings("unchecked")
    public GTBlockBuilder<T, P> blockstate(NonNullBiConsumer<? super DataGenContext<Block, T>, GTBlockstateProvider> cons) {
        return gtBlockstate((ctx, prov) -> cons.accept((DataGenContext<Block, T>) ctx, prov));
    }

    /**
     * Tints the block on the client with a GT block tint, which covers every tint index GT models use.
     */
    public GTBlockBuilder<T, P> tint(NonNullSupplier<Supplier<GTBlockTint>> tint) {
        return color(() -> () -> tint.get().get().toSources());
    }

    /**
     * Tags the block. {@link #tag} is final in Registrate and returns a plain {@link BlockBuilder}, which loses GT's
     * builder methods for the rest of the chain.
     */
    @SafeVarargs
    public final GTBlockBuilder<T, P> blockTags(TagKey<Block>... tags) {
        return (GTBlockBuilder<T, P>) tag(tags);
    }

    // region default overrides

    @Override
    public GTBlockBuilder<T, P> properties(NonNullUnaryOperator<BlockBehaviour.Properties> func) {
        return (GTBlockBuilder<T, P>) super.properties(func);
    }

    @Override
    public GTBlockBuilder<T, P> initialProperties(NonNullSupplier<? extends Block> block) {
        return (GTBlockBuilder<T, P>) super.initialProperties(block);
    }

    @SuppressWarnings("removal")

    @Override
    public GTBlockBuilder<T, P> simpleItem() {
        return (GTBlockBuilder<T, P>) super.simpleItem();
    }

    @Override
    public <BE extends BlockEntity> GTBlockBuilder<T, P> simpleBlockEntity(BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return (GTBlockBuilder<T, P>) super.simpleBlockEntity(factory);
    }

    @Override
    public <BE extends BlockEntity> BlockEntityBuilder<BE, BlockBuilder<T, P>> blockEntity(BlockEntityBuilder.BlockEntityFactory<BE> factory) {
        return super.blockEntity(factory);
    }

    @Override
    public GTBlockBuilder<T, P> color(NonNullSupplier<Supplier<List<BlockTintSource>>> tintSources) {
        return (GTBlockBuilder<T, P>) super.color(tintSources);
    }

    @Override
    public GTBlockBuilder<T, P> defaultBlockstate() {
        return (GTBlockBuilder<T, P>) super.defaultBlockstate();
    }

    @Override
    public GTBlockBuilder<T, P> blockstate(NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrateBlockModelGenerator>> cons) {
        return (GTBlockBuilder<T, P>) super.blockstate(cons);
    }

    @Override
    public GTBlockBuilder<T, P> defaultLang() {
        return (GTBlockBuilder<T, P>) super.defaultLang();
    }

    @Override
    public GTBlockBuilder<T, P> lang(String name) {
        return (GTBlockBuilder<T, P>) super.lang(name);
    }

    @Override
    public GTBlockBuilder<T, P> defaultLoot() {
        return (GTBlockBuilder<T, P>) super.defaultLoot();
    }

    @Override
    public GTBlockBuilder<T, P> loot(NonNullBiConsumer<RegistrateBlockLootTables, T> cons) {
        return (GTBlockBuilder<T, P>) super.loot(cons);
    }

    @Override
    public GTBlockBuilder<T, P> recipe(NonNullBiConsumer<DataGenContext<Block, T>, RegistrateRecipeProvider> cons) {
        return (GTBlockBuilder<T, P>) super.recipe(cons);
    }

    public <D> GTBlockBuilder<T, P> setDataGeneric(GeneratorType<? extends D> type, NonNullBiConsumer<DataGenContext<Block, ? extends Block>, D> cons) {
        getOwner().setDataGenerator(this, type, prov -> cons.accept(DataGenContext.from(this), prov));
        return this;
    }

    @Override
    public <D> GTBlockBuilder<T, P> setData(GeneratorType<? extends D> type, NonNullBiConsumer<DataGenContext<Block, T>, D> cons) {
        return (GTBlockBuilder<T, P>) super.setData(type, cons);
    }

    // spotless:on
    // endregion
}
