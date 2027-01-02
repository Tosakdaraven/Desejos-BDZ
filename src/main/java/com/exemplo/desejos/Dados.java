/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.saveddata.SavedData
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Chao;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class Dados
extends SavedData {
    public final int[] x = new int[7];
    public final int[] z = new int[7];
    public final boolean[] colocada = new boolean[7];
    private boolean sorteado;

    public static Dados obter(MinecraftServer servidor) {
        Dados dados = (Dados)servidor.overworld().getDataStorage().computeIfAbsent(Dados::carregar, Dados::new, "desejos");
        if (!dados.sorteado) {
            dados.sortear(servidor.overworld(), servidor.overworld().getSharedSpawnPos());
        }
        return dados;
    }

    public void sortear(ServerLevel mundo, BlockPos centro) {
        double base = mundo.random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < 7; ++i) {
            this.escolher(mundo, i, centro, base + (double)i * Math.PI * 2.0 / 7.0);
        }
        this.sorteado = true;
        this.setDirty();
    }

    public void registrar(int i, int novoX, int novoZ) {
        if (this.x[i] == novoX && this.z[i] == novoZ && this.colocada[i]) {
            return;
        }
        this.x[i] = novoX;
        this.z[i] = novoZ;
        this.colocada[i] = true;
        this.setDirty();
    }

    public void esconder(ServerLevel mundo, int i) {
        this.escolher(mundo, i, mundo.getSharedSpawnPos(), mundo.random.nextDouble() * Math.PI * 2.0);
        this.setDirty();
    }

    private void escolher(ServerLevel mundo, int i, BlockPos centro, double rumo) {
        for (int tentativa = 0; tentativa < 40; ++tentativa) {
            double angulo = rumo + (mundo.random.nextDouble() - 0.5) * (0.3 + (double)tentativa * 0.03);
            int distancia = 1500 + mundo.random.lambda$static$0(2500);
            this.x[i] = centro.getX() + (int)(Math.cos(angulo) * (double)distancia);
            this.z[i] = centro.getZ() + (int)(Math.sin(angulo) * (double)distancia);
            if (Chao.pareceSeco(mundo, this.x[i], this.z[i])) break;
        }
        this.colocada[i] = false;
    }

    private static Dados carregar(CompoundTag tag) {
        Dados d = new Dados();
        for (int i = 0; i < 7; ++i) {
            d.x[i] = tag.getInt("x" + i);
            d.z[i] = tag.getInt("z" + i);
            d.colocada[i] = tag.getBoolean("c" + i);
        }
        d.sorteado = true;
        return d;
    }

    public CompoundTag save(CompoundTag tag) {
        for (int i = 0; i < 7; ++i) {
            tag.putInt("x" + i, this.x[i]);
            tag.putInt("z" + i, this.z[i]);
            tag.putBoolean("c" + i, this.colocada[i]);
        }
        return tag;
    }
}

