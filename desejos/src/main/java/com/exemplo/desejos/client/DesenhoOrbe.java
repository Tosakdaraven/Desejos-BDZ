package com.exemplo.desejos.client;

import com.exemplo.desejos.Orbe;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class DesenhoOrbe extends EntityRenderer<Orbe> {
    public DesenhoOrbe(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(Orbe orbe, float giro, float parcial, PoseStack pose, MultiBufferSource buffers, int luz) {
        float t = orbe.tickCount + parcial;
        Vec3 centro = new Vec3(0, 0.55 + Mth.sin(t * 0.08F) * 0.12, 0);
        Formas.bola(pose, buffers.getBuffer(Formas.SOLIDO), centro, 0.42, 0x14121C, 255, luz);
        // ponto de reflexo e aura
        Formas.bola(pose, buffers.getBuffer(Formas.SOLIDO), centro.add(0.18, 0.24, 0.24), 0.07, 0xF0F0FF, 255,
                Formas.CLARO);
        Formas.bola(pose, buffers.getBuffer(Formas.VIDRO), centro, 0.52 + Mth.sin(t * 0.15F) * 0.04, 0x7A50C8, 60,
                Formas.CLARO);
    }

    @Override
    public ResourceLocation getTextureLocation(Orbe orbe) {
        return Formas.BRANCO;
    }
}
