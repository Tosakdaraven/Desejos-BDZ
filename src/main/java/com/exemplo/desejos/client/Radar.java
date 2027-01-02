/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.item.Item
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package com.exemplo.desejos.client;

import com.exemplo.desejos.DesejosMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="desejos", value={Dist.CLIENT})
public final class Radar {
    private static final int RAIO = 52;
    private static final float ALCANCE = 4500.0f;
    private static int[] xs;
    private static int[] zs;

    public static void receber(int[] x, int[] z) {
        xs = x;
        zs = z;
    }

    @SubscribeEvent
    public static void desenhar(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer jogador = mc.player;
        if (jogador == null || xs == null || mc.options.renderDebug) {
            return;
        }
        if (!jogador.getMainHandItem().is((Item)DesejosMod.RADAR.get()) && !jogador.getOffhandItem().is((Item)DesejosMod.RADAR.get())) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int cx = event.getWindow().getGuiScaledWidth() - 52 - 10;
        int cy = 66;
        Radar.disco(g, cx, cy, 54, -7315232);
        Radar.disco(g, cx, cy, 52, -536082408);
        Radar.disco(g, cx, cy, 27, -14016952);
        Radar.disco(g, cx, cy, 26, -267646952);
        double giro = Math.toRadians(jogador.getViewYRot(event.getPartialTick()));
        Radar.ponto(g, mc, cx, cy, 0.0, -1.0, 46.0, giro, "N", -40864);
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 7; ++i) {
            if (jogador.getInventory().countItem((Item)DesejosMod.ORBES.get(i).get()) > 0) continue;
            double dx = (double)xs[i] + 0.5 - jogador.getX();
            double dz = (double)zs[i] + 0.5 - jogador.getZ();
            double d = Math.hypot(dx, dz);
            menor = Math.min(menor, d);
            double r = Math.min(1.0, Math.sqrt(d / 4500.0)) * 44.0;
            if (d < 1.0) {
                d = 1.0;
            }
            Radar.ponto(g, mc, cx, cy, dx / d, dz / d, r, giro, String.valueOf(i + 1), -2045697);
        }
        for (int linha = 0; linha < 9; ++linha) {
            int meia = linha / 2;
            g.fill(cx - meia, cy - 4 + linha, cx + meia + 1, cy - 3 + linha, -10420336);
        }
        String texto = menor == Double.MAX_VALUE ? "Todas com voc\u00ea" : "Mais pr\u00f3xima: " + (int)menor + " m";
        g.drawCenteredString(mc.font, texto, cx, cy + 52 + 5, 0xFFFFFF);
    }

    private static void ponto(GuiGraphics g, Minecraft mc, int cx, int cy, double dx, double dz, double r, double giro, String texto, int cor) {
        double frente = -dx * Math.sin(giro) + dz * Math.cos(giro);
        double direita = -dx * Math.cos(giro) - dz * Math.sin(giro);
        int x = cx + Mth.floor((double)(direita * r));
        int y = cy - Mth.floor((double)(frente * r));
        if (!texto.equals("N")) {
            Radar.disco(g, x, y, 5, -10867552);
        }
        g.drawCenteredString(mc.font, texto, x, y - 3, cor);
    }

    private static void disco(GuiGraphics g, int cx, int cy, int raio, int cor) {
        for (int y = -raio; y <= raio; ++y) {
            int meia = (int)Math.sqrt(raio * raio - y * y);
            g.fill(cx - meia, cy + y, cx + meia + 1, cy + y + 1, cor);
        }
    }
}

