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
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) {
            mc.setScreen((Screen)new TelaDesejos(dragao, colisao, pequeno));
        }
    }

    public static void receberPoderes(int id, boolean encolhido, boolean duplo) {
        Entity entity;
        boolean mudou;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        if (mc.player != null && mc.player.getId() == id) {
            puloDuplo = duplo;
        }
        boolean bl = mudou = encolhido ? ENCOLHIDOS.add(id) : ENCOLHIDOS.remove(id);
        if (mudou && (entity = mc.level.getEntity(id)) instanceof Player) {
            Player jogador = (Player)entity;
            jogador.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void aoApertar(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer jogador = mc.player;
        if (!puloDuplo || usado || jogador == null || mc.screen != null || event.getAction() != 1) {
            return;
        }
        if (!mc.options.keyJump.matches(event.getKey(), event.getScanCode())) {
            return;
        }
        if (jogador.onGround() || jogador.isInWater() || jogador.getAbilities().flying || jogador.isPassenger()) {
            return;
        }
        Vec3 v = jogador.getDeltaMovement();
        jogador.setDeltaMovement(v.x, 0.62, v.z);
        usado = true;
        Rede.pulei();
    }

    @SubscribeEvent
    public static void aoPassarTick(TickEvent.ClientTickEvent event) {
        LocalPlayer jogador = Minecraft.getInstance().player;
        if (jogador == null) {
            ENCOLHIDOS.clear();
            puloDuplo = false;
        } else if (jogador.onGround()) {
            usado = false;
        }
    }

    @SubscribeEvent
    public static void antes(RenderPlayerEvent.Pre event) {
        if (Cliente.encolhido(event.getEntity().getId())) {
            event.getPoseStack().pushPose();
            event.getPoseStack().scale(0.5f, 0.5f, 0.5f);
        }
    }

    @SubscribeEvent
    public static void depois(RenderPlayerEvent.Post event) {
        if (Cliente.encolhido(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
    }

    @SubscribeEvent
    public static void mao(RenderHandEvent event) {
        float lado;
        LocalPlayer jogador = Minecraft.getInstance().player;
        if (jogador == null || !Cliente.encolhido(jogador.getId())) {
            return;
        }
        float f = lado = event.getHand() == InteractionHand.MAIN_HAND ? 1.0f : -1.0f;
        if (jogador.getMainArm() == HumanoidArm.LEFT) {
            lado = -lado;
        }
        PoseStack pose = event.getPoseStack();
        pose.translate(lado * 0.56f, -0.52f, -0.72f);
        pose.scale(0.55f, 0.55f, 0.55f);
        pose.translate(-lado * 0.56f, 0.52f, 0.72f);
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

