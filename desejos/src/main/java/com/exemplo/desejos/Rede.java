package com.exemplo.desejos;

import com.exemplo.desejos.client.Cliente;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class Rede {
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DesejosMod.MODID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Abrir(int dragao, boolean colisao, boolean encolhido) {}
    public record Escolha(int dragao, int desejo, int detalhe) {}
    public record Poderes(int jogador, boolean encolhido, boolean puloDuplo) {}
    public record Pulo() {}

    public static void registrar() {
        CANAL.registerMessage(0, Abrir.class, (m, b) -> {
            b.writeInt(m.dragao);
            b.writeBoolean(m.colisao);
            b.writeBoolean(m.encolhido);
        }, b -> new Abrir(b.readInt(), b.readBoolean(), b.readBoolean()), (m, c) -> noCliente(c,
                () -> Cliente.abrirTela(m.dragao, m.colisao, m.encolhido)));
        CANAL.registerMessage(1, Poderes.class, (m, b) -> {
            b.writeInt(m.jogador);
            b.writeBoolean(m.encolhido);
            b.writeBoolean(m.puloDuplo);
        }, b -> new Poderes(b.readInt(), b.readBoolean(), b.readBoolean()), (m, c) -> noCliente(c,
                () -> Cliente.receberPoderes(m.jogador, m.encolhido, m.puloDuplo)));
        CANAL.registerMessage(2, Escolha.class, (m, b) -> {
            b.writeInt(m.dragao);
            b.writeInt(m.desejo);
            b.writeInt(m.detalhe);
        }, b -> new Escolha(b.readInt(), b.readInt(), b.readInt()), (m, c) -> {
            ServerPlayer jogador = c.get().getSender();
            c.get().enqueueWork(() -> {
                if (jogador != null && jogador.level().getEntity(m.dragao) instanceof Dragao dragao) {
                    dragao.escolher(jogador, m.desejo, m.detalhe);
                }
            });
            c.get().setPacketHandled(true);
        });
        CANAL.registerMessage(4, Radar.class, (m, b) -> {
            b.writeVarIntArray(m.x);
            b.writeVarIntArray(m.z);
        }, b -> new Radar(b.readVarIntArray(), b.readVarIntArray()), (m, c) -> noCliente(c,
                () -> com.exemplo.desejos.client.Radar.receber(m.x, m.z)));
        CANAL.registerMessage(3, Pulo.class, (m, b) -> {}, b -> new Pulo(), (m, c) -> {
            ServerPlayer jogador = c.get().getSender();
            c.get().enqueueWork(() -> {
                if (jogador != null && Desejos.poderes(jogador).getBoolean("pulo_duplo")) jogador.resetFallDistance();
            });
            c.get().setPacketHandled(true);
        });
    }

    public record Radar(int[] x, int[] z) {}

    public static void enviarRadar(ServerPlayer jogador, int[] x, int[] z) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), new Radar(x.clone(), z.clone()));
    }

    private static void noCliente(Supplier<NetworkEvent.Context> contexto, Runnable acao) {
        contexto.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> acao::run));
        contexto.get().setPacketHandled(true);
    }

    public static void abrirDesejos(ServerPlayer jogador, int dragao, boolean colisao) {
        CANAL.send(PacketDistributor.PLAYER.with(() -> jogador), new Abrir(dragao, colisao, Desejos.poderes(jogador).getBoolean("encolhido")));
    }

    public static void enviarPoderes(Poderes poderes) {
        CANAL.send(PacketDistributor.ALL.noArg(), poderes);
    }

    public static void escolher(int dragao, int desejo, int detalhe) {
        CANAL.sendToServer(new Escolha(dragao, desejo, detalhe));
    }

    public static void pulei() {
        CANAL.sendToServer(new Pulo());
    }
}
