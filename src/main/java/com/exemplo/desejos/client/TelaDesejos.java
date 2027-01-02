/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.gui.components.Button
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.exemplo.desejos.client;

import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.Rede;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TelaDesejos
extends Screen {
    private static final String[] NOMES_LOCAIS = new String[]{"Vila", "Fortaleza do End", "Mans\u00e3o", "Monumento oce\u00e2nico", "Cidade antiga", "Pir\u00e2mide", "Fortaleza do Nether", "Cidade do End"};
    private static final int LARGURA = 220;
    private static final int LINHA = 24;
    private static final int TOPO = 52;
    private final int dragao;
    private final boolean colisao;
    private final boolean encolhido;
    private boolean locais;
    private boolean arrastando;
    private int desejo = -1;
    private int detalhe;
    private double rolagem;

    public TelaDesejos(int dragao, boolean colisao, boolean encolhido) {
        super((Component)Component.m_237113_((String)"Escolha UM desejo"));
        this.dragao = dragao;
        this.colisao = colisao;
        this.encolhido = encolhido;
    }

    private boolean confirmando() {
        return this.desejo >= 0;
    }

    protected void m_7856_() {
        if (this.locais || this.confirmando()) {
            this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"< Voltar"), b -> this.voltar()).m_252987_(this.f_96543_ / 2 - 110, 24, 80, 20).m_253136_());
        }
        if (this.confirmando()) {
            this.m_142416_((GuiEventListener)Button.m_253074_((Component)Component.m_237113_((String)"Sim, confirmar"), b -> {
                Rede.escolher(this.dragao, this.desejo, this.detalhe);
                this.m_7379_();
            }).m_252987_(this.f_96543_ / 2 - 100, this.f_96544_ / 2 + 14, 200, 20).m_253136_());
        }
    }

    private void voltar() {
        if (this.confirmando()) {
            this.desejo = -1;
        } else {
            this.locais = false;
        }
        this.rolagem = 0.0;
        this.m_232761_();
    }

    private String[] itens() {
        if (this.locais) {
            return NOMES_LOCAIS;
        }
        String[] nomes = (String[])Desejos.NOMES.clone();
        if (this.encolhido) {
            nomes[14] = "Voltar ao tamanho normal";
        }
        return nomes;
    }

    private int alturaLista() {
        return this.f_96544_ - 52 - 16;
    }

    private int rolagemMaxima() {
        return Math.max(0, this.itens().length * 24 - this.alturaLista());
    }

    private boolean bloqueado(int i) {
        return !this.locais && i == 15 && !this.colisao;
    }

    private void rolar(double novo) {
        this.rolagem = Math.max(0.0, Math.min((double)this.rolagemMaxima(), novo));
    }

    public boolean m_6050_(double x, double y, double giro) {
        if (!this.confirmando()) {
            this.rolar(this.rolagem - giro * 24.0);
        }
        return true;
    }

    public boolean m_6375_(double x, double y, int botao) {
        if (super.m_6375_(x, y, botao)) {
            return true;
        }
        if (this.confirmando() || botao != 0 || y < 52.0 || y >= (double)(52 + this.alturaLista())) {
            return false;
        }
        int esquerda = this.f_96543_ / 2 - 110;
        if (x >= (double)(esquerda + 220 + 2) && x <= (double)(esquerda + 220 + 12)) {
            this.arrastando = true;
            return true;
        }
        if (x < (double)esquerda || x > (double)(esquerda + 220)) {
            return false;
        }
        int i = (int)((y - 52.0 + this.rolagem) / 24.0);
        if (i >= this.itens().length || this.bloqueado(i)) {
            return false;
        }
        if (!this.locais && i == 9) {
            this.locais = true;
        } else {
            this.desejo = this.locais ? 9 : i;
            this.detalhe = this.locais ? i : 0;
        }
        this.rolagem = 0.0;
        this.m_232761_();
        return true;
    }

    public boolean m_7979_(double x, double y, int botao, double dx, double dy) {
        if (!this.arrastando) {
            return super.m_7979_(x, y, botao, dx, dy);
        }
        this.rolar(this.rolagem + dy * (double)this.itens().length * 24.0 / (double)this.alturaLista());
        return true;
    }

    public boolean m_6348_(double x, double y, int botao) {
        this.arrastando = false;
        return super.m_6348_(x, y, botao);
    }

    public void m_88315_(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        g.m_280509_(0, 0, this.f_96543_, this.f_96544_, -1342177280);
        g.m_280653_(this.f_96547_, this.f_96539_, this.f_96543_ / 2, 10, 0xFFFFFF);
        if (this.confirmando()) {
            Object nome = this.desejo == 9 ? "Localizar: " + NOMES_LOCAIS[this.detalhe] : this.itens()[this.desejo];
            g.m_280137_(this.f_96547_, "Tem certeza? Voc\u00ea s\u00f3 pode fazer um.", this.f_96543_ / 2, this.f_96544_ / 2 - 30, 0xFFAAAA);
            g.m_280137_(this.f_96547_, (String)nome, this.f_96543_ / 2, this.f_96544_ / 2 - 10, 16769120);
        } else {
            this.lista(g, mouseX, mouseY);
        }
        super.m_88315_(g, mouseX, mouseY, parcial);
    }

    private void lista(GuiGraphics g, int mouseX, int mouseY) {
        int y;
        int esquerda = this.f_96543_ / 2 - 110;
        int fim = 52 + this.alturaLista();
        g.m_280588_(esquerda, 52, esquerda + 220, fim);
        for (int i = 0; i < this.itens().length; ++i) {
            y = 52 + i * 24 - (int)this.rolagem;
            boolean sobre = !this.bloqueado(i) && mouseX >= esquerda && mouseX <= esquerda + 220 && mouseY >= Math.max(y, 52) && mouseY < Math.min(y + 24 - 2, fim);
            g.m_280509_(esquerda, y, esquerda + 220, y + 24 - 2, sobre ? -10863476 : -14804944);
            g.m_280137_(this.f_96547_, this.itens()[i], this.f_96543_ / 2, y + 7, this.bloqueado(i) ? 0x666666 : 0xFFFFFF);
        }
        g.m_280618_();
        if (this.rolagemMaxima() > 0) {
            int tamanho = Math.max(16, this.alturaLista() * this.alturaLista() / (this.itens().length * 24));
            y = 52 + (int)(this.rolagem / (double)this.rolagemMaxima() * (double)(this.alturaLista() - tamanho));
            g.m_280509_(esquerda + 220 + 4, 52, esquerda + 220 + 10, fim, -15724528);
            g.m_280509_(esquerda + 220 + 4, y, esquerda + 220 + 10, y + tamanho, -5201712);
        }
    }

    public boolean m_6913_() {
        return false;
    }

    public boolean m_7043_() {
        return false;
    }
}

