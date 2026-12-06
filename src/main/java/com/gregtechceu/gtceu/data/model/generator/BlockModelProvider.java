package com.gregtechceu.gtceu.data.model.generator;

public class BlockModelProvider extends ModelProvider<BlockModelBuilder> {

    public BlockModelProvider(String modid, ExistingFileHelper existingFileHelper) {
        super(modid, BLOCK_FOLDER, BlockModelBuilder::new, existingFileHelper);
    }
}
