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
    private static final EntityDataAccessor<Integer> NUMERO = SynchedEntityData.defineId(Orbe.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LARGADA = SynchedEntityData.defineId(Orbe.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);

    public Orbe(EntityType<? extends Orbe> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public void definirNumero(int numero) {
        this.entityData.packDirty(NUMERO, (Object)numero);
    }

    public void definirLargada() {
        this.entityData.packDirty(LARGADA, (Object)true);
    }

    public int numero() {
        return (Integer)this.entityData.get(NUMERO);
    }

    public void tick() {
        ServerLevel mundo;
        Level level;
        super.tick();
        if (this.level().isClientSide) {
            if (!((Boolean)this.entityData.get(LARGADA)).booleanValue() && this.random.lambda$static$0(8) == 0) {
                this.level().addParticle((ParticleOptions)ParticleTypes.SQUID_INK, this.getX() + (this.random.nextDouble() - 0.5), this.getY() + 0.5, this.getZ() + (this.random.nextDouble() - 0.5), 0.0, 0.02, 0.0);
            }
            return;
        }
        if (this.tickCount % 20 == 5 && (level = this.level()) instanceof ServerLevel && !(mundo = (ServerLevel)level).getFluidState(this.blockPosition()).isEmpty()) {
            BlockPos seco = Chao.procurar(mundo, this.blockPosition().getX(), this.blockPosition().getZ(), 32);
            if (seco != null) {
                this.teleportTo((double)seco.getX() + 0.5, seco.getY(), (double)seco.getZ() + 0.5);
            } else {
                Dados.obter(mundo.getServer()).esconder(mundo.getServer().overworld(), this.numero());
                this.discard();
            }
            return;
        }
        if (((Boolean)this.entityData.get(LARGADA)).booleanValue() && !this.isInWater()) {
            this.setDeltaMovement(0.0, this.onGround() && this.tickCount > 2 ? -0.04 : this.getDeltaMovement().y - 0.04, 0.0);
            this.move(MoverType.SELF, this.getDeltaMovement());
        }
        if (this.tickCount % 20 == 0 && this.level().getServer() != null) {
            Dados dados = Dados.obter(this.level().getServer());
            if (this.getY() < (double)(this.level().getMinBuildHeight() - 5)) {
                dados.esconder(this.level().getServer().overworld(), this.numero());
                this.discard();
            } else if (this.level().dimension() == Level.OVERWORLD) {
                dados.registrar(this.numero(), this.blockPosition().getX(), this.blockPosition().getZ());
            }
        }
    }

    public InteractionResult readAdditionalSaveData(Player jogador, InteractionHand mao) {
        if (!this.level().isClientSide && !this.isRemoved()) {
            ItemHandlerHelper.giveItemToPlayer((Player)jogador, (ItemStack)new ItemStack((ItemLike)DesejosMod.ORBES.get((Integer)this.entityData.get(NUMERO)).get()));
            this.level().playSound(null, this.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 0.6f);
            this.discard();
        }
        return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
    }

    public boolean isPickable() {
        return !this.isRemoved();
    }

    protected void defineSynchedData() {
        this.entityData.define(NUMERO, (Object)0);
        this.entityData.define(LARGADA, (Object)false);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.definirNumero(tag.getInt("numero"));
        if (tag.getBoolean("largada")) {
            this.definirLargada();
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("numero", ((Integer)this.entityData.get(NUMERO)).intValue());
        tag.putBoolean("largada", ((Boolean)this.entityData.get(LARGADA)).booleanValue());
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

