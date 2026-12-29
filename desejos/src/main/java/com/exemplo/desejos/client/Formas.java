package com.exemplo.desejos.client;

import com.exemplo.desejos.DesejosMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Blocos, bolas e raios desenhados por código. */
final class Formas {
    static final ResourceLocation BRANCO = new ResourceLocation(DesejosMod.MODID, "textures/entity/branco.png");
    static final RenderType SOLIDO = RenderType.entityCutoutNoCull(BRANCO);
    static final RenderType VIDRO = RenderType.entityTranslucentEmissive(BRANCO);
    static final int CLARO = 0xF000F0;

    static void vertice(PoseStack pose, VertexConsumer vc, Vec3 p, int cor, int alfa, int luz) {
        vc.vertex(pose.last().pose(), (float) p.x, (float) p.y, (float) p.z)
                .color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, alfa).uv(0.5F, 0.5F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(luz)
                .normal(pose.last().normal(), 0, 1, 0).endVertex();
    }

    private static int sombrear(int cor, float f) {
        return (int) ((cor >> 16 & 255) * f) << 16 | (int) ((cor >> 8 & 255) * f) << 8 | (int) ((cor & 255) * f);
    }

    /** Paralelepípedo de a até b, com largura e altura; cada face tem um tom para dar volume. */
    static void barra(PoseStack pose, VertexConsumer vc, Vec3 a, Vec3 b, double larguraA, double larguraB,
                      int cor, int alfa, int luz) {
        Vec3 eixo = b.subtract(a).normalize();
        Vec3 lado = eixo.cross(Math.abs(eixo.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 cima = lado.cross(eixo).normalize();
        Vec3[] pa = cantos(a, lado, cima, larguraA / 2), pb = cantos(b, lado, cima, larguraB / 2);
        float[] tons = {1.0F, 0.86F, 0.72F, 0.9F};
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            int c = sombrear(cor, tons[i]);
            vertice(pose, vc, pa[i], c, alfa, luz);
            vertice(pose, vc, pb[i], c, alfa, luz);
            vertice(pose, vc, pb[j], c, alfa, luz);
            vertice(pose, vc, pa[j], c, alfa, luz);
        }
        for (Vec3[] tampa : new Vec3[][]{pa, pb}) {
            for (Vec3 p : tampa) vertice(pose, vc, p, sombrear(cor, 0.8F), alfa, luz);
        }
    }

    private static Vec3[] cantos(Vec3 c, Vec3 lado, Vec3 cima, double m) {
        Vec3 l = lado.scale(m), u = cima.scale(m);
        return new Vec3[]{c.add(u).subtract(l), c.add(u).add(l), c.subtract(u).add(l), c.subtract(u).subtract(l)};
    }

    static void bola(PoseStack pose, VertexConsumer vc, Vec3 centro, double raio, int cor, int alfa, int luz) {
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 14; j++) {
                for (int[] c : new int[][]{{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}}) {
                    float a = Mth.PI * c[0] / 10, o = Mth.TWO_PI * c[1] / 14;
                    Vec3 n = new Vec3(Mth.sin(a) * Mth.cos(o), Mth.cos(a), Mth.sin(a) * Mth.sin(o));
                    float tom = 0.65F + 0.35F * (float) Math.max(0, n.y * 0.7 + n.x * 0.5);
                    vertice(pose, vc, centro.add(n.scale(raio)), sombrear(cor, Math.min(1, tom)), alfa, luz);
                }
            }
        }
    }
}
