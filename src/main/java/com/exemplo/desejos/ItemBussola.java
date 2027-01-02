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

    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        if (jogador instanceof ServerPlayer) {
            ServerPlayer servidorJogador = (ServerPlayer)jogador;
            jogador.displayClientMessage((Component)Component.literal((String)ItemBussola.apontar(servidorJogador)), true);
        }
        return InteractionResultHolder.sidedSuccess((Object)jogador.getItemInHand(mao), (boolean)mundo.isClientSide);
    }

    private static String apontar(ServerPlayer jogador) {
        if (jogador.level().dimension() != Level.OVERWORLD) {
            return "As orbes est\u00e3o no mundo normal.";
        }
        Dados dados = Dados.obter(jogador.server);
        int melhor = -1;
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 7; ++i) {
            double d;
            if (jogador.getInventory().countItem((Item)DesejosMod.ORBES.get(i).get()) > 0 || !((d = Math.hypot((double)dados.x[i] - jogador.getX(), (double)dados.z[i] - jogador.getZ())) < menor)) continue;
            menor = d;
            melhor = i;
        }
        if (melhor < 0) {
            return "Voc\u00ea tem as sete. Largue-as juntas no ch\u00e3o.";
        }
        String[] rumos = new String[]{"sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste", "leste", "sudeste"};
        double graus = Math.toDegrees(Math.atan2(-((double)dados.x[melhor] - jogador.getX()), (double)dados.z[melhor] - jogador.getZ()));
        int rumo = Math.floorMod((int)Math.round(graus / 45.0), 8);
        return "Orbe " + (melhor + 1) + ": " + (int)menor + " blocos para " + rumos[rumo] + " (X " + dados.x[melhor] + ", Z " + dados.z[melhor] + ")";
    }
}

