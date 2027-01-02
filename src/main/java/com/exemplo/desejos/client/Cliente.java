/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.HumanoidArm
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.event.RenderPlayerEvent$Post
 *  net.minecraftforge.client.event.RenderPlayerEvent$Pre
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.exemplo.desejos.client;

import com.exemplo.desejos.DesejosMod;
import com.exemplo.desejos.Rede;
import com.exemplo.desejos.client.DesenhoDragao;
import com.exemplo.desejos.client.DesenhoOrbe;
import com.exemplo.desejos.client.TelaDesejos;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="desejos", value={Dist.CLIENT})
public final class Cliente {
    private static final Set<Integer> ENCOLHIDOS = new HashSet<Integer>();
    private static boolean puloDuplo;
    private static boolean usado;

    public static boolean encolhido(int id) {
        return ENCOLHIDOS.contains(id);
    }

    public static void abrirTela(int dragao, boolean colisao, boolean pequeno) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ == null) {
            mc.m_91152_((Screen)new TelaDesejos(dragao, colisao, pequeno));
        }
    }

    public static void receberPoderes(int id, boolean encolhido, boolean duplo) {
        Entity entity;
        boolean mudou;
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        if (mc.f_91074_ != null && mc.f_91074_.m_19879_() == id) {
            puloDuplo = duplo;
        }
        boolean bl = mudou = encolhido ? ENCOLHIDOS.add(id) : ENCOLHIDOS.remove(id);
        if (mudou && (entity = mc.f_91073_.m_6815_(id)) instanceof Player) {
            Player jogador = (Player)entity;
            jogador.m_6210_();
        }
    }

    @SubscribeEvent
    public static void aoApertar(InputEvent.Key event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer jogador = mc.f_91074_;
        if (!puloDuplo || usado || jogador == null || mc.f_91080_ != null || event.getAction() != 1) {
            return;
        }
        if (!mc.f_91066_.f_92089_.m_90832_(event.getKey(), event.getScanCode())) {
            return;
        }
        if (jogador.m_20096_() || jogador.m_20069_() || jogador.m_150110_().f_35935_ || jogador.m_20159_()) {
            return;
        }
        Vec3 v = jogador.m_20184_();
        jogador.m_20334_(v.f_82479_, 0.62, v.f_82481_);
        usado = true;
        Rede.pulei();
    }

    @SubscribeEvent
    public static void aoPassarTick(TickEvent.ClientTickEvent event) {
        LocalPlayer jogador = Minecraft.m_91087_().f_91074_;
        if (jogador == null) {
            ENCOLHIDOS.clear();
            puloDuplo = false;
        } else if (jogador.m_20096_()) {
            usado = false;
        }
    }

    @SubscribeEvent
    public static void antes(RenderPlayerEvent.Pre event) {
        if (Cliente.encolhido(event.getEntity().m_19879_())) {
            event.getPoseStack().m_85836_();
            event.getPoseStack().m_85841_(0.5f, 0.5f, 0.5f);
        }
    }

    @SubscribeEvent
    public static void depois(RenderPlayerEvent.Post event) {
        if (Cliente.encolhido(event.getEntity().m_19879_())) {
            event.getPoseStack().m_85849_();
        }
    }

    @SubscribeEvent
    public static void mao(RenderHandEvent event) {
        float lado;
        LocalPlayer jogador = Minecraft.m_91087_().f_91074_;
        if (jogador == null || !Cliente.encolhido(jogador.m_19879_())) {
            return;
        }
        float f = lado = event.getHand() == InteractionHand.MAIN_HAND ? 1.0f : -1.0f;
        if (jogador.m_5737_() == HumanoidArm.LEFT) {
            lado = -lado;
        }
        PoseStack pose = event.getPoseStack();
        pose.m_252880_(lado * 0.56f, -0.52f, -0.72f);
        pose.m_85841_(0.55f, 0.55f, 0.55f);
        pose.m_252880_(-lado * 0.56f, 0.52f, 0.72f);
    }

    @Mod.EventBusSubscriber(modid="desejos", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registro {
        @SubscribeEvent
        public static void desenhos(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer((EntityType)DesejosMod.ORBE.get(), DesenhoOrbe::new);
            event.registerEntityRenderer((EntityType)DesejosMod.DRAGAO.get(), DesenhoDragao::new);
        }
    }
}

