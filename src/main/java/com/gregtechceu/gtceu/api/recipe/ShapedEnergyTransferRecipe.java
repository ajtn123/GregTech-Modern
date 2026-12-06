package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.capability.IElectricItem;
import com.gregtechceu.gtceu.api.item.datacomponents.SimpleEnergyContent;
import com.gregtechceu.gtceu.common.data.GTRecipeSerializers;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.core.mixins.ShapedRecipeAccessor;
import com.gregtechceu.gtceu.utils.codec.GTStreamCodecUtils;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public class ShapedEnergyTransferRecipe extends ShapedRecipe {

    // spotless:off
    public static final MapCodec<ShapedEnergyTransferRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(val -> val.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(val -> val.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(val -> val.pattern),
            Ingredient.CODEC.fieldOf("chargeIngredient").forGetter(ShapedEnergyTransferRecipe::getChargeIngredient),
            Codec.BOOL.fieldOf("overrideCharge").forGetter(ShapedEnergyTransferRecipe::isOverrideCharge),
            Codec.BOOL.fieldOf("transferMaxCharge").forGetter(ShapedEnergyTransferRecipe::isTransferMaxCharge),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(val -> ((ShapedRecipeAccessor) val).getResult()))
            .apply(instance, ShapedEnergyTransferRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedEnergyTransferRecipe> STREAM_CODEC = GTStreamCodecUtils.composite(
            Recipe.CommonInfo.STREAM_CODEC, val -> val.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, val -> val.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, val -> val.pattern,
            Ingredient.CONTENTS_STREAM_CODEC, ShapedEnergyTransferRecipe::getChargeIngredient,
            ByteBufCodecs.BOOL, ShapedEnergyTransferRecipe::isOverrideCharge,
            ByteBufCodecs.BOOL, ShapedEnergyTransferRecipe::isTransferMaxCharge,
            ItemStackTemplate.STREAM_CODEC, val -> ((ShapedRecipeAccessor) val).getResult(),
            ShapedEnergyTransferRecipe::new);
    // spotless:on
    public static final RecipeSerializer<ShapedEnergyTransferRecipe> SERIALIZER = new RecipeSerializer<>(CODEC,
            STREAM_CODEC);

    @Getter
    private final Ingredient chargeIngredient;
    @Getter
    private final boolean transferMaxCharge;
    @Getter
    private final boolean overrideCharge;

    public ShapedEnergyTransferRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                      ShapedRecipePattern pattern, Ingredient chargeIngredient,
                                      boolean overrideCharge, boolean transferMaxCharge, ItemStackTemplate result) {
        super(commonInfo, bookInfo, pattern, result);
        this.chargeIngredient = chargeIngredient;
        this.transferMaxCharge = transferMaxCharge;
        this.overrideCharge = overrideCharge;
    }

    @Override
    public ItemStack assemble(CraftingInput craftingContainer) {
        ItemStack resultStack = super.assemble(craftingContainer);
        for (int i = 0; i < craftingContainer.size(); i++) {
            ItemStack stack = craftingContainer.getItem(i);
            if (stack.isEmpty() || !chargeIngredient.test(stack)) continue;
            IElectricItem electricItem = GTCapabilityHelper.getElectricItem(stack);
            if (electricItem != null) {
                resultStack.set(GTDataComponents.ENERGY_CONTENT,
                        new SimpleEnergyContent(electricItem.getMaxCharge(), electricItem.getCharge()));
                return resultStack;
            }
        }
        return resultStack;
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        // ShapedRecipe pins the serializer's type argument; the codec still receives this subclass
        return (RecipeSerializer) GTRecipeSerializers.CRAFTING_SHAPED_ENERGY_TRANSFER.get();
    }
}
