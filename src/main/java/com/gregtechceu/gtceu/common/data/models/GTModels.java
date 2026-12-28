package com.gregtechceu.gtceu.common.data.models;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.*;
import com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.fluids.GTFluid;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorage;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.machine.multiblock.IBatteryData;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.client.item.LampItemProperty;
import com.gregtechceu.gtceu.common.block.*;
import com.gregtechceu.gtceu.core.MixinHelpers;
import com.gregtechceu.gtceu.data.GTProviderTypes;
import com.gregtechceu.gtceu.data.model.generator.ConfiguredModel;
import com.gregtechceu.gtceu.data.model.generator.ModelFile;
import com.gregtechceu.gtceu.data.model.generator.ModelProvider;
import com.gregtechceu.gtceu.data.pack.GTDynamicResourcePack;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import com.google.gson.JsonObject;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

public class GTModels {

    public static final Identifier BLANK_TEXTURE = GTCEu.id("block/void");

    public static final String ACTIVE_SUFFIX = "_active";

    // region BLOCK MODELS

    /**
     * Generates an item's models and client item definition with GT's builders, in place of Registrate's. Use with
     * {@code ItemBuilder#transform}.
     */
    public static <T extends Item,
            P> NonNullUnaryOperator<ItemBuilder<T, P>> gtItemModel(NonNullBiConsumer<DataGenContext<Item, T>, GTBlockstateProvider> cons) {
        return builder -> builder.model(() -> NonNullBiConsumer.noop())
                .setData(GTProviderTypes.GT_ITEM_MODEL, (ctx, prov) -> {
                    cons.accept(ctx, prov);
                    prov.ensureClientItem(ctx.getEntry());
                });
    }

