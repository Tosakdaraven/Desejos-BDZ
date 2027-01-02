/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.saveddata.SavedData
 *  net.minecraftforge.items.ItemHandlerHelper
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Rede;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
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
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.items.ItemHandlerHelper;

public final class Desejos {
    public static final String[] NOMES = new String[]{"500 Diamantes", "Poder voar", "25 Ma\u00e7\u00e3s encantadas", "32 Ma\u00e7\u00e3s douradas", "15 Lingotes de netherita", "900 Ferros", "500 Couros", "Nunca sentir fome", "+30 cora\u00e7\u00f5es de vida", "Localizar algo", "+10 de for\u00e7a", "+3 de velocidade", "+2 de pulo", "Pulo duplo", "Encolher", "Parar uma colis\u00e3o"};
    public static final String[] LOCAIS = new String[]{"#minecraft:village", "minecraft:stronghold", "minecraft:mansion", "minecraft:monument", "minecraft:ancient_city", "minecraft:desert_pyramid", "minecraft:fortress", "minecraft:end_city"};
    private static final UUID VIDA = UUID.fromString("6b0d8c1e-5a2f-4f55-9c38-0d7b3a1f2e90");

    public static CompoundTag poderes(Player jogador) {
        CompoundTag base = jogador.getPersistentData();
        CompoundTag persistente = base.getCompound("PlayerPersisted");
        base.put("PlayerPersisted", (Tag)persistente);
        CompoundTag nosso = persistente.getCompound("desejos");
        persistente.put("desejos", (Tag)nosso);
        return nosso;
    }

    static void realizar(ServerPlayer jogador, int desejo, int detalhe) {
        if (desejo < 0 || desejo >= NOMES.length) {
            return;
        }
        switch (desejo) {
            case 0: {
                Desejos.dar(jogador, Items.DIAMOND, 500);
                break;
            }
            case 1: {
                Desejos.poderes((Player)jogador).putBoolean("voar", true);
                break;
            }
            case 2: {
                Desejos.dar(jogador, Items.ENCHANTED_GOLDEN_APPLE, 25);
                break;
            }
            case 3: {
                Desejos.dar(jogador, Items.GOLDEN_APPLE, 32);
                break;
            }
            case 4: {
                Desejos.dar(jogador, Items.NETHERITE_INGOT, 15);
                break;
            }
            case 5: {
                Desejos.dar(jogador, Items.IRON_INGOT, 900);
                break;
            }
            case 6: {
                Desejos.dar(jogador, Items.LEATHER, 500);
                break;
            }
            case 7: {
                Desejos.poderes((Player)jogador).putBoolean("sem_fome", true);
                break;
            }
            case 8: {
                Desejos.poderes((Player)jogador).putBoolean("vida", true);
                Desejos.manter(jogador);
                jogador.setHealth(jogador.getMaxHealth());
                break;
            }
            case 9: {
                String local = LOCAIS[Math.floorMod(detalhe, LOCAIS.length)];
                jogador.server.getCommands().performPrefixedCommand(jogador.createCommandSourceStack().withPermission(2), "locate structure " + local);
                break;
            }
            case 10: {
                Desejos.poderes((Player)jogador).putBoolean("forca", true);
                break;
            }
            case 11: {
                Desejos.poderes((Player)jogador).putBoolean("velocidade", true);
                break;
            }
            case 12: {
                Desejos.poderes((Player)jogador).putBoolean("pulo", true);
                break;
            }
            case 13: {
                Desejos.poderes((Player)jogador).putBoolean("pulo_duplo", true);
                break;
            }
            case 14: {
                boolean encolher = !Desejos.poderes((Player)jogador).getBoolean("encolhido");
                Desejos.poderes((Player)jogador).putBoolean("encolhido", encolher);
                jogador.refreshDimensions();
                Rede.enviarPoderes(new Rede.Poderes(jogador.getId(), encolher, Desejos.poderes((Player)jogador).getBoolean("pulo_duplo")));
                if (encolher) break;
                jogador.lambda$performCommand$0((Component)Component.literal((String)"Desejo concedido: Voltar ao tamanho normal"));
                return;
            }
            default: {
                Desejos.pararColisao(jogador.server);
            }
        }
        jogador.lambda$performCommand$0((Component)Component.literal((String)("Desejo concedido: " + NOMES[desejo])));
    }

    private static void dar(ServerPlayer jogador, Item item, int quantidade) {
        while (quantidade > 0) {
            int parte = Math.min(quantidade, new ItemStack((ItemLike)item).getMaxStackSize());
            ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)item, parte));
            quantidade -= parte;
        }
    }

    private static void pararColisao(MinecraftServer servidor) {
        try {
            Class<?> classe = Class.forName("com.exemplo.colisao.DadosColisao");
            Object dados = classe.getMethod("obter", MinecraftServer.class).invoke(null, servidor);
            classe.getField("concluido").setBoolean(dados, true);
            ((SavedData)dados).setDirty();
        }
        catch (ReflectiveOperationException erro) {
            servidor.lambda$performCommand$0((Component)Component.literal((String)("N\u00e3o consegui falar com o mod Colisao: " + String.valueOf(erro))));
        }
    }

    static void manter(ServerPlayer jogador) {
        CompoundTag p = Desejos.poderes((Player)jogador);
        if (p.getBoolean("voar") && !jogador.getAbilities().mayfly) {
            jogador.getAbilities().mayfly = true;
            jogador.onUpdateAbilities();
        }
        if (p.getBoolean("sem_fome")) {
            jogador.getFoodData().setFoodLevel(20);
        }
        if (p.getBoolean("forca")) {
            Desejos.efeito(jogador, MobEffects.DAMAGE_BOOST, 9);
        }
        if (p.getBoolean("velocidade")) {
            Desejos.efeito(jogador, MobEffects.MOVEMENT_SPEED, 2);
        }
        if (p.getBoolean("pulo")) {
            Desejos.efeito(jogador, MobEffects.JUMP, 1);
        }
        AttributeInstance vida = jogador.getAttribute(Attributes.MAX_HEALTH);
        if (p.getBoolean("vida") && vida != null && vida.getModifier(VIDA) == null) {
            vida.getModifiersOrEmpty(new AttributeModifier(VIDA, "desejo", 60.0, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void efeito(ServerPlayer jogador, MobEffect efeito, int nivel) {
        MobEffectInstance atual = jogador.getEffect(efeito);
        if (atual == null || atual.getDuration() < 220) {
            jogador.addEffect(new MobEffectInstance(efeito, 600, nivel, false, false));
        }
    }
}

