/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.Dragao;
import com.exemplo.desejos.client.Cliente;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Rede {
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("desejos", "main"), () -> "1", "1"::equals, "1"::equals);

    public static void registrar() {
        CANAL.registerMessage(0, Abrir.class, (m, b) -> {
            b.writeInt(m.dragao);
            b.writeBoolean(m.colisao);
            b.writeBoolean(m.encolhido);
        }, b -> new Abrir(b.readInt(), b.readBoolean(), b.readBoolean()), (m, c) -> Rede.noCliente(c, () -> Cliente.abrirTela(m.dragao, m.colisao, m.encolhido)));
        CANAL.registerMessage(1, Poderes.class, (m, b) -> {
            b.writeInt(m.jogador);
            b.writeBoolean(m.encolhido);
            b.writeBoolean(m.puloDuplo);
        }, b -> new Poderes(b.readInt(), b.readBoolean(), b.readBoolean()), (m, c) -> Rede.noCliente(c, () -> Cliente.receberPoderes(m.jogador, m.encolhido, m.puloDuplo)));
        CANAL.registerMessage(2, Escolha.class, (m, b) -> {
            b.writeInt(m.dragao);
            b.writeInt(m.desejo);
            b.writeInt(m.detalhe);
        }, b -> new Escolha(b.readInt(), b.readInt(), b.readInt()), (m, c) -> {
            ServerPlayer jogador = ((NetworkEvent.Context)c.get()).getSender();
            ((NetworkEvent.Context)c.get()).enqueueWork(() -> {
                Entity patt2121$temp;
                if (jogador != null && (patt2121$temp = jogador.level().getEntity(m.dragao)) instanceof Dragao) {
                    Dragao dragao = (Dragao)patt2121$temp;
                    dragao.escolher(jogador, m.desejo, m.detalhe);
                }
            });
            ((NetworkEvent.Context)c.get()).setPacketHandled(true);
        });
        CANAL.registerMessage(4, Radar.class, (m, b) -> {
            b.writeVarIntArray(m.x);
            b.writeVarIntArray(m.z);
        }, b -> new Radar(b.readVarIntArray(), b.readVarIntArray()), (m, c) -> Rede.noCliente(c, () -> com.exemplo.desejos.client.Radar.receber(m.x, m.z)));
        CANAL.registerMessage(3, Pulo.class, (m, b) -> {}, b -> new Pulo(), (m, c) -> {
            ServerPlayer jogador = ((NetworkEvent.Context)c.get()).getSender();
            ((NetworkEvent.Context)c.get()).enqueueWork(() -> {
                if (jogador != null && Desejos.poderes((Player)jogador).getBoolean("pulo_duplo")) {
                    jogador.resetFallDistance();
                }
            });
            ((NetworkEvent.Context)c.get()).setPacketHandled(true);
        });
    }

    public static void enviarRadar(ServerPlayer jogador, int[] x, int[] z) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), (Object)new Radar((int[])x.clone(), (int[])z.clone()));
    }

    private static void noCliente(Supplier<NetworkEvent.Context> contexto, Runnable acao) {
        contexto.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> acao::run));
        contexto.get().setPacketHandled(true);
    }

    public static void abrirDesejos(ServerPlayer jogador, int dragao, boolean colisao) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), (Object)new Abrir(dragao, colisao, Desejos.poderes((Player)jogador).getBoolean("encolhido")));
    }

    public static void enviarPoderes(Poderes poderes) {
        CANAL.send(PacketDistributor.ALL.noArg(), (Object)poderes);
    }

    public static void escolher(int dragao, int desejo, int detalhe) {
        CANAL.sendToServer((Object)new Escolha(dragao, desejo, detalhe));
    }

    public static void pulei() {
        CANAL.sendToServer((Object)new Pulo());
    }

    public record Abrir(int dragao, boolean colisao, boolean encolhido) {
    }

    public record Poderes(int jogador, boolean encolhido, boolean puloDuplo) {
    }

    public record Escolha(int dragao, int desejo, int detalhe) {
    }

    public record Radar(int[] x, int[] z) {
    }

    public record Pulo() {
    }
}