    public static NonNullBiConsumer<DataGenContext<Block, ? extends Block>, GTBlockstateProvider> createModelBlockState(Identifier modelLocation) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models().getExistingFile(modelLocation));
        };
    }

    public static void createCrossBlockState(DataGenContext<Block, ? extends Block> ctx,
                                             GTBlockstateProvider prov) {
        prov.simpleBlock(ctx.getEntry(), prov.models().cross(ctx.getName(), prov.blockTexture(ctx.getEntry())));
    }

    public static void cellModel(DataGenContext<Item, ? extends Item> ctx, GTBlockstateProvider prov) {
        // empty model
        prov.getBuilder("item/" + prov.name(ctx::getEntry) + "_empty")
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", prov.modLoc("item/%s/base".formatted(prov.name(ctx))));

        // filled model
        prov.getBuilder("item/" + prov.name(ctx::getEntry) + "_filled")
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", prov.modLoc("item/%s/base".formatted(prov.name(ctx))))
                .texture("layer1", prov.modLoc("item/%s/overlay".formatted(prov.name(ctx))));

        // root model
        prov.generated(ctx::getEntry, prov.modLoc("item/%s/base".formatted(prov.name(ctx))))
                .override().predicate(GTCEu.id("fluid_cell"), 0)
                .model(new ModelFile.UncheckedModelFile(prov.modLoc("item/%s_empty".formatted(prov.name(ctx)))))
                .end()
                .override().predicate(GTCEu.id("fluid_cell"), 1)
                .model(new ModelFile.UncheckedModelFile(prov.modLoc("item/%s_filled".formatted(prov.name(ctx)))))
                .end();
    }

    public static <
            T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, GTBlockstateProvider> overrideModel(Identifier predicate,
                                                                                                           int modelNumber) {
        if (modelNumber <= 0) return NonNullBiConsumer.noop();
        return (ctx, prov) -> {
            var rootModel = prov.generated(ctx::getEntry, prov.modLoc("item/%s/1".formatted(prov.name(ctx))));
            for (int i = 0; i < modelNumber; i++) {
                var subModelBuilder = prov.getBuilder("item/" + prov.name(ctx::getEntry) + "/" + i)
                        .parent(new ModelFile.UncheckedModelFile("item/generated"));
                subModelBuilder.texture("layer0", prov.modLoc("item/%s/%d".formatted(prov.name(ctx), i + 1)));

                rootModel = rootModel.override().predicate(predicate, i / 100f)
                        .model(new ModelFile.UncheckedModelFile(prov.modLoc("item/%s/%d".formatted(prov.name(ctx), i))))
                        .end();
            }
        };
    }

    public static void createTextureModel(DataGenContext<Item, ? extends Item> ctx, GTBlockstateProvider prov,
                                          Identifier texture) {
        prov.generated(ctx, texture);
    }

    public static void rubberTreeSaplingModel(DataGenContext<Item, BlockItem> context,
                                              GTBlockstateProvider provider) {
        provider.generated(context, provider.modLoc("block/" + provider.name(context)));
    }

    public static final Identifier CUBE_ALL_EMISSIVE = GTCEu.id("block/cube/emissive/all");

    public static NonNullBiConsumer<DataGenContext<Block, LampBlock>, GTBlockstateProvider> lampModel(DyeColor color,
                                                                                                      boolean border) {
        return (ctx, prov) -> {
            final String textureBase = "block/lamps/" + color.getSerializedName() + (border ? "" : "_borderless");

            var onModel = prov.models().withExistingParent(ctx.getName() + "_on", CUBE_ALL_EMISSIVE)
                    .texture("all", prov.modLoc(textureBase + "_on"));
            var offModel = prov.models().cubeAll(ctx.getName() + "_off", prov.modLoc(textureBase + "_off"));

            var bloomModel = prov.models().withExistingParent(ctx.getName() + "_bloom",
                    border ? GTCEu.id("block/cube_2_layer/all") : CUBE_ALL_EMISSIVE);
            if (border) {
                bloomModel.texture("bot_all", textureBase + "_on");
                bloomModel.texture("top_all", textureBase + "_bloom");
            } else {
                bloomModel.texture("all", textureBase + "_bloom");
            }

            prov.getVariantBuilder(ctx.getEntry())
                    // spotless:off
                    .partialState()
                        .with(LampBlock.INVERTED, false).with(LampBlock.POWERED, false)
                        .modelForState().modelFile(offModel)
                        .addModel()
                    .partialState()
                        .with(LampBlock.INVERTED, true).with(LampBlock.POWERED, true)
                        .modelForState().modelFile(offModel)
                        .addModel()
                    .partialState()
                        .with(LampBlock.INVERTED, false).with(LampBlock.POWERED, true)
                        .with(LampBlock.BLOOM, false)
                        .modelForState().modelFile(onModel)
                        .addModel()
                    .partialState()
                        .with(LampBlock.INVERTED, true).with(LampBlock.POWERED, false)
                        .with(LampBlock.BLOOM, false)
                        .modelForState().modelFile(onModel)
                        .addModel()
                    .partialState()
                        .with(LampBlock.INVERTED, false).with(LampBlock.POWERED, true)
                        .with(LampBlock.BLOOM, true)
                        .modelForState().modelFile(bloomModel)
                        .addModel()
                    .partialState()
                        .with(LampBlock.INVERTED, true).with(LampBlock.POWERED, false)
                        .with(LampBlock.BLOOM, true)
                        .modelForState().modelFile(bloomModel)
                        .addModel();
                    // spotless:on
        };
    }

    /**
     * A lamp item looks like its block placed unpowered: lit when inverted, with bloom when also set to bloom.
     */
    public static void lampItemModel(DataGenContext<Item, ? extends Item> ctx, GTBlockstateProvider prov) {
        Identifier block = prov.modLoc(ModelProvider.BLOCK_FOLDER + "/" + ctx.getName());
        JsonObject lit = new JsonObject();
        lit.addProperty("type", "minecraft:condition");
        lit.addProperty("property", LampItemProperty.ID.toString());
        lit.addProperty("flag", LampItemProperty.Flag.BLOOM.getSerializedName());
        lit.add("on_true", plainItemModel(block.withSuffix("_bloom")));
        lit.add("on_false", plainItemModel(block.withSuffix("_on")));

        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:condition");
        model.addProperty("property", LampItemProperty.ID.toString());
        model.addProperty("flag", LampItemProperty.Flag.INVERTED.getSerializedName());
        model.add("on_true", lit);
        model.add("on_false", plainItemModel(block.withSuffix("_off")));

        JsonObject definition = new JsonObject();
        definition.add("model", model);
        prov.itemDefinition(ctx.getEntry(), definition);
    }

    private static JsonObject plainItemModel(Identifier model) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:model");
        json.addProperty("model", model.toString());
        return json;
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> randomRotatedModel(Identifier texturePath) {
        return (ctx, prov) -> {
            Block block = ctx.getEntry();
            ModelFile cubeAll = prov.models().cubeAll(ctx.getName(), texturePath);
            ModelFile cubeMirroredAll = prov.models().singleTexture(ctx.getName() + "_mirrored",
                    prov.mcLoc(ModelProvider.BLOCK_FOLDER + "/cube_mirrored_all"), "all", texturePath);
            ConfiguredModel[] models = ConfiguredModel.builder()
                    .modelFile(cubeAll)
                    .rotationY(0)
                    .nextModel()
                    .modelFile(cubeAll)
                    .rotationY(180)
                    .nextModel()
                    .modelFile(cubeMirroredAll)
                    .rotationY(0)
                    .nextModel()
                    .modelFile(cubeMirroredAll)
                    .rotationY(180)
                    .build();
            prov.simpleBlock(block, models);
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> createSidedCasingModel(Identifier texture) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models().cubeBottomTop(ctx.getName(),
                    texture.withSuffix("/side"),
                    texture.withSuffix("/bottom"),
                    texture.withSuffix("/top")));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ? extends Block>, GTBlockstateProvider> cubeAllModel(Identifier texture) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models().cubeAll(ctx.getName(), texture));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> createMachineCasingModel(String tierName) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(),
                    prov.models()
                            .withExistingParent("%s_machine_casing".formatted(tierName),
                                    GTCEu.id("block/cube/tinted/bottom_top"))
                            .texture("bottom", GTCEu.id("block/casings/voltage/%s/bottom".formatted(tierName)))
                            .texture("top", GTCEu.id("block/casings/voltage/%s/top".formatted(tierName)))
                            .texture("side", GTCEu.id("block/casings/voltage/%s/side".formatted(tierName))));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> createHermeticCasingModel(String tierName) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models()
                    .withExistingParent("%s_hermetic_casing".formatted(tierName), GTCEu.id("block/hermetic_casing"))
                    .texture("bot_bottom", GTCEu.id("block/casings/voltage/%s/bottom".formatted(tierName)))
                    .texture("bot_top", GTCEu.id("block/casings/voltage/%s/top".formatted(tierName)))
                    .texture("bot_side", GTCEu.id("block/casings/voltage/%s/side".formatted(tierName))));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> createSteamCasingModel(String material) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models().cubeBottomTop(ctx.getName(),
                    GTCEu.id("block/casings/steam/%s/side".formatted(material)),
                    GTCEu.id("block/casings/steam/%s/bottom".formatted(material)),
                    GTCEu.id("block/casings/steam/%s/top".formatted(material))));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, CoilBlock>, GTBlockstateProvider> createCoilModel(ICoilType coilType) {
        return (ctx, prov) -> {
            String name = ctx.getName();
            ActiveBlock block = ctx.getEntry();
            ModelFile inactive = prov.models().cubeAll(name, coilType.getTexture());
            ModelFile active = prov.models().withExistingParent(name + "_active", GTCEu.id("block/cube_2_layer/all"))
                    .texture("bot_all", coilType.getTexture())
                    .texture("top_all", coilType.getTexture().withSuffix("_bloom"));
            prov.getVariantBuilder(block)
                    .partialState().with(GTBlockStateProperties.ACTIVE, false).modelForState().modelFile(inactive)
                    .addModel()
                    .partialState().with(GTBlockStateProperties.ACTIVE, true).modelForState().modelFile(active)
                    .addModel();
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, BatteryBlock>, GTBlockstateProvider> createBatteryBlockModel(IBatteryData batteryData) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models().cubeBottomTop(ctx.getName(),
                    GTCEu.id("block/casings/battery/" + batteryData.getBatteryName() + "/side"),
                    GTCEu.id("block/casings/battery/" + batteryData.getBatteryName() + "/top"),
                    GTCEu.id("block/casings/battery/" + batteryData.getBatteryName() + "/top")));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, FusionCasingBlock>, GTBlockstateProvider> createFusionCasingModel(IFusionCasingType casingType) {
        return (ctx, prov) -> {
            String name = ctx.getName();
            ActiveBlock block = ctx.getEntry();
            ModelFile inactive = prov.models().cubeAll(name, casingType.getTexture());
            ModelFile active = prov.models().withExistingParent(name + "_active", GTCEu.id("block/cube_2_layer/all"))
                    .texture("bot_all", casingType.getTexture())
                    .texture("top_all", casingType.getTexture().withSuffix("_bloom"));
            prov.getVariantBuilder(block)
                    .partialState().with(GTBlockStateProperties.ACTIVE, false).modelForState().modelFile(inactive)
                    .addModel()
                    .partialState().with(GTBlockStateProperties.ACTIVE, true).modelForState().modelFile(active)
                    .addModel();
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, Block>, GTBlockstateProvider> createCleanroomFilterModel(IFilterType type) {
        return (ctx, prov) -> {
            prov.simpleBlock(ctx.getEntry(), prov.models()
                    .cubeAll(ctx.getName(), GTCEu.id("block/casings/cleanroom/" + type.getSerializedName())));
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ActiveBlock>, GTBlockstateProvider> createActiveModel(Identifier modelPath) {
        return (ctx, prov) -> {
            ActiveBlock block = ctx.getEntry();
            ModelFile inactive = prov.models().getExistingFile(modelPath);
            ModelFile active = prov.models().getExistingFile(modelPath.withSuffix("_active"));
            prov.getVariantBuilder(block)
                    .partialState().with(GTBlockStateProperties.ACTIVE, false).modelForState().modelFile(inactive)
                    .addModel()
                    .partialState().with(GTBlockStateProperties.ACTIVE, true).modelForState().modelFile(active)
                    .addModel();
        };
    }

    public static NonNullBiConsumer<DataGenContext<Block, ActiveBlock>, GTBlockstateProvider> createFireboxModel(BoilerFireboxType type) {
        return (ctx, prov) -> {
            String name = ctx.getName();
            ActiveBlock block = ctx.getEntry();
            ModelFile inactive = prov.models().cubeBottomTop(name, type.side(), type.bottom(), type.top());
            ModelFile active = prov.models().withExistingParent(name + "_active", GTCEu.id("block/fire_box_active"))
                    .texture("side", type.side())
                    .texture("bottom", type.bottom())
                    .texture("top", type.top());
            prov.getVariantBuilder(block)
                    .partialState().with(GTBlockStateProperties.ACTIVE, false)
                    .modelForState().modelFile(inactive).addModel()
                    .partialState().with(GTBlockStateProperties.ACTIVE, true)
                    .modelForState().modelFile(active).addModel();
        };
    }

    public static void createPipeBlockModel(DataGenContext<Block, ? extends PipeBlock<?, ?, ?>> ctx,
                                            GTBlockstateProvider prov) {
        // the pipe model generator handles adding its models to the provider by itself
        ctx.getEntry().createPipeModel(prov).initModels();
    }

    // endregion

    // region RUNTIME GEN

    /**
     * register fluid models for materials
     */
    public static void registerMaterialFluidModels() {
        for (var material : GTRegistries.MATERIALS) {
            var fluidProperty = material.getProperty(PropertyKey.FLUID);
            if (fluidProperty == null) continue;

            for (FluidStorageKey key : FluidStorageKey.allKeys()) {
                FluidStorage storage = fluidProperty.getStorage();
                // fluid block models.
                FluidStorage.FluidEntry fluidEntry = storage.getEntry(key);
                if (fluidEntry != null && fluidEntry.getBuilder() != null) {
                    MixinHelpers.addFluidTexture(material, fluidEntry);
                }

                // bucket models.
                Fluid fluid = storage.get(key);
                if (fluid instanceof GTFluid gtFluid && gtFluid.getBucket() != net.minecraft.world.item.Items.AIR) {
                    // NeoForge's fluid container item model: the bucket with the fluid drawn in its drip mask
                    JsonObject textures = new JsonObject();
                    textures.addProperty("base", "minecraft:item/bucket");
                    textures.addProperty("fluid", "neoforge:item/mask/bucket_fluid_drip");
                    JsonObject itemModel = new JsonObject();
                    itemModel.addProperty("type", "neoforge:fluid_container");
                    itemModel.add("textures", textures);
                    itemModel.addProperty("fluid", BuiltInRegistries.FLUID.getKey(gtFluid).toString());
                    itemModel.addProperty("cover_is_mask", false);
                    itemModel.addProperty("flip_gas", gtFluid.getFluidType().isLighterThanAir());
                    itemModel.addProperty("apply_fluid_luminosity", gtFluid.getFluidType().getLightLevel() > 0);

                    GTDynamicResourcePack.addClientItem(BuiltInRegistries.ITEM.getKey(gtFluid.getBucket()), itemModel);
                }
            }
        }
    }

    // endregion
}
