package com.exemplo.desejos.client;

import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.Rede;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lista rolável de desejos, com voltar e confirmação. */
public class TelaDesejos extends Screen {
    private static final String[] NOMES_LOCAIS = {"Vila", "Fortaleza do End", "Mansão", "Monumento oceânico",
            "Cidade antiga", "Pirâmide", "Fortaleza do Nether", "Cidade do End"};
    private static final int LARGURA = 220, LINHA = 24, TOPO = 52;
    private final int dragao;
    private final boolean colisao, encolhido;
    private boolean locais, arrastando;
    private int desejo = -1, detalhe;
    private double rolagem;

    public TelaDesejos(int dragao, boolean colisao, boolean encolhido) {
        super(Component.literal("Escolha UM desejo"));
        this.dragao = dragao;
        this.colisao = colisao;
        this.encolhido = encolhido;
    }

    private boolean confirmando() {
        return desejo >= 0;
    }

    @Override
    protected void init() {
        if (locais || confirmando()) {
            addRenderableWidget(Button.builder(Component.literal("< Voltar"), b -> voltar())
                    .bounds(width / 2 - LARGURA / 2, 24, 80, 20).build());
        }
        if (confirmando()) {
            addRenderableWidget(Button.builder(Component.literal("Sim, confirmar"), b -> {
                Rede.escolher(dragao, desejo, detalhe);
                onClose();
            }).bounds(width / 2 - 100, height / 2 + 14, 200, 20).build());
        }
    }

    private void voltar() {
        if (confirmando()) desejo = -1;
        else locais = false;
        rolagem = 0;
        rebuildWidgets();
    }

    private String[] itens() {
        if (locais) return NOMES_LOCAIS;
        String[] nomes = Desejos.NOMES.clone();
        if (encolhido) nomes[14] = "Voltar ao tamanho normal";
        return nomes;
    }

    private int alturaLista() {
        return height - TOPO - 16;
    }

    private int rolagemMaxima() {
        return Math.max(0, itens().length * LINHA - alturaLista());
    }

    private boolean bloqueado(int i) {
        return !locais && i == 15 && !colisao;
    }

    private void rolar(double novo) {
        rolagem = Math.max(0, Math.min(rolagemMaxima(), novo));
    }

    @Override
    public boolean mouseScrolled(double x, double y, double giro) {
        if (!confirmando()) rolar(rolagem - giro * LINHA);
        return true;
    }

    @Override
    public boolean mouseClicked(double x, double y, int botao) {
        if (super.mouseClicked(x, y, botao)) return true;
        if (confirmando() || botao != 0 || y < TOPO || y >= TOPO + alturaLista()) return false;
        int esquerda = width / 2 - LARGURA / 2;
        if (x >= esquerda + LARGURA + 2 && x <= esquerda + LARGURA + 12) {
            arrastando = true;
            return true;
        }
        if (x < esquerda || x > esquerda + LARGURA) return false;
        int i = (int) ((y - TOPO + rolagem) / LINHA);
        if (i >= itens().length || bloqueado(i)) return false;
        if (!locais && i == 9) {
            locais = true;
        } else {
            desejo = locais ? 9 : i;
            detalhe = locais ? i : 0;
        }
        rolagem = 0;
        rebuildWidgets();
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int botao, double dx, double dy) {
        if (!arrastando) return super.mouseDragged(x, y, botao, dx, dy);
        rolar(rolagem + dy * itens().length * LINHA / alturaLista());
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int botao) {
        arrastando = false;
        return super.mouseReleased(x, y, botao);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        g.fill(0, 0, width, height, 0xB0000000);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFF);
        if (confirmando()) {
            String nome = desejo == 9 ? "Localizar: " + NOMES_LOCAIS[detalhe] : itens()[desejo];
            g.drawCenteredString(font, "Tem certeza? Você só pode fazer um.", width / 2, height / 2 - 30, 0xFFAAAA);
            g.drawCenteredString(font, nome, width / 2, height / 2 - 10, 0xFFE060);
        } else {
            lista(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, parcial);
    }

    private void lista(GuiGraphics g, int mouseX, int mouseY) {
        int esquerda = width / 2 - LARGURA / 2, fim = TOPO + alturaLista();
        g.enableScissor(esquerda, TOPO, esquerda + LARGURA, fim);
        for (int i = 0; i < itens().length; i++) {
            int y = TOPO + i * LINHA - (int) rolagem;
            boolean sobre = !bloqueado(i) && mouseX >= esquerda && mouseX <= esquerda + LARGURA
                    && mouseY >= Math.max(y, TOPO) && mouseY < Math.min(y + LINHA - 2, fim);
            g.fill(esquerda, y, esquerda + LARGURA, y + LINHA - 2, sobre ? 0xFF5A3C8C : 0xFF1E1830);
            g.drawCenteredString(font, itens()[i], width / 2, y + 7, bloqueado(i) ? 0x666666 : 0xFFFFFF);
        }
        g.disableScissor();
        if (rolagemMaxima() > 0) {
            int tamanho = Math.max(16, alturaLista() * alturaLista() / (itens().length * LINHA));
            int y = TOPO + (int) (rolagem / rolagemMaxima() * (alturaLista() - tamanho));
            g.fill(esquerda + LARGURA + 4, TOPO, esquerda + LARGURA + 10, fim, 0xFF101010);
            g.fill(esquerda + LARGURA + 4, y, esquerda + LARGURA + 10, y + tamanho, 0xFFB0A0D0);
        }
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
