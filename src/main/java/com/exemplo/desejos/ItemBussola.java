/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Dados;
import com.exemplo.desejos.DesejosMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemBussola
extends Item {
    public ItemBussola(Item.Properties propriedades) {
        super(propriedades);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level mundo, Player jogador, InteractionHand mao) {
        if (jogador instanceof ServerPlayer) {
            ServerPlayer servidorJogador = (ServerPlayer)jogador;
            jogador.m_5661_((Component)Component.m_237113_((String)ItemBussola.apontar(servidorJogador)), true);
        }
        return InteractionResultHolder.m_19092_((Object)jogador.m_21120_(mao), (boolean)mundo.f_46443_);
    }

    private static String apontar(ServerPlayer jogador) {
        if (jogador.m_9236_().m_46472_() != Level.f_46428_) {
            return "As orbes est\u00e3o no mundo normal.";
        }
        Dados dados = Dados.obter(jogador.f_8924_);
        int melhor = -1;
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 7; ++i) {
            double d;
            if (jogador.m_150109_().m_18947_((Item)DesejosMod.ORBES.get(i).get()) > 0 || !((d = Math.hypot((double)dados.x[i] - jogador.m_20185_(), (double)dados.z[i] - jogador.m_20189_())) < menor)) continue;
            menor = d;
            melhor = i;
        }
        if (melhor < 0) {
            return "Voc\u00ea tem as sete. Largue-as juntas no ch\u00e3o.";
        }
        String[] rumos = new String[]{"sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste", "leste", "sudeste"};
        double graus = Math.toDegrees(Math.atan2(-((double)dados.x[melhor] - jogador.m_20185_()), (double)dados.z[melhor] - jogador.m_20189_()));
        int rumo = Math.floorMod((int)Math.round(graus / 45.0), 8);
        return "Orbe " + (melhor + 1) + ": " + (int)menor + " blocos para " + rumos[rumo] + " (X " + dados.x[melhor] + ", Z " + dados.z[melhor] + ")";
    }
}

