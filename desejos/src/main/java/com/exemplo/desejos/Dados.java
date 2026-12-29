package com.exemplo.desejos;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Onde está cada orbe e se ela já foi colocada no mundo. */
public class Dados extends SavedData {
    public final int[] x = new int[7], z = new int[7];
    public final boolean[] colocada = new boolean[7];
    private boolean sorteado;

    public static Dados obter(MinecraftServer servidor) {
        Dados dados = servidor.overworld().getDataStorage()
                .computeIfAbsent(Dados::carregar, Dados::new, DesejosMod.MODID);
        if (!dados.sorteado) dados.sortear(servidor.overworld(), servidor.overworld().getSharedSpawnPos());
        return dados;
    }

    /** Sete direções diferentes, para as orbes ficarem bem longe umas das outras. */
    public void sortear(ServerLevel mundo, BlockPos centro) {
        double base = mundo.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 7; i++) escolher(mundo, i, centro, base + i * Math.PI * 2 / 7);
        sorteado = true;
        setDirty();
    }

    public void registrar(int i, int novoX, int novoZ) {
        if (x[i] == novoX && z[i] == novoZ && colocada[i]) return;
        x[i] = novoX;
        z[i] = novoZ;
        colocada[i] = true;
        setDirty();
    }

    public void esconder(ServerLevel mundo, int i) {
        escolher(mundo, i, mundo.getSharedSpawnPos(), mundo.random.nextDouble() * Math.PI * 2);
        setDirty();
    }

    /** Tenta vários pontos naquela direção até achar um que não seja mar nem rio. */
    private void escolher(ServerLevel mundo, int i, BlockPos centro, double rumo) {
        for (int tentativa = 0; tentativa < 40; tentativa++) {
            double angulo = rumo + (mundo.random.nextDouble() - 0.5) * (0.3 + tentativa * 0.03);
            int distancia = 1500 + mundo.random.nextInt(2500);
            x[i] = centro.getX() + (int) (Math.cos(angulo) * distancia);
            z[i] = centro.getZ() + (int) (Math.sin(angulo) * distancia);
            if (Chao.pareceSeco(mundo, x[i], z[i])) break;
        }
        colocada[i] = false;
    }

    private static Dados carregar(CompoundTag tag) {
        Dados d = new Dados();
        for (int i = 0; i < 7; i++) {
            d.x[i] = tag.getInt("x" + i);
            d.z[i] = tag.getInt("z" + i);
            d.colocada[i] = tag.getBoolean("c" + i);
        }
        d.sorteado = true;
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        for (int i = 0; i < 7; i++) {
            tag.putInt("x" + i, x[i]);
            tag.putInt("z" + i, z[i]);
            tag.putBoolean("c" + i, colocada[i]);
        }
        return tag;
    }
}
