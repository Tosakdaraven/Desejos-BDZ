/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 */
package com.exemplo.desejos.client;

import com.exemplo.desejos.Dragao;
import com.exemplo.desejos.client.Formas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class DesenhoDragao
extends EntityRenderer<Dragao> {
    private static final int BRANCO = 0xF2F2F6;
    private static final int SOMBRA = 13224920;
    private static final int OSSO = 10132654;
    private static final int PRETO = 328970;
    private static final float SUBIDA = 0.09f;

    public DesenhoDragao(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    public void render(Dragao dragao, float giro, float parcial, PoseStack pose, MultiBufferSource buffers, int luz) {
        float t = (float)dragao.f_19797_ + parcial;
        float tempo = (float)dragao.tempo + parcial;
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252977_(-dragao.m_146908_()));
        switch (dragao.fase()) {
            case 0: {
                this.ritual(pose, buffers, t, tempo);
                break;
            }
            case 1: {
                this.circulo(pose, buffers, t, 1.0f);
                float x = Mth.m_14036_((float)(tempo / 220.0f), (float)0.0f, (float)1.0f);
                float avanco = Mth.m_14179_((float)0.5f, (float)x, (float)DesenhoDragao.suave(x));
                this.corpo(pose, buffers, t, avanco, 0.15f, 255);
                break;
            }
            case 2: {
                this.circulo(pose, buffers, t, 1.0f);
                this.corpo(pose, buffers, t, 1.0f, tempo < 130.0f ? Math.abs(Mth.m_14031_((float)(tempo * 0.25f))) : 0.1f, 255);
                break;
            }
            default: {
                float brancura = Mth.m_14036_((float)(tempo / 30.0f), (float)0.0f, (float)1.0f);
                if (tempo < 60.0f) {
                    this.corpo(pose, buffers, t, 1.0f, 0.0f, (int)(255.0f * Mth.m_14036_((float)((60.0f - tempo) / 25.0f), (float)0.0f, (float)1.0f)));
                    Formas.bola(pose, buffers.m_6299_(Formas.VIDRO), new Vec3(0.0, 20.0, 0.0), 6.0f + brancura * 18.0f, 0xFFFFFF, (int)(200.0f * brancura * Mth.m_14036_((float)((60.0f - tempo) / 20.0f), (float)0.0f, (float)1.0f)), 0xF000F0);
                    this.circulo(pose, buffers, t, 1.0f);
                    break;
                }
                this.partida(pose, buffers, tempo - 60.0f);
            }
        }
        pose.m_85849_();
    }

    private static float suave(float x) {
        x = Mth.m_14036_((float)x, (float)0.0f, (float)1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    private void orbe(PoseStack pose, MultiBufferSource buffers, Vec3 p, float brilho) {
        Formas.bola(pose, buffers.m_6299_(Formas.SOLIDO), p, 0.45, 1315356, 255, 0xF000F0);
        Formas.bola(pose, buffers.m_6299_(Formas.VIDRO), p, 0.55 + (double)brilho * 0.45, 14209279, (int)(30.0f + brilho * 170.0f), 0xF000F0);
    }

    private void ritual(PoseStack pose, MultiBufferSource buffers, float t, float tempo) {
        float f = Mth.m_14036_((float)(tempo / 100.0f), (float)0.0f, (float)1.0f);
        float pisca = (0.5f + 0.5f * Mth.m_14031_((float)(tempo * 0.12f + tempo * tempo * 0.004f))) * (0.3f + 0.7f * f);
        for (int i = 0; i < 7; ++i) {
            float a = (float)Math.PI * 2 * (float)i / 7.0f + tempo * 0.02f;
            this.orbe(pose, buffers, new Vec3((double)Mth.m_14089_((float)a) * 2.2, 0.6 + (double)f * 1.2, (double)Mth.m_14031_((float)a) * 2.2), pisca);
        }
    }

    private void circulo(PoseStack pose, MultiBufferSource buffers, float t, float brilho) {
        for (int i = 0; i < 7; ++i) {
            float a = (float)Math.PI * 2 * (float)i / 7.0f + t * 0.02f;
            this.orbe(pose, buffers, new Vec3((double)Mth.m_14089_((float)a) * 2.2, 1.8, (double)Mth.m_14031_((float)a) * 2.2), brilho * (0.6f + 0.4f * Mth.m_14031_((float)(t * 0.3f + (float)i))));
        }
    }

    private void partida(PoseStack pose, MultiBufferSource buffers, float t) {
        float subida = DesenhoDragao.suave(t / 55.0f);
        float d = Math.max(0.0f, t - 65.0f);
        d = d * d * 0.015f;
        for (int i = 0; i < 7; ++i) {
            float a = (float)Math.PI * 2 * (float)i / 7.0f + Math.min(t, 65.0f) * 0.06f;
            Vec3 direcao = new Vec3((double)Mth.m_14089_((float)a), 0.0, (double)Mth.m_14031_((float)a));
            Vec3 p = direcao.m_82490_(2.2 + (double)d).m_82520_(0.0, 1.8 + (double)(subida * 45.0f), 0.0);
            this.orbe(pose, buffers, p, 1.0f);
            Vec3 rastro = d > 0.0f ? p.m_82546_(direcao.m_82490_((double)Math.min(d, 10.0f))) : p.m_82492_(0.0, (double)Math.min(10.0f, subida * (1.0f - subida) * 30.0f), 0.0);
            Formas.barra(pose, buffers.m_6299_(Formas.VIDRO), p, rastro, 0.5, 0.02, 12101887, 150, 0xF000F0);
        }
    }

    private static Vec3 espinha(float s, float t) {
        float a = s * ((float)Math.PI * 2) * 1.6f - 2.042035f;
        float raio = 9.0f * Mth.m_14031_((float)((float)Math.PI * Math.min(1.0f, s * 0.9f + 0.05f))) * (1.0f - DesenhoDragao.suave((s - 0.8f) / 0.2f));
        float onda = Mth.m_14031_((float)(t * 0.05f - s * 9.0f)) * 0.8f;
        return new Vec3((double)(Mth.m_14089_((float)a) * raio + onda * 0.5f), (double)(3.0f + s * 24.0f + onda), (double)(Mth.m_14031_((float)a) * raio * 0.7f - 4.0f * (1.0f - s) + DesenhoDragao.suave((s - 0.8f) / 0.2f) * 3.0f));
    }

    private static Vec3 caminho(float q, float t) {
        if (q >= 0.0f) {
            return DesenhoDragao.espinha(q, t);
        }
        return new Vec3(0.0, 1.0, 0.0).m_165921_(DesenhoDragao.espinha(0.0f, t), (double)Mth.m_14036_((float)(1.0f + q / 0.09f), (float)0.0f, (float)1.0f));
    }

    private void corpo(PoseStack pose, MultiBufferSource buffers, float t, float surgido, float boca, int alfa) {
        if (alfa <= 4 || surgido <= 0.0f) {
            return;
        }
        VertexConsumer vc = buffers.m_6299_(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        int n = 240;
        float frente = Mth.m_14179_((float)surgido, (float)-0.09f, (float)1.0f);
        for (int i = 0; i < n; ++i) {
            Vec3 b;
            Vec3 a;
            float s0 = (float)i / (float)n;
            float s1 = ((float)i + 1.25f) / (float)n;
            float q = frente - (1.0f - s0);
            if (q < -0.09f || (a = DesenhoDragao.caminho(q, t)).m_82557_(b = DesenhoDragao.caminho(frente - (1.0f - s1), t)) < 0.001) continue;
            double g0 = 0.3 + 2.4 * (double)Mth.m_14031_((float)((float)Math.PI * Math.min(0.78f, s0 * 0.75f + 0.03f)));
            Formas.barra(pose, vc, a, b, g0, g0, i % 2 == 0 ? 0xF2F2F6 : 13224920, alfa, 0xF000F0);
            if (i % 6 == 0) {
                // espinho dorsal segmentado + barbatanas laterais
                Vec3 baseEspinho = a.m_82520_(0.0, g0 * 0.38, 0.0);
                Vec3 meioEspinho = a.m_82520_(0.0, g0 * 0.85, -0.25);
                Formas.barra(pose, vc, baseEspinho, meioEspinho, 0.5, 0.3, 10132654, alfa, 0xF000F0);
                Formas.barra(pose, vc, meioEspinho, a.m_82520_(0.0, g0 * 1.25, -0.55), 0.3, 0.02, 0xF2F2F6, alfa, 0xF000F0);
                for (int lado = -1; lado <= 1; lado += 2) {
                    Formas.barra(pose, vc, a.m_82520_((double)lado * g0 * 0.42, g0 * 0.15, 0.0),
                            a.m_82520_((double)lado * g0 * 0.85, g0 * 0.55, -0.35), 0.28, 0.02, 13224920, alfa, 0xF000F0);
                }
            }
            if (i % 8 == 0) {
                // placa da barriga (escama clara segmentada)
                Formas.barra(pose, vc, a.m_82520_(0.0, -g0 * 0.42, 0.15), b.m_82520_(0.0, -g0 * 0.42, 0.15),
                        g0 * 0.62, g0 * 0.62, 0xE8E4D8, alfa, 0xF000F0);
            }
            float aberto = DesenhoDragao.suave((q + 0.09f) / 0.25f);
            if (i == 66 || i == 165) {
                this.garras(pose, vc, a, g0, t, alfa);
            }
            if (i == 186) {
                this.asas(pose, buffers, a, t, 2.0f + 15.0f * aberto, 0.0f, alfa);
            }
            if (i != 150) continue;
            this.asas(pose, buffers, a, t, 1.5f + 9.5f * aberto, 1.2f, alfa);
        }
        Vec3 cabeca = DesenhoDragao.caminho(frente, t);
        pose.m_85836_();
        pose.m_85837_(cabeca.f_82479_, cabeca.f_82480_, cabeca.f_82481_);
        pose.m_252781_(Axis.f_252529_.m_252977_(-70.0f * (1.0f - DesenhoDragao.suave((surgido - 0.65f) / 0.35f))));
        this.cabeca(pose, buffers, Vec3.f_82478_, t, boca, alfa, surgido >= 1.0f);
        pose.m_85849_();
    }

    private void garras(PoseStack pose, VertexConsumer vc, Vec3 base, double grossura, float t, int alfa) {
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 joelho = base.m_82520_((double)lado * (grossura * 0.5 + 1.6), -0.8, 0.5);
            Vec3 pata = joelho.m_82520_((double)lado * 0.3, -1.8 + (double)Mth.m_14031_((float)(t * 0.08f + (float)lado)) * 0.3, 1.3);
            Formas.barra(pose, vc, base, joelho, 1.1, 0.8, 0xF2F2F6, alfa, 0xF000F0);
            Formas.barra(pose, vc, joelho, pata, 0.8, 0.6, 13224920, alfa, 0xF000F0);
            for (int d = -2; d <= 2; ++d) {
                Vec3 dedo = pata.m_82520_((double)d * 0.42, -0.35, 0.75);
                Formas.barra(pose, vc, pata, dedo, 0.34, 0.26, 0xF2F2F6, alfa, 0xF000F0);
                Formas.barra(pose, vc, dedo, dedo.m_82520_((double)d * 0.18, -0.55, 0.85), 0.26, 0.02, 328970, alfa, 0xF000F0);
            }
        }
    }

    private void asas(PoseStack pose, MultiBufferSource buffers, Vec3 base, float t, float tamanho, float atraso, int alfa) {
        float bate = Mth.m_14031_((float)(t * 0.07f - atraso));
        VertexConsumer vc = buffers.m_6299_(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 cotovelo = base.m_82520_((double)((float)lado * tamanho) * 0.45, (double)tamanho * 0.3 + (double)(bate * 2.0f), -1.0);
            Vec3 ponta = base.m_82520_((double)((float)lado * tamanho), (double)tamanho * 0.2 + (double)(bate * 5.0f), -3.0);
            Formas.barra(pose, vc, base, cotovelo, 0.9, 0.6, 10132654, alfa, 0xF000F0);
            Formas.barra(pose, vc, cotovelo, ponta, 0.6, 0.1, 10132654, alfa, 0xF000F0);
            Vec3 anterior = ponta;
            for (int i = 1; i <= 10; ++i) {
                float f = (float)i / 10.0f;
                Vec3 borda = ponta.m_165921_(base, (double)f).m_82520_(0.0, (double)(-tamanho) * 0.45 * (double)Mth.m_14031_((float)((float)Math.PI * f * 0.8f)) + (double)bate, (double)(-2.0f * (1.0f - f)));
                Formas.barra(pose, vc, cotovelo, borda, 0.25, 0.05, 10132654, alfa, 0xF000F0);
                Formas.vertice(pose, vc, cotovelo, 13224920, alfa, 0xF000F0);
                Formas.vertice(pose, vc, anterior, 0xF2F2F6, alfa, 0xF000F0);
                Formas.vertice(pose, vc, borda, 0xF2F2F6, alfa, 0xF000F0);
                Formas.vertice(pose, vc, cotovelo, 13224920, alfa, 0xF000F0);
                anterior = borda;
            }
        }
    }

    private void cabeca(PoseStack pose, MultiBufferSource buffers, Vec3 c, float t, float boca, int alfa, boolean raios) {
        VertexConsumer vc = buffers.m_6299_(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        Formas.barra(pose, vc, c.m_82520_(0.0, 0.3, -1.5), c.m_82520_(0.0, 0.5, 1.8), 3.6, 3.2, 0xF2F2F6, alfa, 0xF000F0);
        Formas.barra(pose, vc, c.m_82520_(0.0, 0.4, 1.8), c.m_82520_(0.0, -0.1, 5.2), 2.4, 1.5, 0xF2F2F6, alfa, 0xF000F0);
        Vec3 queixo = c.m_82520_(0.0, -1.5 - (double)boca * 1.8, 4.6);
        Formas.barra(pose, vc, c.m_82520_(0.0, -1.2, 0.0), queixo, 2.0, 1.0, 13224920, alfa, 0xF000F0);
        // lingua quando abre a boca
        if (boca > 0.05f) {
            Formas.barra(pose, vc, c.m_82520_(0.0, -1.35 - (double)boca * 0.9, 1.2),
                    c.m_82520_(0.0, -1.7 - (double)boca * 1.5, 5.6), 0.85, 0.25, 0x8E2F3C, alfa, 0xF000F0);
        }
        for (int lado = -1; lado <= 1; lado += 2) {
            // presas grandes + fileira de dentes de cima e de baixo
            Formas.barra(pose, vc, c.m_82520_((double)lado * 0.55, -0.5, 4.7), c.m_82520_((double)lado * 0.55, -1.6, 4.9), 0.3, 0.02, 10132654, alfa, 0xF000F0);
            for (int dente = 0; dente < 7; ++dente) {
                double zz = 1.6 + dente * 0.45;
                double xx = (double)lado * (1.05 - dente * 0.07);
                Formas.barra(pose, vc, c.m_82520_(xx, -0.55, zz), c.m_82520_(xx, -1.15, zz + 0.08), 0.2, 0.02, 0xFFFFFF, alfa, 0xF000F0);
                Formas.barra(pose, vc, c.m_82520_(xx * 0.85, -1.45 - (double)boca * 1.1, zz),
                        c.m_82520_(xx * 0.85, -0.95 - (double)boca * 1.1, zz + 0.08), 0.18, 0.02, 0xFFFFFF, alfa, 0xF000F0);
            }
            // narina e sobrancelha ossea sobre o olho
            Formas.bola(pose, vc, c.m_82520_((double)lado * 0.42, 0.28, 5.05), 0.24, 328970, alfa, 0xF000F0);
            Formas.barra(pose, vc, c.m_82520_((double)lado * 1.15, 1.55, 2.9), c.m_82520_((double)lado * 1.75, 1.35, 1.2), 0.42, 0.2, 10132654, alfa, 0xF000F0);
            // juba de espinhos atras da cabeca
            for (int juba = 0; juba < 5; ++juba) {
                Vec3 inicioJuba = c.m_82520_((double)lado * (0.5 + juba * 0.32), 1.5 - juba * 0.42, -1.3);
                Formas.barra(pose, vc, inicioJuba, inicioJuba.m_82520_((double)lado * 0.7, 1.15, -1.5), 0.34, 0.02, 0xF2F2F6, alfa, 0xF000F0);
            }
            for (int k = 0; k < 3; ++k) {
                Vec3 inicio = c.m_82520_((double)lado * (0.7 + (double)k * 0.5), 1.8 - (double)k * 0.6, -0.8);
                Vec3 meio = inicio.m_82520_((double)lado * (0.8 + (double)k), 2.2 - (double)k * 0.5, -2.0);
                Formas.barra(pose, vc, inicio, meio, 0.7, 0.45, 10132654, alfa, 0xF000F0);
                Formas.barra(pose, vc, meio, meio.m_82520_((double)lado * 0.2, 1.8 - (double)k * 0.3, -1.6), 0.45, 0.03, 0xF2F2F6, alfa, 0xF000F0);
            }
            Vec3 p = c.m_82520_((double)lado * 0.9, -0.2, 4.8);
            for (int k = 1; k <= 8; ++k) {
                Vec3 q = c.m_82520_((double)lado * (0.9 + (double)k * 0.7), -0.2 + (double)(Mth.m_14031_((float)(t * 0.1f - (float)k * 0.6f)) * (float)k) * 0.18, 4.8 - (double)k * 0.5);
                Formas.barra(pose, vc, p, q, 0.2, 0.17, 13224920, alfa, 0xF000F0);
                p = q;
            }
            Vec3 olho = c.m_82520_((double)lado * 1.45, 1.0, 2.0);
            Formas.bola(pose, vc, olho, 0.6, 328970, alfa, 0xF000F0);
            if (!raios) continue;
            this.raio(pose, vc, olho, lado, t);
        }
    }

    private void raio(PoseStack pose, VertexConsumer vc, Vec3 olho, int lado, float t) {
        Random sorte = new Random((long)(t / 2.0f) * 31L + (long)lado);
        for (int ramo = 0; ramo < 3; ++ramo) {
            Vec3 p = olho;
            for (int k = 1; k <= 7; ++k) {
                Vec3 q = p.m_82520_((double)lado * (0.5 + sorte.nextDouble()), (sorte.nextDouble() - 0.55) * 1.8, (sorte.nextDouble() - 0.3) * 1.6);
                Formas.barra(pose, vc, p, q, 0.28 - (double)k * 0.03, 0.24 - (double)k * 0.03, 328970, 255, 0);
                p = q;
            }
        }
    }

    public ResourceLocation getTextureLocation(Dragao dragao) {
        return Formas.BRANCO;
    }
}

