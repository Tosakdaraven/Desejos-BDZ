package com.exemplo.desejos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.UUID;

public final class Desejos {
    /** A ordem é a mesma dos botões da tela. */
    public static final String[] NOMES = {"500 Diamantes", "Poder voar", "25 Maçãs encantadas",
            "32 Maçãs douradas", "15 Lingotes de netherita", "900 Ferros", "500 Couros", "Nunca sentir fome",
            "+30 corações de vida", "Localizar algo", "+10 de força", "+3 de velocidade", "+2 de pulo",
            "Pulo duplo", "Encolher", "Parar uma colisão"};
    public static final String[] LOCAIS = {"#minecraft:village", "minecraft:stronghold", "minecraft:mansion",
            "minecraft:monument", "minecraft:ancient_city", "minecraft:desert_pyramid",
            "minecraft:fortress", "minecraft:end_city"};
    private static final UUID VIDA = UUID.fromString("6b0d8c1e-5a2f-4f55-9c38-0d7b3a1f2e90");

    /** Poderes permanentes, guardados no trecho que sobrevive à morte. */
    public static CompoundTag poderes(Player jogador) {
        CompoundTag base = jogador.getPersistentData();
        CompoundTag persistente = base.getCompound(Player.PERSISTED_NBT_TAG);
        base.put(Player.PERSISTED_NBT_TAG, persistente);
        CompoundTag nosso = persistente.getCompound(DesejosMod.MODID);
        persistente.put(DesejosMod.MODID, nosso);
        return nosso;
    }

    static void realizar(ServerPlayer jogador, int desejo, int detalhe) {
        if (desejo < 0 || desejo >= NOMES.length) return;
        switch (desejo) {
            case 0 -> dar(jogador, Items.DIAMOND, 500);
            case 1 -> poderes(jogador).putBoolean("voar", true);
            case 2 -> dar(jogador, Items.ENCHANTED_GOLDEN_APPLE, 25);
            case 3 -> dar(jogador, Items.GOLDEN_APPLE, 32);
            case 4 -> dar(jogador, Items.NETHERITE_INGOT, 15);
            case 5 -> dar(jogador, Items.IRON_INGOT, 900);
            case 6 -> dar(jogador, Items.LEATHER, 500);
            case 7 -> poderes(jogador).putBoolean("sem_fome", true);
            case 8 -> {
                poderes(jogador).putBoolean("vida", true);
                manter(jogador);
                jogador.setHealth(jogador.getMaxHealth());
            }
            case 9 -> {
                String local = LOCAIS[Math.floorMod(detalhe, LOCAIS.length)];
                jogador.server.getCommands().performPrefixedCommand(
                        jogador.createCommandSourceStack().withPermission(2), "locate structure " + local);
            }
            case 10 -> poderes(jogador).putBoolean("forca", true);
            case 11 -> poderes(jogador).putBoolean("velocidade", true);
            case 12 -> poderes(jogador).putBoolean("pulo", true);
            case 13 -> poderes(jogador).putBoolean("pulo_duplo", true);
            case 14 -> {
                boolean encolher = !poderes(jogador).getBoolean("encolhido");
                poderes(jogador).putBoolean("encolhido", encolher);
                jogador.refreshDimensions();
                Rede.enviarPoderes(new Rede.Poderes(jogador.getId(), encolher,
                        poderes(jogador).getBoolean("pulo_duplo")));
                if (!encolher) {
                    jogador.sendSystemMessage(Component.literal("Desejo concedido: Voltar ao tamanho normal"));
                    return;
                }
            }
            default -> pararColisao(jogador.server);
        }
        jogador.sendSystemMessage(Component.literal("Desejo concedido: " + NOMES[desejo]));
    }

    private static void dar(ServerPlayer jogador, Item item, int quantidade) {
        while (quantidade > 0) {
            int parte = Math.min(quantidade, new ItemStack(item).getMaxStackSize());
            ItemHandlerHelper.giveItemToPlayer(jogador, new ItemStack(item, parte));
            quantidade -= parte;
        }
    }

    /** Conversa com o mod "Colisao" sem depender dele para compilar. */
    private static void pararColisao(MinecraftServer servidor) {
        try {
            Class<?> classe = Class.forName("com.exemplo.colisao.DadosColisao");
            Object dados = classe.getMethod("obter", MinecraftServer.class).invoke(null, servidor);
            classe.getField("concluido").setBoolean(dados, true);
            ((SavedData) dados).setDirty();
        } catch (ReflectiveOperationException erro) {
            servidor.sendSystemMessage(Component.literal("Não consegui falar com o mod Colisao: " + erro));
        }
    }

    /** Chamado a cada tick para os poderes continuarem valendo. */
    static void manter(ServerPlayer jogador) {
        CompoundTag p = poderes(jogador);
        if (p.getBoolean("voar") && !jogador.getAbilities().mayfly) {
            jogador.getAbilities().mayfly = true;
            jogador.onUpdateAbilities();
        }
        if (p.getBoolean("sem_fome")) jogador.getFoodData().setFoodLevel(20);
        if (p.getBoolean("forca")) efeito(jogador, MobEffects.DAMAGE_BOOST, 9);
        if (p.getBoolean("velocidade")) efeito(jogador, MobEffects.MOVEMENT_SPEED, 2);
        if (p.getBoolean("pulo")) efeito(jogador, MobEffects.JUMP, 1);
        AttributeInstance vida = jogador.getAttribute(Attributes.MAX_HEALTH);
        if (p.getBoolean("vida") && vida != null && vida.getModifier(VIDA) == null) {
            // 1 coração = 2 pontos
            vida.addTransientModifier(new AttributeModifier(VIDA, "desejo", 60, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void efeito(ServerPlayer jogador, MobEffect efeito, int nivel) {
        MobEffectInstance atual = jogador.getEffect(efeito);
        if (atual == null || atual.getDuration() < 220) {
            jogador.addEffect(new MobEffectInstance(efeito, 600, nivel, false, false));
        }
    }
}
