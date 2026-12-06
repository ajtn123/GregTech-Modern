package com.gregtechceu.gtceu.data.model.generator;

import net.minecraft.resources.Identifier;

public class ItemModelProvider extends ModelProvider<ItemModelBuilder> {

    public ItemModelProvider(String modid, ExistingFileHelper existingFileHelper) {
        super(modid, ITEM_FOLDER, ItemModelBuilder::new, existingFileHelper);
    }

    public ItemModelBuilder basicItem(Identifier item) {
        return getBuilder(item.toString())
                .parent(new ModelFile.UncheckedModelFile("item/generated"))
                .texture("layer0", item.withPrefix("item/"));
    }
}
