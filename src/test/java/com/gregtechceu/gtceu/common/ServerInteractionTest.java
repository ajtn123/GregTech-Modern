package com.gregtechceu.gtceu.common;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.block.LampBlock;
import com.gregtechceu.gtceu.common.capability.MedicalConditionTracker;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMedicalConditions;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.behavior.FertilizerBehavior;
import com.gregtechceu.gtceu.gametest.framework.GameTest;
import com.gregtechceu.gtceu.gametest.framework.GameTestHolder;
import com.gregtechceu.gtceu.gametest.framework.PrefixGameTestTemplate;
import com.gregtechceu.gtceu.utils.EntityDamageUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class ServerInteractionTest {

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ServerInteraction")
    public static void thermalDamageAndImmunity(GameTestHelper helper) {
        var cow = helper.spawn(EntityType.COW, 2, 2, 2);
        var health = cow.getHealth();
        cow.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
        EntityDamageUtil.applyHeatDamage(cow, 2);
        helper.assertValueEqual(cow.getHealth(), health, "Fire resistance prevents heat damage");
        cow.removeEffect(MobEffects.FIRE_RESISTANCE);
        EntityDamageUtil.applyHeatDamage(cow, 2);
        helper.assertValueEqual(cow.getHealth(), health - 2, "Heat applied once");
        var other = helper.spawn(EntityType.COW, 1, 2, 2);
        EntityDamageUtil.applyFrostDamage(other, 1);
        helper.assertValueEqual(other.getHealth(), other.getMaxHealth() - 1, "Frost applied once");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ServerInteraction")
    public static void medicalAttachmentFields(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var tracker = new MedicalConditionTracker(player);
        tracker.progressCondition(GTMedicalConditions.NAUSEA.get(), 2.5f);
        var registries = player.registryAccess();
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        tracker.serialize(output);
        var saved = output.buildResult();
        helper.assertValueEqual(saved, tracker.serializeNBT(registries), "Attachment fields must stay at the root");
        helper.assertValueEqual(saved.getListOrEmpty("medical_conditions").size(), 1, "Non-empty medical history");
        var copy = new MedicalConditionTracker(player);
        copy.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, registries, saved));
        helper.assertValueEqual(copy.serializeNBT(registries), saved, "Medical progression survives loading");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ServerInteraction")
    public static void lampPickBlock(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.CREATIVE);
        var lamp = GTBlocks.LAMPS.get(DyeColor.BLUE).get();
        var state = lamp.defaultBlockState().setValue(LampBlock.INVERTED, true).setValue(LampBlock.BLOOM, false);
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        var stack = state.getCloneItemStack(pos, helper.getLevel(), false, player);
        helper.assertTrue(stack.is(lamp.asItem()), "Pick the correct lamp colour");
        helper.assertValueEqual(stack.get(GTDataComponents.LAMP_DATA), lamp.getDataFromState(state),
                "Pick block retains lamp settings");
        helper.succeed();
    }

    @TestHolder
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "ServerInteraction")
    public static void fertilizeCrop(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var hand = InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, new ItemStack(Items.BONE_MEAL, 2));
        var pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos.below(), Blocks.FARMLAND);
        helper.setBlock(pos, Blocks.WHEAT);
        var target = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false);
        var result = new FertilizerBehavior().useOn(new UseOnContext(player, hand, hit));
        helper.assertValueEqual(result, InteractionResult.SUCCESS, "Applied fertilizer");
        helper.assertTrue(helper.getBlockState(pos).getValue(CropBlock.AGE) > 0, "Wheat has grown");
        helper.assertValueEqual(player.getItemInHand(hand).getCount(), 1, "Consumed one fertilizer");
        helper.succeed();
    }
}
