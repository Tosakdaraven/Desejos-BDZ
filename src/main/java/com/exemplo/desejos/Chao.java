/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerChunkCache
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.LevelHeightAccessor
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 */
package com.exemplo.desejos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

final class Chao {
    Chao() {
    }

    static BlockPos procurar(ServerLevel mundo, int x, int z, int alcance) {
        for (int r = 0; r <= alcance; r += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || !mundo.hasChunkAt(new BlockPos(x + dx, 64, z + dz))) continue;
                    int y = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
                    BlockPos pos = new BlockPos(x + dx, y, z + dz);
                    if (y <= mundo.getMinBuildHeight() || !mundo.getFluidState(pos).isEmpty() || !mundo.getFluidState(pos.below()).isEmpty() || !mundo.getBlockState(pos.below()).isFaceSturdy((BlockGetter)mundo, pos.below(), Direction.UP)) continue;
                    return pos;
                }
            }
        }
        return null;
    }

    static boolean pareceSeco(ServerLevel mundo, int x, int z) {
        ServerChunkCache fonte = mundo.getChunkSource();
        return fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, (LevelHeightAccessor)mundo, fonte.randomState()) > fonte.getGenerator().getSeaLevel();
    }
}

