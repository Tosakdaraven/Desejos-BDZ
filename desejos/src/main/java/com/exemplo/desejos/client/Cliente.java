package com.exemplo.desejos.client;

import com.exemplo.desejos.DesejosMod;
import com.exemplo.desejos.Rede;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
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

import java.util.HashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = DesejosMod.MODID, value = Dist.CLIENT)
public final class Cliente {
    private static final Set<Integer> ENCOLHIDOS = new HashSet<>();
    private static boolean puloDuplo, usado;

    public static boolean encolhido(int id) {
        return ENCOLHIDOS.contains(id);
    }

    public static void abrirTela(int dragao, boolean colisao, boolean pequeno) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) mc.setScreen(new TelaDesejos(dragao, colisao, pequeno));
    }

    public static void receberPoderes(int id, boolean encolhido, boolean duplo) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (mc.player != null && mc.player.getId() == id) puloDuplo = duplo;
        boolean mudou = encolhido ? ENCOLHIDOS.add(id) : ENCOLHIDOS.remove(id);
        if (mudou && mc.level.getEntity(id) instanceof Player jogador) jogador.refreshDimensions();
    }

    @SubscribeEvent
    public static void aoApertar(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer jogador = mc.player;
        if (!puloDuplo || usado || jogador == null || mc.screen != null || event.getAction() != 1) return;
        if (!mc.options.keyJump.matches(event.getKey(), event.getScanCode())) return;
        if (jogador.onGround() || jogador.isInWater() || jogador.getAbilities().flying || jogador.isPassenger()) return;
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
        if (encolhido(event.getEntity().getId())) {
            event.getPoseStack().pushPose();
            event.getPoseStack().scale(0.5F, 0.5F, 0.5F);
        }
    }

    @SubscribeEvent
    public static void depois(RenderPlayerEvent.Post event) {
        if (encolhido(event.getEntity().getId())) event.getPoseStack().popPose();
    }

    /** Em primeira pessoa, a mão e o item também diminuem. */
    @SubscribeEvent
    public static void mao(RenderHandEvent event) {
        LocalPlayer jogador = Minecraft.getInstance().player;
        if (jogador == null || !encolhido(jogador.getId())) return;
        float lado = event.getHand() == InteractionHand.MAIN_HAND ? 1 : -1;
        if (jogador.getMainArm() == HumanoidArm.LEFT) lado = -lado;
        // encolhe em torno do ponto onde a mão fica na tela
        var pose = event.getPoseStack();
        pose.translate(lado * 0.56F, -0.52F, -0.72F);
        pose.scale(0.55F, 0.55F, 0.55F);
        pose.translate(-lado * 0.56F, 0.52F, 0.72F);
    }

    @Mod.EventBusSubscriber(modid = DesejosMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registro {
        @SubscribeEvent
        public static void desenhos(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(DesejosMod.ORBE.get(), DesenhoOrbe::new);
            event.registerEntityRenderer(DesejosMod.DRAGAO.get(), DesenhoDragao::new);
        }
    }
}
