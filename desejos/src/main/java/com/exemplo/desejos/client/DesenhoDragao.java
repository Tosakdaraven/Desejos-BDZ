package com.exemplo.desejos.client;

import com.exemplo.desejos.Dragao;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Random;

/** Dragão branco colossal: corpo serpenteante, quatro asas, coroa de chifres e raios negros nos olhos. */
public class DesenhoDragao extends EntityRenderer<Dragao> {
    private static final int BRANCO = 0xF2F2F6, SOMBRA = 0xC9CBD8, OSSO = 0x9A9CAE, PRETO = 0x05050A;

    public DesenhoDragao(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(Dragao dragao, float giro, float parcial, PoseStack pose, MultiBufferSource buffers, int luz) {
        float t = dragao.tickCount + parcial;
        float tempo = dragao.tempo + parcial;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-dragao.getYRot()));
        switch (dragao.fase()) {
            case Dragao.RITUAL -> ritual(pose, buffers, t, tempo);
            case Dragao.SURGINDO -> {
                circulo(pose, buffers, t, 1);
                // quase constante: a cabeça sobe e o corpo vem atrás, devagar
                float x = Mth.clamp(tempo / Dragao.T_SURGIR, 0, 1);
                float avanco = Mth.lerp(0.5F, x, suave(x));
                corpo(pose, buffers, t, avanco, 0.15F, 255);
            }
            case Dragao.ESPERANDO -> {
                circulo(pose, buffers, t, 1);
                corpo(pose, buffers, t, 1, tempo < 130 ? Math.abs(Mth.sin(tempo * 0.25F)) : 0.1F, 255);
            }
            default -> {
                float brancura = Mth.clamp(tempo / 30, 0, 1);
                if (tempo < 60) {
                    corpo(pose, buffers, t, 1, 0, (int) (255 * Mth.clamp((60 - tempo) / 25, 0, 1)));
                    // clarão branco que engole o dragão
                    Formas.bola(pose, buffers.getBuffer(Formas.VIDRO), new Vec3(0, 20, 0), 6 + brancura * 18,
                            0xFFFFFF, (int) (200 * brancura * Mth.clamp((60 - tempo) / 20, 0, 1)), Formas.CLARO);
                    circulo(pose, buffers, t, 1);
                } else {
                    partida(pose, buffers, tempo - 60);
                }
            }
        }
        pose.popPose();
    }

    private static float suave(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private void orbe(PoseStack pose, MultiBufferSource buffers, Vec3 p, float brilho) {
        Formas.bola(pose, buffers.getBuffer(Formas.SOLIDO), p, 0.45, 0x14121C, 255, Formas.CLARO);
        Formas.bola(pose, buffers.getBuffer(Formas.VIDRO), p, 0.55 + brilho * 0.45, 0xD8D0FF,
                (int) (30 + brilho * 170), Formas.CLARO);
    }

    private void ritual(PoseStack pose, MultiBufferSource buffers, float t, float tempo) {
        float f = Mth.clamp(tempo / Dragao.T_RITUAL, 0, 1);
        // a fase da onda acelera, então o piscar fica cada vez mais rápido
        float pisca = (0.5F + 0.5F * Mth.sin(tempo * 0.12F + tempo * tempo * 0.004F)) * (0.3F + 0.7F * f);
        for (int i = 0; i < 7; i++) {
            float a = Mth.TWO_PI * i / 7 + tempo * 0.02F;
            orbe(pose, buffers, new Vec3(Mth.cos(a) * 2.2, 0.6 + f * 1.2, Mth.sin(a) * 2.2), pisca);
        }
    }

    private void circulo(PoseStack pose, MultiBufferSource buffers, float t, float brilho) {
        for (int i = 0; i < 7; i++) {
            float a = Mth.TWO_PI * i / 7 + t * 0.02F;
            orbe(pose, buffers, new Vec3(Mth.cos(a) * 2.2, 1.8, Mth.sin(a) * 2.2),
                    brilho * (0.6F + 0.4F * Mth.sin(t * 0.3F + i)));
        }
    }

    /** Primeiro todas sobem juntas ao céu; depois cada uma segue para um lado. */
    private void partida(PoseStack pose, MultiBufferSource buffers, float t) {
        float subida = suave(t / 55);
        float d = Math.max(0, t - 65);
        d = d * d * 0.015F;
        for (int i = 0; i < 7; i++) {
            float a = Mth.TWO_PI * i / 7 + Math.min(t, 65) * 0.06F;
            Vec3 direcao = new Vec3(Mth.cos(a), 0, Mth.sin(a));
            Vec3 p = direcao.scale(2.2 + d).add(0, 1.8 + subida * 45, 0);
            orbe(pose, buffers, p, 1);
            Vec3 rastro = d > 0 ? p.subtract(direcao.scale(Math.min(d, 10)))
                    : p.subtract(0, Math.min(10, subida * (1 - subida) * 30), 0);
            Formas.barra(pose, buffers.getBuffer(Formas.VIDRO), p, rastro, 0.5, 0.02, 0xB8A8FF, 150, Formas.CLARO);
        }
    }

    /** Posição ao longo da espinha: s = 0 é a cauda, s = 1 é o pescoço. */
    private static Vec3 espinha(float s, float t) {
        float a = s * Mth.TWO_PI * 1.6F - Mth.HALF_PI * 1.3F;
        float raio = 9 * Mth.sin(Mth.PI * Math.min(1, s * 0.9F + 0.05F)) * (1 - suave((s - 0.8F) / 0.2F));
        float onda = Mth.sin(t * 0.05F - s * 9) * 0.8F;
        return new Vec3(Mth.cos(a) * raio + onda * 0.5F, 3 + s * 24 + onda,
                Mth.sin(a) * raio * 0.7F - 4 * (1 - s) + suave((s - 0.8F) / 0.2F) * 3);
    }

    private static final float SUBIDA = 0.09F;

    private static Vec3 caminho(float q, float t) {
        if (q >= 0) return espinha(q, t);
        return new Vec3(0, 1, 0).lerp(espinha(0, t), Mth.clamp(1 + q / SUBIDA, 0, 1));
    }

    private void corpo(PoseStack pose, MultiBufferSource buffers, float t, float surgido, float boca, int alfa) {
        if (alfa <= 4 || surgido <= 0) return;
        VertexConsumer vc = buffers.getBuffer(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        int n = 80;
        // onde a cabeça está no caminho; no fim vale 1 e o corpo fica na pose final
        float frente = Mth.lerp(surgido, -SUBIDA, 1);
        for (int i = 0; i < n; i++) {
            float s0 = (float) i / n, s1 = (i + 1.25F) / n;
            float q = frente - (1 - s0);
            if (q < -SUBIDA) continue; // este pedaço ainda está dentro das orbes
            Vec3 a = caminho(q, t), b = caminho(frente - (1 - s1), t);
            if (a.distanceToSqr(b) < 0.001) continue;
            double g0 = 0.3 + 2.4 * Mth.sin(Mth.PI * Math.min(0.78F, s0 * 0.75F + 0.03F));
            Formas.barra(pose, vc, a, b, g0, g0, i % 2 == 0 ? BRANCO : SOMBRA, alfa, Formas.CLARO);
            if (i % 3 == 0) {
                Formas.barra(pose, vc, a.add(0, g0 * 0.4, 0), a.add(0, g0 * 1.15, -0.4), 0.45, 0.02, OSSO, alfa,
                        Formas.CLARO);
            }
            // pernas e asas abrem aos poucos depois que o trecho sai
            float aberto = suave((q + SUBIDA) / 0.25F);
            if (i == 22 || i == 55) garras(pose, vc, a, g0, t, alfa);
            if (i == 62) asas(pose, buffers, a, t, 2 + 15 * aberto, 0, alfa);
            if (i == 50) asas(pose, buffers, a, t, 1.5F + 9.5F * aberto, 1.2F, alfa);
        }
        Vec3 cabeca = caminho(frente, t);
        // o focinho aponta para cima enquanto sobe e depois se volta para o jogador
        pose.pushPose();
        pose.translate(cabeca.x, cabeca.y, cabeca.z);
        pose.mulPose(Axis.XP.rotationDegrees(-70 * (1 - suave((surgido - 0.65F) / 0.35F))));
        cabeca(pose, buffers, Vec3.ZERO, t, boca, alfa, surgido >= 1);
        pose.popPose();
    }

    private void garras(PoseStack pose, VertexConsumer vc, Vec3 base, double grossura, float t, int alfa) {
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 joelho = base.add(lado * (grossura * 0.5 + 1.6), -0.8, 0.5);
            Vec3 pata = joelho.add(lado * 0.3, -1.8 + Mth.sin(t * 0.08F + lado) * 0.3, 1.3);
            Formas.barra(pose, vc, base, joelho, 1.1, 0.8, BRANCO, alfa, Formas.CLARO);
            Formas.barra(pose, vc, joelho, pata, 0.8, 0.6, SOMBRA, alfa, Formas.CLARO);
            for (int d = -1; d <= 1; d++) {
                Formas.barra(pose, vc, pata, pata.add(d * 0.5, -0.7, 1.0), 0.35, 0.03, PRETO, alfa, Formas.CLARO);
            }
        }
    }

    private void asas(PoseStack pose, MultiBufferSource buffers, Vec3 base, float t, float tamanho, float atraso,
                      int alfa) {
        float bate = Mth.sin(t * 0.07F - atraso);
        VertexConsumer vc = buffers.getBuffer(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 cotovelo = base.add(lado * tamanho * 0.45, tamanho * 0.3 + bate * 2, -1);
            Vec3 ponta = base.add(lado * tamanho, tamanho * 0.2 + bate * 5, -3);
            Formas.barra(pose, vc, base, cotovelo, 0.9, 0.6, OSSO, alfa, Formas.CLARO);
            Formas.barra(pose, vc, cotovelo, ponta, 0.6, 0.1, OSSO, alfa, Formas.CLARO);
            Vec3 anterior = ponta;
            for (int i = 1; i <= 4; i++) {
                float f = i / 4.0F;
                Vec3 borda = ponta.lerp(base, f).add(0, -tamanho * 0.45 * Mth.sin(Mth.PI * f * 0.8F) + bate, -2 * (1 - f));
                Formas.barra(pose, vc, cotovelo, borda, 0.25, 0.05, OSSO, alfa, Formas.CLARO);
                Formas.vertice(pose, vc, cotovelo, SOMBRA, alfa, Formas.CLARO);
                Formas.vertice(pose, vc, anterior, BRANCO, alfa, Formas.CLARO);
                Formas.vertice(pose, vc, borda, BRANCO, alfa, Formas.CLARO);
                Formas.vertice(pose, vc, cotovelo, SOMBRA, alfa, Formas.CLARO);
                anterior = borda;
            }
        }
    }

    private void cabeca(PoseStack pose, MultiBufferSource buffers, Vec3 c, float t, float boca, int alfa,
                        boolean raios) {
        VertexConsumer vc = buffers.getBuffer(alfa >= 255 ? Formas.SOLIDO : Formas.VIDRO);
        Formas.barra(pose, vc, c.add(0, 0.3, -1.5), c.add(0, 0.5, 1.8), 3.6, 3.2, BRANCO, alfa, Formas.CLARO);
        Formas.barra(pose, vc, c.add(0, 0.4, 1.8), c.add(0, -0.1, 5.2), 2.4, 1.5, BRANCO, alfa, Formas.CLARO);
        Vec3 queixo = c.add(0, -1.5 - boca * 1.8, 4.6);
        Formas.barra(pose, vc, c.add(0, -1.2, 0), queixo, 2.0, 1.0, SOMBRA, alfa, Formas.CLARO);
        for (int lado = -1; lado <= 1; lado += 2) {
            // presas
            Formas.barra(pose, vc, c.add(lado * 0.55, -0.5, 4.7), c.add(lado * 0.55, -1.6, 4.9), 0.3, 0.02,
                    OSSO, alfa, Formas.CLARO);
            // coroa de chifres
            for (int k = 0; k < 3; k++) {
                Vec3 inicio = c.add(lado * (0.7 + k * 0.5), 1.8 - k * 0.6, -0.8);
                Vec3 meio = inicio.add(lado * (0.8 + k), 2.2 - k * 0.5, -2);
                Formas.barra(pose, vc, inicio, meio, 0.7, 0.45, OSSO, alfa, Formas.CLARO);
                Formas.barra(pose, vc, meio, meio.add(lado * 0.2, 1.8 - k * 0.3, -1.6), 0.45, 0.03, BRANCO, alfa,
                        Formas.CLARO);
            }
            // bigodes ondulando
            Vec3 p = c.add(lado * 0.9, -0.2, 4.8);
            for (int k = 1; k <= 8; k++) {
                Vec3 q = c.add(lado * (0.9 + k * 0.7), -0.2 + Mth.sin(t * 0.1F - k * 0.6F) * k * 0.18, 4.8 - k * 0.5);
                Formas.barra(pose, vc, p, q, 0.2, 0.17, SOMBRA, alfa, Formas.CLARO);
                p = q;
            }
            Vec3 olho = c.add(lado * 1.45, 1.0, 2.0);
            Formas.bola(pose, vc, olho, 0.6, PRETO, alfa, Formas.CLARO);
            if (raios) raio(pose, vc, olho, lado, t);
        }
    }

    /** Relâmpagos negros saindo dos olhos; o desenho muda várias vezes por segundo. */
    private void raio(PoseStack pose, VertexConsumer vc, Vec3 olho, int lado, float t) {
        Random sorte = new Random((long) (t / 2) * 31 + lado);
        for (int ramo = 0; ramo < 3; ramo++) {
            Vec3 p = olho;
            for (int k = 1; k <= 7; k++) {
                Vec3 q = p.add(lado * (0.5 + sorte.nextDouble()), (sorte.nextDouble() - 0.55) * 1.8,
                        (sorte.nextDouble() - 0.3) * 1.6);
                Formas.barra(pose, vc, p, q, 0.28 - k * 0.03, 0.24 - k * 0.03, PRETO, 255, 0);
                p = q;
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Dragao dragao) {
        return Formas.BRANCO;
    }
}
