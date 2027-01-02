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
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || !mundo.m_46805_(new BlockPos(x + dx, 64, z + dz))) continue;
                    int y = mundo.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
                    BlockPos pos = new BlockPos(x + dx, y, z + dz);
                    if (y <= mundo.m_141937_() || !mundo.m_6425_(pos).m_76178_() || !mundo.m_6425_(pos.m_7495_()).m_76178_() || !mundo.m_8055_(pos.m_7495_()).m_60783_((BlockGetter)mundo, pos.m_7495_(), Direction.UP)) continue;
                    return pos;
                }
            }
        }
        return null;
    }

    static boolean pareceSeco(ServerLevel mundo, int x, int z) {
        ServerChunkCache fonte = mundo.m_7726_();
        return fonte.m_8481_().m_214096_(x, z, Heightmap.Types.OCEAN_FLOOR_WG, (LevelHeightAccessor)mundo, fonte.m_214994_()) > fonte.m_8481_().m_6337_();
    }
}

