package com.gregtechceu.gtceu.gametest.framework;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;

/**
 * A {@link GameTestHelper} whose relative positions start one block below the test's structure, as they did before
 * 26.1, when they were relative to the structure block under it. GT's tests and their templates use these positions;
 * 26.1 starts them at the structure's corner.
 */
public class LegacyOriginGameTestHelper extends GameTestHelper {

    public LegacyOriginGameTestHelper(GameTestInfo testInfo) {
        super(testInfo);
    }

    private BlockPos origin() {
        return this.testInfo.getTestOrigin().below();
    }

    @Override
    public BlockPos absolutePos(BlockPos relativePos) {
        BlockPos origin = origin();
        return StructureTemplate.transform(origin.offset(relativePos), Mirror.NONE, this.testInfo.getRotation(),
                origin);
    }

    @Override
    public BlockPos relativePos(BlockPos absolutePos) {
        BlockPos origin = origin();
        Rotation inverseRotation = this.testInfo.getRotation().getRotated(Rotation.CLOCKWISE_180);
        return StructureTemplate.transform(absolutePos, Mirror.NONE, inverseRotation, origin).subtract(origin);
    }

    @Override
    public Vec3 absoluteVec(Vec3 relativeVec) {
        BlockPos origin = origin();
        return StructureTemplate.transform(Vec3.atLowerCornerOf(origin).add(relativeVec), Mirror.NONE,
                this.testInfo.getRotation(), origin);
    }

    @Override
    public Vec3 relativeVec(Vec3 absoluteVec) {
        BlockPos origin = origin();
        return StructureTemplate.transform(absoluteVec.subtract(Vec3.atLowerCornerOf(origin)), Mirror.NONE,
                this.testInfo.getRotation(), origin);
    }
}
