package com.gregtechceu.gtceu.data.model;

import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The GT blocks whose blockstates Registrate's model provider writes with vanilla's generators during data generation.
 */
public final class VanillaGeneratedBlocks {

    public static final Set<Block> BLOCKS = ConcurrentHashMap.newKeySet();

    private VanillaGeneratedBlocks() {}
}
