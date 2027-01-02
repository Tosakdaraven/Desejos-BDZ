/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.items.ItemHandlerHelper
 *  net.minecraftforge.network.NetworkHooks
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Chao;
import com.exemplo.desejos.Dados;
import com.exemplo.desejos.DesejosMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

public class Orbe
extends Entity {
    private static final EntityDataAccessor<Integer> NUMERO = SynchedEntityData.m_135353_(Orbe.class, (EntityDataSerializer)EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<Boolean> LARGADA = SynchedEntityData.m_135353_(Orbe.class, (EntityDataSerializer)EntityDataSerializers.f_135035_);

    public Orbe(EntityType<? extends Orbe> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public void definirNumero(int numero) {
        this.f_19804_.m_135381_(NUMERO, (Object)numero);
    }

    public void definirLargada() {
        this.f_19804_.m_135381_(LARGADA, (Object)true);
    }

    public int numero() {
        return (Integer)this.f_19804_.m_135370_(NUMERO);
    }

    public void m_8119_() {
        ServerLevel mundo;
        Level level;
        super.m_8119_();
        if (this.m_9236_().f_46443_) {
            if (!((Boolean)this.f_19804_.m_135370_(LARGADA)).booleanValue() && this.f_19796_.m_188503_(8) == 0) {
                this.m_9236_().m_7106_((ParticleOptions)ParticleTypes.f_123765_, this.m_20185_() + (this.f_19796_.m_188500_() - 0.5), this.m_20186_() + 0.5, this.m_20189_() + (this.f_19796_.m_188500_() - 0.5), 0.0, 0.02, 0.0);
            }
            return;
        }
        if (this.f_19797_ % 20 == 5 && (level = this.m_9236_()) instanceof ServerLevel && !(mundo = (ServerLevel)level).m_6425_(this.m_20183_()).m_76178_()) {
            BlockPos seco = Chao.procurar(mundo, this.m_20183_().m_123341_(), this.m_20183_().m_123343_(), 32);
            if (seco != null) {
                this.m_6021_((double)seco.m_123341_() + 0.5, seco.m_123342_(), (double)seco.m_123343_() + 0.5);
            } else {
                Dados.obter(mundo.m_7654_()).esconder(mundo.m_7654_().m_129783_(), this.numero());
                this.m_146870_();
            }
            return;
        }
        if (((Boolean)this.f_19804_.m_135370_(LARGADA)).booleanValue() && !this.m_20069_()) {
            this.m_20334_(0.0, this.m_20096_() && this.f_19797_ > 2 ? -0.04 : this.m_20184_().f_82480_ - 0.04, 0.0);
            this.m_6478_(MoverType.SELF, this.m_20184_());
        }
        if (this.f_19797_ % 20 == 0 && this.m_9236_().m_7654_() != null) {
            Dados dados = Dados.obter(this.m_9236_().m_7654_());
            if (this.m_20186_() < (double)(this.m_9236_().m_141937_() - 5)) {
                dados.esconder(this.m_9236_().m_7654_().m_129783_(), this.numero());
                this.m_146870_();
            } else if (this.m_9236_().m_46472_() == Level.f_46428_) {
                dados.registrar(this.numero(), this.m_20183_().m_123341_(), this.m_20183_().m_123343_());
            }
        }
    }

    public InteractionResult m_6096_(Player jogador, InteractionHand mao) {
        if (!this.m_9236_().f_46443_ && !this.m_213877_()) {
            ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)DesejosMod.ORBES.get((Integer)this.f_19804_.m_135370_(NUMERO)).get()));
            this.m_9236_().m_5594_(null, this.m_20183_(), SoundEvents.f_11739_, SoundSource.PLAYERS, 1.0f, 0.6f);
            this.m_146870_();
        }
        return InteractionResult.m_19078_((boolean)this.m_9236_().f_46443_);
    }

    public boolean m_6087_() {
        return !this.m_213877_();
    }

    protected void m_8097_() {
        this.f_19804_.m_135372_(NUMERO, (Object)0);
        this.f_19804_.m_135372_(LARGADA, (Object)false);
    }

    protected void m_7378_(CompoundTag tag) {
        this.definirNumero(tag.m_128451_("numero"));
        if (tag.m_128471_("largada")) {
            this.definirLargada();
        }
    }

    protected void m_7380_(CompoundTag tag) {
        tag.m_128405_("numero", ((Integer)this.f_19804_.m_135370_(NUMERO)).intValue());
        tag.m_128379_("largada", ((Boolean)this.f_19804_.m_135370_(LARGADA)).booleanValue());
    }

    public Packet<ClientGamePacketListener> m_5654_() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

