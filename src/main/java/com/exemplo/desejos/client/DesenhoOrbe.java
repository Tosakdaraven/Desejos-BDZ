/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.phys.Vec3
 */
package com.exemplo.desejos.client;

import com.exemplo.desejos.Orbe;
import com.exemplo.desejos.client.Formas;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class DesenhoOrbe
extends EntityRenderer<Orbe> {
    public DesenhoOrbe(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.shadowRadius = 0.25f;
    }

    public void render(Orbe orbe, float giro, float parcial, PoseStack pose, MultiBufferSource buffers, int luz) {
        Vec3 centro = new Vec3(0.0, 0.26, 0.0);
        Formas.bola(pose, buffers.getBuffer(Formas.SOLIDO), centro, 0.26, 1315356, 255, luz);
        Formas.bola(pose, buffers.getBuffer(Formas.SOLIDO), centro.add(0.11, 0.15, 0.15), 0.045, 0xF0F0FF, 255, 0xF000F0);
        Formas.bola(pose, buffers.getBuffer(Formas.VIDRO), centro, 0.3, 8016072, 60, 0xF000F0);
    }

    public ResourceLocation getTextureLocation(Orbe orbe) {
        return Formas.BRANCO;
    }
}

