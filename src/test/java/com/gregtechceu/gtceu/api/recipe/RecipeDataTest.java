package com.gregtechceu.gtceu.api.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.recipe.ingredient.IntProviderIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredientExtensions;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.recipe.condition.AdjacentBlockCondition;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

import io.netty.buffer.Unpooled;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class RecipeDataTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "RecipeData")
    public static void conditionAndCopyTagWireFormat(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var condition = AdjacentBlockCondition.fromBlocks(Blocks.IRON_BLOCK, Blocks.GOLD_BLOCK);
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var encoded = RecipeCondition.CODEC.encodeStart(ops, condition).getOrThrow();
        var tag = new CompoundTag();
        tag.putString("recipe", "example");
        var component = GTDataComponents.DATA_COPY_TAG.get().streamCodec();
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries, ConnectionType.NEOFORGE);
        try {
            condition.toNetwork(buf);
            component.encode(buf, CustomData.of(tag));
            helper.assertValueEqual(buf.readNbt(NbtAccounter.defaultQuota()), encoded, "Condition uses registry NBT");
            helper.assertValueEqual(buf.readNbt(), tag, "Copy data uses compound NBT");
            buf.writeNbt(encoded);
            buf.writeNbt(tag);
            var decoded = RecipeCondition.fromNetwork(buf);
            helper.assertValueEqual(decoded.serialize(registries), condition.serialize(registries),
                    "Block holders retain their registry keys");
            helper.assertValueEqual(component.decode(buf).copyTag(), tag, "Read the same compound back");
            helper.assertFalse(buf.isReadable(), "No extra bytes between fields");
        } finally {
            buf.release();
        }
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "RecipeData")
    public static void rangedIngredientItems(GameTestHelper helper) {
        var simple = Ingredient.of(Items.COAL, Items.CHARCOAL);
        var ranged = IntProviderIngredient.of(simple, UniformInt.of(2, 5));
        var wrapped = ranged.toVanilla();
        helper.assertFalse(SizedIngredientExtensions.hasNoItems(wrapped), "Custom ingredient has matching items");
        helper.assertValueEqual(SizedIngredientExtensions.itemHolders(wrapped).toList(),
                SizedIngredientExtensions.itemHolders(simple).toList(), "Retain matching item order");
        var sample = ranged.getMaxSizeStack();
        helper.assertTrue(sample.is(Items.COAL) && sample.getCount() == 5, "First matching item at maximum count");
        helper.succeed();
    }
}
