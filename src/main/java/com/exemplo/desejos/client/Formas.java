/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package com.exemplo.desejos.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

final class Formas {
    static final ResourceLocation BRANCO = new ResourceLocation("desejos", "textures/entity/branco.png");
    static final RenderType SOLIDO = RenderType.m_110458_((ResourceLocation)BRANCO);
    static final RenderType VIDRO = RenderType.m_234338_((ResourceLocation)BRANCO);
    static final int CLARO = 0xF000F0;

    Formas() {
    }

    static void vertice(PoseStack pose, VertexConsumer vc, Vec3 p, int cor, int alfa, int luz) {
        vc.m_252986_(pose.m_85850_().m_252922_(), (float)p.f_82479_, (float)p.f_82480_, (float)p.f_82481_).m_6122_(cor >> 16 & 0xFF, cor >> 8 & 0xFF, cor & 0xFF, alfa).m_7421_(0.5f, 0.5f).m_86008_(OverlayTexture.f_118083_).m_85969_(luz).m_252939_(pose.m_85850_().m_252943_(), 0.0f, 1.0f, 0.0f).m_5752_();
    }

    private static int sombrear(int cor, float f) {
        return (int)((float)(cor >> 16 & 0xFF) * f) << 16 | (int)((float)(cor >> 8 & 0xFF) * f) << 8 | (int)((float)(cor & 0xFF) * f);
    }

    static void barra(PoseStack pose, VertexConsumer vc, Vec3 a, Vec3 b, double larguraA, double larguraB, int cor, int alfa, int luz) {
        int lados = 14;
        Vec3 eixo = b.m_82546_(a).m_82541_();
        Vec3 lado = eixo.m_82537_(Math.abs(eixo.f_82480_) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).m_82541_();
        Vec3 cima = lado.m_82537_(eixo).m_82541_();
        Vec3[] pa = new Vec3[lados];
        Vec3[] pb = new Vec3[lados];
        for (int i = 0; i < lados; ++i) {
            double ang = Math.PI * 2 * i / lados;
            Vec3 dir = lado.m_82490_(Math.cos(ang)).m_82549_(cima.m_82490_(Math.sin(ang)));
            pa[i] = a.m_82549_(dir.m_82490_(larguraA / 2.0));
            pb[i] = b.m_82549_(dir.m_82490_(larguraB / 2.0));
        }
        for (int i = 0; i < lados; ++i) {
            int j = (i + 1) % lados;
            double ang = Math.PI * 2 * (i + 0.5) / lados;
            Vec3 normal = lado.m_82490_(Math.cos(ang)).m_82549_(cima.m_82490_(Math.sin(ang)));
            float tom = 0.62f + 0.38f * (float)Math.max(0.0, normal.f_82480_ * 0.75 + normal.f_82479_ * 0.35 + 0.25);
            int c = Formas.sombrear(cor, Math.min(1.0f, tom));
            Formas.vertice(pose, vc, pa[i], c, alfa, luz);
            Formas.vertice(pose, vc, pb[i], c, alfa, luz);
            Formas.vertice(pose, vc, pb[j], c, alfa, luz);
            Formas.vertice(pose, vc, pa[j], c, alfa, luz);
        }
        for (int i = 0; i < lados; ++i) {
            int j = (i + 1) % lados;
            int c = Formas.sombrear(cor, 0.82f);
            Formas.vertice(pose, vc, a, c, alfa, luz);
            Formas.vertice(pose, vc, pa[j], c, alfa, luz);
            Formas.vertice(pose, vc, pa[i], c, alfa, luz);
            Formas.vertice(pose, vc, a, c, alfa, luz);
            Formas.vertice(pose, vc, b, c, alfa, luz);
            Formas.vertice(pose, vc, pb[i], c, alfa, luz);
            Formas.vertice(pose, vc, pb[j], c, alfa, luz);
            Formas.vertice(pose, vc, b, c, alfa, luz);
        }
    }

    private static Vec3[] cantos(Vec3 c, Vec3 lado, Vec3 cima, double m) {
        Vec3 l = lado.m_82490_(m);
        Vec3 u = cima.m_82490_(m);
        return new Vec3[]{c.m_82549_(u).m_82546_(l), c.m_82549_(u).m_82549_(l), c.m_82546_(u).m_82549_(l), c.m_82546_(u).m_82546_(l)};
    }

    static void bola(PoseStack pose, VertexConsumer vc, Vec3 centro, double raio, int cor, int alfa, int luz) {
        for (int i = 0; i < 26; ++i) {
            for (int j = 0; j < 38; ++j) {
                for (int[] c : new int[][]{{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}}) {
                    float a = (float)Math.PI * (float)c[0] / 26.0f;
                    float o = (float)Math.PI * 2 * (float)c[1] / 38.0f;
                    Vec3 n = new Vec3((double)(Mth.m_14031_((float)a) * Mth.m_14089_((float)o)), (double)Mth.m_14089_((float)a), (double)(Mth.m_14031_((float)a) * Mth.m_14031_((float)o)));
                    float tom = 0.65f + 0.35f * (float)Math.max(0.0, n.f_82480_ * 0.7 + n.f_82479_ * 0.5);
                    Formas.vertice(pose, vc, centro.m_82549_(n.m_82490_(raio)), Formas.sombrear(cor, Math.min(1.0f, tom)), alfa, luz);
                }
            }
        }
    }
}

