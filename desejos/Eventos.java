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
        if (entity instanceof ItemEntity && Eventos.numero((item = (ItemEntity)entity).m_32055_()) >= 0) {
            item.m_149678_();
        }
    }

    private static int numero(ItemStack pilha) {
        for (int i = 0; i < 7; ++i) {
            if (!pilha.m_150930_((Item)DesejosMod.ORBES.get(i).get())) continue;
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
        int tick = servidor.m_129921_();
        for (ServerPlayer jogador : servidor.m_6846_().m_11314_()) {
            Desejos.manter(jogador);
            if (tick % 40 == 0) {
                CompoundTag p = Desejos.poderes((Player)jogador);
                Rede.enviarPoderes(new Rede.Poderes(jogador.m_19879_(), p.m_128471_("encolhido"), p.m_128471_("pulo_duplo")));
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
            if (tick % 10 != 0 || !jogador.m_21205_().m_150930_((Item)DesejosMod.RADAR.get()) && !jogador.m_21206_().m_150930_((Item)DesejosMod.RADAR.get())) continue;
            Dados dados = Dados.obter(servidor);
            Rede.enviarRadar(jogador, dados.x, dados.z);
        }
    }

    private static void colocarOrbes(MinecraftServer servidor, ServerPlayer jogador) {
        ServerLevel mundo = servidor.m_129783_();
        if (jogador.m_9236_() != mundo) {
            return;
        }
        Dados dados = Dados.obter(servidor);
        for (int i = 0; i < 7; ++i) {
            Orbe orbe;
            BlockPos coluna;
            if (dados.colocada[i] || Math.hypot((double)dados.x[i] - jogador.m_20185_(), (double)dados.z[i] - jogador.m_20189_()) > 80.0 || !mundo.m_46805_(coluna = new BlockPos(dados.x[i], 64, dados.z[i])) || (orbe = (Orbe)((EntityType)DesejosMod.ORBE.get()).m_20615_((Level)mundo)) == null) continue;
            BlockPos chao = Chao.procurar(mundo, dados.x[i], dados.z[i], 48);
            if (chao == null) {
                dados.esconder(mundo, i);
                continue;
            }
            orbe.definirNumero(i);
            orbe.m_7678_((double)chao.m_123341_() + 0.5, chao.m_123342_(), (double)chao.m_123343_() + 0.5, 0.0f, 0.0f);
            dados.x[i] = chao.m_123341_();
            dados.z[i] = chao.m_123343_();
            mundo.m_7967_((Entity)orbe);
            dados.colocada[i] = true;
            dados.m_77762_();
        }
    }

    private static void assentarOrbes(ServerPlayer jogador) {
        ServerLevel mundo = jogador.m_284548_();
        for (ItemEntity item : mundo.m_6443_(ItemEntity.class, jogador.m_20191_().m_82400_(32.0), i -> Eventos.numero(i.m_32055_()) >= 0 && (i.m_20096_() || i.f_19797_ > 100 || i.f_19797_ > 20 && i.m_20069_()))) {
            Orbe orbe;
            double x = item.m_20185_();
            double y = item.m_20186_();
            double z = item.m_20189_();
            if (!mundo.m_6425_(item.m_20183_()).m_76178_()) {
                BlockPos seco = Chao.procurar(mundo, item.m_146903_(), item.m_146907_(), 32);
                if (seco == null) {
                    ItemStack pilha = item.m_32055_().m_41777_();
                    item.m_146870_();
                    ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)pilha);
                    continue;
                }
                x = (double)seco.m_123341_() + 0.5;
                y = seco.m_123342_();
                z = (double)seco.m_123343_() + 0.5;
            }
            if ((orbe = (Orbe)((EntityType)DesejosMod.ORBE.get()).m_20615_((Level)mundo)) == null) {
                return;
            }
            orbe.definirNumero(Eventos.numero(item.m_32055_()));
            orbe.definirLargada();
            orbe.m_7678_(x, y, z, 0.0f, 0.0f);
            mundo.m_7967_((Entity)orbe);
            item.m_146870_();
        }
    }

    private static void procurarRitual(ServerPlayer jogador) {
        ServerLevel mundo = jogador.m_284548_();
        List soltas = mundo.m_6443_(Orbe.class, jogador.m_20191_().m_82400_(16.0), orbe -> orbe.f_19797_ > 30);
        for (Orbe centro : soltas) {
            Orbe[] sete = new Orbe[7];
            int achadas = 0;
            for (Orbe orbe2 : soltas) {
                if (sete[orbe2.numero()] != null || !(orbe2.m_20270_(centro) <= 5.0f)) continue;
                sete[orbe2.numero()] = orbe2;
                ++achadas;
            }
            if (achadas < 7) continue;
            Dragao dragao = (Dragao)((EntityType)DesejosMod.DRAGAO.get()).m_20615_((Level)mundo);
            if (dragao == null) {
                return;
            }
            dragao.m_7678_(centro.m_20185_(), centro.m_20186_(), centro.m_20189_(), 0.0f, 0.0f);
            dragao.invocarPor(jogador);
            mundo.m_7967_((Entity)dragao);
            for (Orbe orbe3 : new ArrayList<Orbe>(List.of(sete))) {
                orbe3.m_146870_();
            }
            Dados.obter(jogador.f_8924_).sortear(jogador.f_8924_.m_129783_(), centro.m_20183_());
            return;
        }
    }

    @SubscribeEvent
    public static void aoRegistrarComandos(RegisterCommandsEvent event) {
        event.getDispatcher().register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.m_82127_((String)"desejos").requires(s -> s.m_6761_(2))).then(Commands.m_82127_((String)"dar").executes(ctx -> {
            ServerPlayer jogador = ((CommandSourceStack)ctx.getSource()).m_81375_();
            DesejosMod.ORBES.forEach(arg_0 -> Eventos.lambda$aoRegistrarComandos$3((Player)jogador, arg_0));
            return 1;
        }))).then(Commands.m_82127_((String)"onde").executes(ctx -> {
            Dados d = Dados.obter(((CommandSourceStack)ctx.getSource()).m_81377_());
            for (int i = 0; i < 7; ++i) {
                String linha = "Orbe " + (i + 1) + ": X " + d.x[i] + " Z " + d.z[i];
                ((CommandSourceStack)ctx.getSource()).m_288197_(() -> Component.m_237113_((String)linha), false);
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
        boolean fixar = encolhido && !jogador.m_20159_() && !jogador.m_5803_() && !jogador.m_21255_() && !jogador.m_6069_() && (!jogador.m_20069_() || !jogador.m_20142_());
        CompoundTag marca = jogador.getPersistentData();
        if (fixar) {
            jogador.setForcedPose(jogador.m_6144_() ? Pose.CROUCHING : Pose.STANDING);
            marca.m_128379_("desejos_postura", true);
        } else if (marca.m_128471_("desejos_postura")) {
            jogador.setForcedPose(null);
            marca.m_128473_("desejos_postura");
        }
        float altura = jogador.m_20206_();
        if (encolhido && altura > 1.0f || !encolhido && altura < 1.0f && jogador.m_20089_() == Pose.STANDING) {
            jogador.m_6210_();
        }
    }

    private static boolean encolhido(Player jogador) {
        return jogador.m_9236_().f_46443_ ? Cliente.encolhido(jogador.m_19879_()) : Desejos.poderes(jogador).m_128471_("encolhido");
    }

    @SubscribeEvent
    public static void aoMedir(EntityEvent.Size event) {
        Player jogador;
        Entity entity = event.getEntity();
        if (!(entity instanceof Player) || !(jogador = (Player)entity).isAddedToWorld()) {
            return;
        }
        if (Eventos.encolhido(jogador)) {
            event.setNewSize(event.getNewSize().m_20388_(0.5f));
            event.setNewEyeHeight(event.getNewEyeHeight() * 0.5f);
        }
    }

    private static /* synthetic */ void lambda$aoRegistrarComandos$3(Player jogador, RegistryObject o) {
        ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)o.get()));
    }
}

