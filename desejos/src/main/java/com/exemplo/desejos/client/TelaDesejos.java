package com.exemplo.desejos.client;

import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.Rede;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TelaDesejos extends Screen {
    private static final String[] NOMES_LOCAIS = {"Vila", "Fortaleza do End", "Mansão", "Monumento oceânico",
            "Cidade antiga", "Pirâmide", "Fortaleza do Nether", "Cidade do End"};
    private final int dragao;
    private final boolean colisao;
    private boolean locais;

    public TelaDesejos(int dragao, boolean colisao) {
        super(Component.literal("Escolha UM desejo"));
        this.dragao = dragao;
        this.colisao = colisao;
    }

    @Override
    protected void init() {
        String[] nomes = locais ? NOMES_LOCAIS : Desejos.NOMES;
        for (int i = 0; i < nomes.length; i++) {
            int indice = i;
            Button botao = Button.builder(Component.literal(nomes[i]), b -> clicar(indice))
                    .bounds(width / 2 - 155 + (i % 2) * 160, 32 + (i / 2) * 22, 150, 20).build();
            // parar a colisão só com o outro mod instalado
            if (!locais && i == 15) botao.active = colisao;
            addRenderableWidget(botao);
        }
    }

    private void clicar(int indice) {
        if (!locais && indice == 9) {
            locais = true;
            rebuildWidgets();
            return;
        }
        Rede.escolher(dragao, locais ? 9 : indice, locais ? indice : 0);
        onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        g.fill(0, 0, width, height, 0x90000000);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
        super.render(g, mouseX, mouseY, parcial);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
