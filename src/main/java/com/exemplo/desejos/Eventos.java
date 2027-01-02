/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.core.BlockPos
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.EntityEvent$Size
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.items.ItemHandlerHelper
 *  net.minecraftforge.registries.RegistryObject
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Chao;
import com.exemplo.desejos.Dados;
import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.DesejosMod;
import com.exemplo.desejos.Dragao;
import com.exemplo.desejos.Orbe;
import com.exemplo.desejos.Rede;
import com.exemplo.desejos.client.Cliente;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid="desejos")
public final class Eventos {
    @SubscribeEvent
    public static void aoEntrar(EntityJoinLevelEvent event) {
        ItemEntity item;
        Entity entity = event.getEntity();
        if (entity instanceof ItemEntity && Eventos.numero((item = (ItemEntity)entity).getItem()) >= 0) {
            item.setUnlimitedLifetime();
        }
    }

    private static int numero(ItemStack pilha) {
        for (int i = 0; i < 7; ++i) {
            if (!pilha.is((Item)DesejosMod.ORBES.get(i).get())) continue;
            return i;
        }
        return -1;
    }

    @SubscribeEvent
    public static void aoPassarTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer servidor = event.getServer();
        int tick = servidor.getTickCount();
        for (ServerPlayer jogador : servidor.getPlayerList().getPlayers()) {
            Desejos.manter(jogador);
            if (tick % 40 == 0) {
                CompoundTag p = Desejos.poderes((Player)jogador);
                Rede.enviarPoderes(new Rede.Poderes(jogador.getId(), p.getBoolean("encolhido"), p.getBoolean("pulo_duplo")));
            }
            if (tick % 20 == 0) {
                Eventos.colocarOrbes(servidor, jogador);
            }
            if (tick % 2 == 0) {
                Eventos.assentarOrbes(jogador);
            }
            if (tick % 20 == 10) {
                Eventos.procurarRitual(jogador);
            }
            if (tick % 10 != 0 || !jogador.getMainHandItem().is((Item)DesejosMod.RADAR.get()) && !jogador.getOffhandItem().is((Item)DesejosMod.RADAR.get())) continue;
            Dados dados = Dados.obter(servidor);
            Rede.enviarRadar(jogador, dados.x, dados.z);
        }
    }

    private static void colocarOrbes(MinecraftServer servidor, ServerPlayer jogador) {
        ServerLevel mundo = servidor.overworld();
        if (jogador.level() != mundo) {
            return;
        }
        Dados dados = Dados.obter(servidor);
        for (int i = 0; i < 7; ++i) {
            Orbe orbe;
            BlockPos coluna;
            if (dados.colocada[i] || Math.hypot((double)dados.x[i] - jogador.getX(), (double)dados.z[i] - jogador.getZ()) > 80.0 || !mundo.hasChunkAt(coluna = new BlockPos(dados.x[i], 64, dados.z[i])) || (orbe = (Orbe)((EntityType)DesejosMod.ORBE.get()).create((Level)mundo)) == null) continue;
            BlockPos chao = Chao.procurar(mundo, dados.x[i], dados.z[i], 48);
            if (chao == null) {
                dados.esconder(mundo, i);
                continue;
            }
            orbe.definirNumero(i);
            orbe.moveTo((double)chao.getX() + 0.5, chao.getY(), (double)chao.getZ() + 0.5, 0.0f, 0.0f);
            dados.x[i] = chao.getX();
            dados.z[i] = chao.getZ();
            mundo.addFreshEntity((Entity)orbe);
            dados.colocada[i] = true;
            dados.setDirty();
        }
    }

    private static void assentarOrbes(ServerPlayer jogador) {
        ServerLevel mundo = jogador.serverLevel();
        for (ItemEntity item : mundo.getEntitiesOfClass(ItemEntity.class, jogador.getBoundingBox().inflate(32.0), i -> Eventos.numero(i.getItem()) >= 0 && (i.onGround() || i.tickCount > 100 || i.tickCount > 20 && i.isInWater()))) {
            Orbe orbe;
            double x = item.getX();
            double y = item.getY();
            double z = item.getZ();
            if (!mundo.getFluidState(item.blockPosition()).isEmpty()) {
                BlockPos seco = Chao.procurar(mundo, item.getBlockX(), item.getBlockZ(), 32);
                if (seco == null) {
                    ItemStack pilha = item.getItem().copy();
                    item.discard();
                    ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)pilha);
                    continue;
                }
                x = (double)seco.getX() + 0.5;
                y = seco.getY();
                z = (double)seco.getZ() + 0.5;
            }
            if ((orbe = (Orbe)((EntityType)DesejosMod.ORBE.get()).create((Level)mundo)) == null) {
                return;
            }
            orbe.definirNumero(Eventos.numero(item.getItem()));
            orbe.definirLargada();
            orbe.moveTo(x, y, z, 0.0f, 0.0f);
            mundo.addFreshEntity((Entity)orbe);
            item.discard();
        }
    }

    private static void procurarRitual(ServerPlayer jogador) {
        ServerLevel mundo = jogador.serverLevel();
        List<Orbe> soltas = mundo.getEntitiesOfClass(Orbe.class, jogador.getBoundingBox().inflate(16.0), orbe -> orbe.tickCount > 30);
        for (Orbe centro : soltas) {
            Orbe[] sete = new Orbe[7];
            int achadas = 0;
            for (Orbe orbe2 : soltas) {
                if (sete[orbe2.numero()] != null || !(orbe2.distanceTo(centro) <= 5.0f)) continue;
                sete[orbe2.numero()] = orbe2;
                ++achadas;
            }
            if (achadas < 7) continue;
            Dragao dragao = (Dragao)((EntityType)DesejosMod.DRAGAO.get()).create((Level)mundo);
            if (dragao == null) {
                return;
            }
            dragao.moveTo(centro.getX(), centro.getY(), centro.getZ(), 0.0f, 0.0f);
            dragao.invocarPor(jogador);
            mundo.addFreshEntity((Entity)dragao);
            for (Orbe orbe3 : new ArrayList<Orbe>(List.of(sete))) {
                orbe3.discard();
            }
            Dados.obter(jogador.server).sortear(jogador.server.overworld(), centro.blockPosition());
            return;
        }
    }

    @SubscribeEvent
    public static void aoRegistrarComandos(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"desejos").requires(s -> s.hasPermission(2))).then(Commands.literal((String)"dar").executes(ctx -> {
            ServerPlayer jogador = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
            DesejosMod.ORBES.forEach(arg_0 -> Eventos.lambda$aoRegistrarComandos$3((Player)jogador, arg_0));
            return 1;
        }))).then(Commands.literal((String)"onde").executes(ctx -> {
            Dados d = Dados.obter(((CommandSourceStack)ctx.getSource()).getServer());
            for (int i = 0; i < 7; ++i) {
                String linha = "Orbe " + (i + 1) + ": X " + d.x[i] + " Z " + d.z[i];
                ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal((String)linha), false);
            }
            return 1;
        })));
    }

    @SubscribeEvent
    public static void aoAtualizarJogador(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Player jogador = event.player;
        boolean encolhido = Eventos.encolhido(jogador);
        boolean fixar = encolhido && !jogador.isPassenger() && !jogador.isSleeping() && !jogador.isFallFlying() && !jogador.isSwimming() && (!jogador.isInWater() || !jogador.isSprinting());
        CompoundTag marca = jogador.getPersistentData();
        if (fixar) {
            jogador.setForcedPose(jogador.isShiftKeyDown() ? Pose.CROUCHING : Pose.STANDING);
            marca.putBoolean("desejos_postura", true);
        } else if (marca.getBoolean("desejos_postura")) {
            jogador.setForcedPose(null);
            marca.remove("desejos_postura");
        }
        float altura = jogador.getBbHeight();
        if (encolhido && altura > 1.0f || !encolhido && altura < 1.0f && jogador.getPose() == Pose.STANDING) {
            jogador.refreshDimensions();
        }
    }

    private static boolean encolhido(Player jogador) {
        return jogador.level().isClientSide ? Cliente.encolhido(jogador.getId()) : Desejos.poderes(jogador).getBoolean("encolhido");
    }

    @SubscribeEvent
    public static void aoMedir(EntityEvent.Size event) {
        Player jogador;
        Entity entity = event.getEntity();
        if (!(entity instanceof Player) || !(jogador = (Player)entity).isAddedToWorld()) {
            return;
        }
        if (Eventos.encolhido(jogador)) {
            event.setNewSize(event.getNewSize().scale(0.5f));
            event.setNewEyeHeight(event.getNewEyeHeight() * 0.5f);
        }
    }

    private static /* synthetic */ void lambda$aoRegistrarComandos$3(Player jogador, RegistryObject o) {
        ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)o.get()));
    }
}

