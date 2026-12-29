package com.exemplo.desejos;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = DesejosMod.MODID)
public final class Eventos {
    @SubscribeEvent
    public static void aoEntrar(EntityJoinLevelEvent event) {
        // orbes largadas nunca somem
        if (event.getEntity() instanceof ItemEntity item && numero(item.getItem()) >= 0) item.setUnlimitedLifetime();
    }

    private static int numero(ItemStack pilha) {
        for (int i = 0; i < 7; i++) if (pilha.is(DesejosMod.ORBES.get(i).get())) return i;
        return -1;
    }

    @SubscribeEvent
    public static void aoPassarTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer servidor = event.getServer();
        int tick = servidor.getTickCount();
        for (ServerPlayer jogador : servidor.getPlayerList().getPlayers()) {
            Desejos.manter(jogador);
            if (tick % 40 == 0) {
                var p = Desejos.poderes(jogador);
                Rede.enviarPoderes(new Rede.Poderes(jogador.getId(), p.getBoolean("encolhido"),
                        p.getBoolean("pulo_duplo")));
            }
            if (tick % 20 == 0) colocarOrbes(servidor, jogador);
            if (tick % 2 == 0) assentarOrbes(jogador);
            if (tick % 20 == 10) procurarRitual(jogador);
            if (tick % 10 == 0 && (jogador.getMainHandItem().is(DesejosMod.RADAR.get())
                    || jogador.getOffhandItem().is(DesejosMod.RADAR.get()))) {
                Dados dados = Dados.obter(servidor);
                Rede.enviarRadar(jogador, dados.x, dados.z);
            }
        }
    }

    /** A orbe só aparece quando alguém chega perto e o terreno está carregado. */
    private static void colocarOrbes(MinecraftServer servidor, ServerPlayer jogador) {
        ServerLevel mundo = servidor.overworld();
        if (jogador.level() != mundo) return;
        Dados dados = Dados.obter(servidor);
        for (int i = 0; i < 7; i++) {
            if (dados.colocada[i] || Math.hypot(dados.x[i] - jogador.getX(), dados.z[i] - jogador.getZ()) > 80) continue;
            BlockPos coluna = new BlockPos(dados.x[i], 64, dados.z[i]);
            if (!mundo.hasChunkAt(coluna)) continue;
            Orbe orbe = DesejosMod.ORBE.get().create(mundo);
            if (orbe == null) continue;
            BlockPos chao = Chao.procurar(mundo, dados.x[i], dados.z[i], 48);
            if (chao == null) { // só água por aqui: muda o esconderijo
                dados.esconder(mundo, i);
                continue;
            }
            orbe.definirNumero(i);
            orbe.moveTo(chao.getX() + 0.5, chao.getY(), chao.getZ() + 0.5, 0, 0);
            dados.x[i] = chao.getX();
            dados.z[i] = chao.getZ();
            mundo.addFreshEntity(orbe);
            dados.colocada[i] = true;
            dados.setDirty();
        }
    }

    /** O item largado vira uma orbe 3D parada no chão. */
    private static void assentarOrbes(ServerPlayer jogador) {
        ServerLevel mundo = jogador.serverLevel();
        for (ItemEntity item : mundo.getEntitiesOfClass(ItemEntity.class, jogador.getBoundingBox().inflate(32),
                i -> numero(i.getItem()) >= 0
                        && (i.onGround() || i.tickCount > 100 || (i.tickCount > 20 && i.isInWater())))) {
            double x = item.getX(), y = item.getY(), z = item.getZ();
            if (!mundo.getFluidState(item.blockPosition()).isEmpty()) {
                BlockPos seco = Chao.procurar(mundo, item.getBlockX(), item.getBlockZ(), 32);
                if (seco == null) { // sem terra por perto: a orbe volta para o jogador
                    ItemStack pilha = item.getItem().copy();
                    item.discard();
                    ItemHandlerHelper.giveItemToPlayer(jogador, pilha);
                    continue;
                }
                x = seco.getX() + 0.5;
                y = seco.getY();
                z = seco.getZ() + 0.5;
            }
            Orbe orbe = DesejosMod.ORBE.get().create(mundo);
            if (orbe == null) return;
            orbe.definirNumero(numero(item.getItem()));
            orbe.definirLargada();
            orbe.moveTo(x, y, z, 0, 0);
            mundo.addFreshEntity(orbe);
            item.discard();
        }
    }

    /** Sete orbes diferentes a até 5 blocos umas das outras começam o ritual. */
    private static void procurarRitual(ServerPlayer jogador) {
        ServerLevel mundo = jogador.serverLevel();
        List<Orbe> soltas = mundo.getEntitiesOfClass(Orbe.class, jogador.getBoundingBox().inflate(16),
                orbe -> orbe.tickCount > 30);
        for (Orbe centro : soltas) {
            Orbe[] sete = new Orbe[7];
            int achadas = 0;
            for (Orbe orbe : soltas) {
                if (sete[orbe.numero()] == null && orbe.distanceTo(centro) <= 5) {
                    sete[orbe.numero()] = orbe;
                    achadas++;
                }
            }
            if (achadas < 7) continue;
            Dragao dragao = DesejosMod.DRAGAO.get().create(mundo);
            if (dragao == null) return;
            dragao.moveTo(centro.getX(), centro.getY(), centro.getZ(), 0, 0);
            dragao.invocarPor(jogador);
            mundo.addFreshEntity(dragao);
            for (Orbe orbe : new ArrayList<>(List.of(sete))) orbe.discard();
            // as orbes já ganham novos esconderijos, longe daqui
            Dados.obter(jogador.server).sortear(jogador.server.overworld(), centro.blockPosition());
            return;
        }
    }

    @SubscribeEvent
    public static void aoRegistrarComandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("desejos").requires(s -> s.hasPermission(2))
                .then(Commands.literal("dar").executes(ctx -> {
                    Player jogador = ctx.getSource().getPlayerOrException();
                    DesejosMod.ORBES.forEach(o -> ItemHandlerHelper.giveItemToPlayer(jogador, new ItemStack(o.get())));
                    return 1;
                }))
                .then(Commands.literal("onde").executes(ctx -> {
                    Dados d = Dados.obter(ctx.getSource().getServer());
                    for (int i = 0; i < 7; i++) {
                        String linha = "Orbe " + (i + 1) + ": X " + d.x[i] + " Z " + d.z[i];
                        ctx.getSource().sendSuccess(() -> Component.literal(linha), false);
                    }
                    return 1;
                })));
    }

    /**
     * O jogo decide a postura pelo tamanho normal e faria o jogador pequeno rastejar.
     * Por isso a postura é fixada enquanto ele estiver encolhido.
     */
    @SubscribeEvent
    public static void aoAtualizarJogador(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Player jogador = event.player;
        boolean encolhido = encolhido(jogador);
        boolean fixar = encolhido && !jogador.isPassenger() && !jogador.isSleeping() && !jogador.isFallFlying()
                && !jogador.isSwimming() && !(jogador.isInWater() && jogador.isSprinting());
        CompoundTag marca = jogador.getPersistentData();
        if (fixar) {
            jogador.setForcedPose(jogador.isShiftKeyDown() ? Pose.CROUCHING : Pose.STANDING);
            marca.putBoolean("desejos_postura", true);
        } else if (marca.getBoolean("desejos_postura")) {
            jogador.setForcedPose(null);
            marca.remove("desejos_postura");
        }
        // corrige o tamanho depois de renascer, trocar de dimensão ou voltar ao normal
        float altura = jogador.getBbHeight();
        if (encolhido && altura > 1.0F || !encolhido && altura < 1.0F && jogador.getPose() == Pose.STANDING) {
            jogador.refreshDimensions();
        }
    }

    private static boolean encolhido(Player jogador) {
        return jogador.level().isClientSide
                ? com.exemplo.desejos.client.Cliente.encolhido(jogador.getId())
                : Desejos.poderes(jogador).getBoolean("encolhido");
    }

    /** Encolher muda a caixa de colisão e a altura dos olhos. */
    @SubscribeEvent
    public static void aoMedir(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player jogador) || !jogador.isAddedToWorld()) return;
        if (encolhido(jogador)) {
            event.setNewSize(event.getNewSize().scale(0.5F));
            event.setNewEyeHeight(event.getNewEyeHeight() * 0.5F);
        }
    }
}
