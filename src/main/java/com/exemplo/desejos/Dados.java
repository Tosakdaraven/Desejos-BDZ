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
        Dados dados = (Dados)servidor.m_129783_().m_8895_().m_164861_(Dados::carregar, Dados::new, "desejos");
        if (!dados.sorteado) {
            dados.sortear(servidor.m_129783_(), servidor.m_129783_().m_220360_());
        }
        return dados;
    }

    public void sortear(ServerLevel mundo, BlockPos centro) {
        double base = mundo.f_46441_.m_188500_() * Math.PI * 2.0;
        for (int i = 0; i < 7; ++i) {
            this.escolher(mundo, i, centro, base + (double)i * Math.PI * 2.0 / 7.0);
        }
        this.sorteado = true;
        this.m_77762_();
    }

    public void registrar(int i, int novoX, int novoZ) {
        if (this.x[i] == novoX && this.z[i] == novoZ && this.colocada[i]) {
            return;
        }
        this.x[i] = novoX;
        this.z[i] = novoZ;
        this.colocada[i] = true;
        this.m_77762_();
    }

    public void esconder(ServerLevel mundo, int i) {
        this.escolher(mundo, i, mundo.m_220360_(), mundo.f_46441_.m_188500_() * Math.PI * 2.0);
        this.m_77762_();
    }

    private void escolher(ServerLevel mundo, int i, BlockPos centro, double rumo) {
        for (int tentativa = 0; tentativa < 40; ++tentativa) {
            double angulo = rumo + (mundo.f_46441_.m_188500_() - 0.5) * (0.3 + (double)tentativa * 0.03);
            int distancia = 1500 + mundo.f_46441_.m_188503_(2500);
            this.x[i] = centro.m_123341_() + (int)(Math.cos(angulo) * (double)distancia);
            this.z[i] = centro.m_123343_() + (int)(Math.sin(angulo) * (double)distancia);
            if (Chao.pareceSeco(mundo, this.x[i], this.z[i])) break;
        }
        this.colocada[i] = false;
    }

    private static Dados carregar(CompoundTag tag) {
        Dados d = new Dados();
        for (int i = 0; i < 7; ++i) {
            d.x[i] = tag.m_128451_("x" + i);
            d.z[i] = tag.m_128451_("z" + i);
            d.colocada[i] = tag.m_128471_("c" + i);
        }
        d.sorteado = true;
        return d;
    }

    public CompoundTag m_7176_(CompoundTag tag) {
        for (int i = 0; i < 7; ++i) {
            tag.m_128405_("x" + i, this.x[i]);
            tag.m_128405_("z" + i, this.z[i]);
            tag.m_128379_("c" + i, this.colocada[i]);
        }
        return tag;
    }
}

