package com.exemplo.desejos;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/** Encontra terra firme: nada de água nem lava para as orbes. */
final class Chao {
    /** Procura em anéis ao redor de (x, z), só em terreno carregado. Devolve null se não achar. */
    static BlockPos procurar(ServerLevel mundo, int x, int z, int alcance) {
        for (int r = 0; r <= alcance; r += 2) {
            for (int dx = -r; dx <= r; dx += 2) {
                for (int dz = -r; dz <= r; dz += 2) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    if (!mundo.hasChunkAt(new BlockPos(x + dx, 64, z + dz))) continue;
                    int y = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
                    BlockPos pos = new BlockPos(x + dx, y, z + dz);
                    if (y > mundo.getMinBuildHeight() && mundo.getFluidState(pos).isEmpty()
                            && mundo.getFluidState(pos.below()).isEmpty()
                            && mundo.getBlockState(pos.below()).isFaceSturdy(mundo, pos.below(),
                            net.minecraft.core.Direction.UP)) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    /** Previsão do gerador, sem carregar o terreno: o chão ali fica acima do mar? */
    static boolean pareceSeco(ServerLevel mundo, int x, int z) {
        var fonte = mundo.getChunkSource();
        return fonte.getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, mundo, fonte.randomState())
                > fonte.getGenerator().getSeaLevel();
    }
}
