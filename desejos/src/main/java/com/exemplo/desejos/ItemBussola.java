package com.exemplo.desejos;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Botão direito: diz a direção e a distância da orbe mais próxima que você não tem. */
public class ItemBussola extends Item {
    public ItemBussola(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        if (jogador instanceof ServerPlayer servidorJogador) {
            jogador.displayClientMessage(Component.literal(apontar(servidorJogador)), true);
        }
        return InteractionResultHolder.sidedSuccess(jogador.getItemInHand(mao), mundo.isClientSide);
    }

    private static String apontar(ServerPlayer jogador) {
        if (jogador.level().dimension() != Level.OVERWORLD) return "As orbes estão no mundo normal.";
        Dados dados = Dados.obter(jogador.server);
        int melhor = -1;
        double menor = Double.MAX_VALUE;
        for (int i = 0; i < 7; i++) {
            if (jogador.getInventory().countItem(DesejosMod.ORBES.get(i).get()) > 0) continue;
            double d = Math.hypot(dados.x[i] - jogador.getX(), dados.z[i] - jogador.getZ());
            if (d < menor) {
                menor = d;
                melhor = i;
            }
        }
        if (melhor < 0) return "Você tem as sete. Largue-as juntas no chão.";
        String[] rumos = {"sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste", "leste", "sudeste"};
        double graus = Math.toDegrees(Math.atan2(-(dados.x[melhor] - jogador.getX()), dados.z[melhor] - jogador.getZ()));
        int rumo = Math.floorMod((int) Math.round(graus / 45), 8);
        return "Orbe " + (melhor + 1) + ": " + (int) menor + " blocos para " + rumos[rumo]
                + " (X " + dados.x[melhor] + ", Z " + dados.z[melhor] + ")";
    }
}
