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
        CompoundTag persistente = base.m_128469_("PlayerPersisted");
        base.m_128365_("PlayerPersisted", (Tag)persistente);
        CompoundTag nosso = persistente.m_128469_("desejos");
        persistente.m_128365_("desejos", (Tag)nosso);
        return nosso;
    }

    static void realizar(ServerPlayer jogador, int desejo, int detalhe) {
        if (desejo < 0 || desejo >= NOMES.length) {
            return;
        }
        switch (desejo) {
            case 0: {
                Desejos.dar(jogador, Items.f_42415_, 500);
                break;
            }
            case 1: {
                Desejos.poderes((Player)jogador).m_128379_("voar", true);
                break;
            }
            case 2: {
                Desejos.dar(jogador, Items.f_42437_, 25);
                break;
            }
            case 3: {
                Desejos.dar(jogador, Items.f_42436_, 32);
                break;
            }
            case 4: {
                Desejos.dar(jogador, Items.f_42418_, 15);
                break;
            }
            case 5: {
                Desejos.dar(jogador, Items.f_42416_, 900);
                break;
            }
            case 6: {
                Desejos.dar(jogador, Items.f_42454_, 500);
                break;
            }
            case 7: {
                Desejos.poderes((Player)jogador).m_128379_("sem_fome", true);
                break;
            }
            case 8: {
                Desejos.poderes((Player)jogador).m_128379_("vida", true);
                Desejos.manter(jogador);
                jogador.m_21153_(jogador.m_21233_());
                break;
            }
            case 9: {
                String local = LOCAIS[Math.floorMod(detalhe, LOCAIS.length)];
                jogador.f_8924_.m_129892_().m_230957_(jogador.m_20203_().m_81325_(2), "locate structure " + local);
                break;
            }
            case 10: {
                Desejos.poderes((Player)jogador).m_128379_("forca", true);
                break;
            }
            case 11: {
                Desejos.poderes((Player)jogador).m_128379_("velocidade", true);
                break;
            }
            case 12: {
                Desejos.poderes((Player)jogador).m_128379_("pulo", true);
                break;
            }
            case 13: {
                Desejos.poderes((Player)jogador).m_128379_("pulo_duplo", true);
                break;
            }
            case 14: {
                boolean encolher = !Desejos.poderes((Player)jogador).m_128471_("encolhido");
                Desejos.poderes((Player)jogador).m_128379_("encolhido", encolher);
                jogador.m_6210_();
                Rede.enviarPoderes(new Rede.Poderes(jogador.m_19879_(), encolher, Desejos.poderes((Player)jogador).m_128471_("pulo_duplo")));
                if (encolher) break;
                jogador.m_213846_((Component)Component.m_237113_((String)"Desejo concedido: Voltar ao tamanho normal"));
                return;
            }
            default: {
                Desejos.pararColisao(jogador.f_8924_);
            }
        }
        jogador.m_213846_((Component)Component.m_237113_((String)("Desejo concedido: " + NOMES[desejo])));
    }

    private static void dar(ServerPlayer jogador, Item item, int quantidade) {
        while (quantidade > 0) {
            int parte = Math.min(quantidade, new ItemStack((ItemLike)item).m_41741_());
            ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)item, parte));
            quantidade -= parte;
        }
    }

    private static void pararColisao(MinecraftServer servidor) {
        try {
            Class<?> classe = Class.forName("com.exemplo.colisao.DadosColisao");
            Object dados = classe.getMethod("obter", MinecraftServer.class).invoke(null, servidor);
            classe.getField("concluido").setBoolean(dados, true);
            ((SavedData)dados).m_77762_();
        }
        catch (ReflectiveOperationException erro) {
            servidor.m_213846_((Component)Component.m_237113_((String)("N\u00e3o consegui falar com o mod Colisao: " + String.valueOf(erro))));
        }
    }

    static void manter(ServerPlayer jogador) {
        CompoundTag p = Desejos.poderes((Player)jogador);
        if (p.m_128471_("voar") && !jogador.m_150110_().f_35936_) {
            jogador.m_150110_().f_35936_ = true;
            jogador.m_6885_();
        }
        if (p.m_128471_("sem_fome")) {
            jogador.m_36324_().m_38705_(20);
        }
        if (p.m_128471_("forca")) {
            Desejos.efeito(jogador, MobEffects.f_19600_, 9);
        }
        if (p.m_128471_("velocidade")) {
            Desejos.efeito(jogador, MobEffects.f_19596_, 2);
        }
        if (p.m_128471_("pulo")) {
            Desejos.efeito(jogador, MobEffects.f_19603_, 1);
        }
        AttributeInstance vida = jogador.m_21051_(Attributes.f_22276_);
        if (p.m_128471_("vida") && vida != null && vida.m_22111_(VIDA) == null) {
            vida.m_22118_(new AttributeModifier(VIDA, "desejo", 60.0, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void efeito(ServerPlayer jogador, MobEffect efeito, int nivel) {
        MobEffectInstance atual = jogador.m_21124_(efeito);
        if (atual == null || atual.m_19557_() < 220) {
            jogador.m_7292_(new MobEffectInstance(efeito, 600, nivel, false, false));
        }
    }
}

