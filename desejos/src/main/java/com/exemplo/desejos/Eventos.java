package com.exemplo.desejos;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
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
            if (tick % 20 == 10) procurarRitual(jogador);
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
            int y = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, dados.x[i], dados.z[i]);
            orbe.definirNumero(i);
            orbe.moveTo(dados.x[i] + 0.5, y + 0.5, dados.z[i] + 0.5, 0, 0);
            mundo.addFreshEntity(orbe);
            dados.colocada[i] = true;
            dados.setDirty();
        }
    }

    /** Sete orbes diferentes largadas a até 5 blocos umas das outras começam o ritual. */
    private static void procurarRitual(ServerPlayer jogador) {
        ServerLevel mundo = jogador.serverLevel();
        List<ItemEntity> soltas = mundo.getEntitiesOfClass(ItemEntity.class, jogador.getBoundingBox().inflate(16),
                item -> numero(item.getItem()) >= 0);
        for (ItemEntity centro : soltas) {
            ItemEntity[] sete = new ItemEntity[7];
            int achadas = 0;
            for (ItemEntity item : soltas) {
                int n = numero(item.getItem());
                if (sete[n] == null && item.distanceTo(centro) <= 5) {
                    sete[n] = item;
                    achadas++;
                }
            }
            if (achadas < 7 || !centro.onGround()) continue;
            Dragao dragao = DesejosMod.DRAGAO.get().create(mundo);
            if (dragao == null) return;
            dragao.moveTo(centro.getX(), centro.getY(), centro.getZ(), 0, 0);
            dragao.invocarPor(jogador);
            mundo.addFreshEntity(dragao);
            for (ItemEntity item : new ArrayList<>(List.of(sete))) item.discard();
            // as orbes já ganham novos esconderijos, longe daqui
            Dados.obter(jogador.server).sortear(centro.blockPosition(), mundo.random);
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

    /** Encolher muda a caixa de colisão e a altura dos olhos. */
    @SubscribeEvent
    public static void aoMedir(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player jogador) || !jogador.isAddedToWorld()) return;
        boolean encolhido = jogador.level().isClientSide
                ? com.exemplo.desejos.client.Cliente.encolhido(jogador.getId())
                : Desejos.poderes(jogador).getBoolean("encolhido");
        if (encolhido) {
            event.setNewSize(event.getNewSize().scale(0.5F));
            event.setNewEyeHeight(event.getNewEyeHeight() * 0.5F);
        }
    }
}
