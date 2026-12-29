package com.exemplo.desejos.client;

import com.exemplo.desejos.DesejosMod;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mapa redondo no canto da tela: o jogador é a seta do centro, sempre apontando para a frente. */
@Mod.EventBusSubscriber(modid = DesejosMod.MODID, value = Dist.CLIENT)
public final class Radar {
    private static final int RAIO = 52;
    private static final float ALCANCE = 4500;
    private static int[] xs, zs;

    public static void receber(int[] x, int[] z) {
        xs = x;
        zs = z;
    }

    @SubscribeEvent
    public static void desenhar(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer jogador = mc.player;
        if (jogador == null || xs == null || mc.options.renderDebug) return;
        if (!jogador.getMainHandItem().is(DesejosMod.RADAR.get())
                && !jogador.getOffhandItem().is(DesejosMod.RADAR.get())) return;

        GuiGraphics g = event.getGuiGraphics();
        int cx = event.getWindow().getGuiScaledWidth() - RAIO - 10, cy = RAIO + 14;
        disco(g, cx, cy, RAIO + 2, 0xFF9060E0);
        disco(g, cx, cy, RAIO, 0xE00C0818);
        disco(g, cx, cy, RAIO / 2 + 1, 0xFF2A1E48);
        disco(g, cx, cy, RAIO / 2, 0xF00C0818);

        double giro = Math.toRadians(jogador.getViewYRot(event.getPartialTick()));
        ponto(g, mc, cx, cy, 0, -1, RAIO - 6, giro, "N", 0xFFFF6060);

        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 7; i++) {
            if (jogador.getInventory().countItem(DesejosMod.ORBES.get(i).get()) > 0) continue;
            double dx = xs[i] + 0.5 - jogador.getX(), dz = zs[i] + 0.5 - jogador.getZ();
            double d = Math.hypot(dx, dz);
            menor = Math.min(menor, d);
            // raiz quadrada: dá mais detalhe para o que está perto
            double r = Math.min(1, Math.sqrt(d / ALCANCE)) * (RAIO - 8);
            if (d < 1) d = 1;
            ponto(g, mc, cx, cy, dx / d, dz / d, r, giro, String.valueOf(i + 1), 0xFFE0C8FF);
        }

        // seta do jogador
        for (int linha = 0; linha < 9; linha++) {
            int meia = linha / 2;
            g.fill(cx - meia, cy - 4 + linha, cx + meia + 1, cy - 3 + linha, 0xFF60FF90);
        }
        String texto = menor == Double.MAX_VALUE ? "Todas com você" : "Mais próxima: " + (int) menor + " m";
        g.drawCenteredString(mc.font, texto, cx, cy + RAIO + 5, 0xFFFFFF);
    }

    /** (dx, dz) é a direção no mundo; o mapa gira junto com o olhar. */
    private static void ponto(GuiGraphics g, Minecraft mc, int cx, int cy, double dx, double dz, double r,
                              double giro, String texto, int cor) {
        double frente = -dx * Math.sin(giro) + dz * Math.cos(giro);
        double direita = -dx * Math.cos(giro) - dz * Math.sin(giro);
        int x = cx + Mth.floor(direita * r), y = cy - Mth.floor(frente * r);
        if (!texto.equals("N")) disco(g, x, y, 5, 0xFF5A2CA0);
        g.drawCenteredString(mc.font, texto, x, y - 3, cor);
    }

    private static void disco(GuiGraphics g, int cx, int cy, int raio, int cor) {
        for (int y = -raio; y <= raio; y++) {
            int meia = (int) Math.sqrt(raio * raio - y * y);
            g.fill(cx - meia, cy + y, cx + meia + 1, cy + y + 1, cor);
        }
    }
}
