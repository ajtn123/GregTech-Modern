package com.gregtechceu.gtceu.data;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.data.model.generator.ExistingFileHelper;

import com.tterrag.registrate.providers.GeneratorType;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateTagsProvider;

// Custom registrate data provider types
public class GTProviderTypes {

    // spotless:off
    public static final ProviderType<RegistrateTagsProvider.IntrinsicImpl<Material>> MATERIAL_TAGS = ProviderType
            .registerIntrinsicTag("tags/material", "materials", GTRegistries.Keys.MATERIAL, Material::getKey);

    public static final ProviderType<RegistrateTagsProvider.IntrinsicImpl<TagPrefix>> TAG_PREFIX_TAGS = ProviderType
            .registerIntrinsicTag("tags/tag_prefix", "tag_prefixes", GTRegistries.Keys.TAG_PREFIX, TagPrefix::getKey);

    /**
     * GT's blockstates and models. Registrate's own blockstate and item model generators are vanilla model
     * templates; GT's models are built with {@link GTBlockstateProvider}'s builders, which also run at runtime.
     */
    public static final ProviderType<GTBlockstateProvider> GT_BLOCKSTATE = ProviderType
            .registerClientProvider("gt_blockstate", () -> c -> new GTBlockstateProvider(c.parent(), c.output(),
                    new ExistingFileHelper(c.event()::getResourceManager, true)));

    /**
     * GT's item models, run by {@link #GT_BLOCKSTATE}'s provider after the blocks, so block item models can extend
     * the block models.
     */
    public static final GeneratorType<GTBlockstateProvider> GT_ITEM_MODEL = new GeneratorType<>() {};

    // spotless:on
}
