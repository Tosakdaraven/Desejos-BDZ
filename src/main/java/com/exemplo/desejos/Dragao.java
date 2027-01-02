/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.fml.ModList
 *  net.minecraftforge.network.NetworkHooks
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Desejos;
import com.exemplo.desejos.DesejosMod;
import com.exemplo.desejos.Rede;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkHooks;

public class Dragao
extends Entity {
    public static final int RITUAL = 0;
    public static final int SURGINDO = 1;
    public static final int ESPERANDO = 2;
    public static final int PARTINDO = 3;
    public static final int T_RITUAL = 100;
    public static final int T_SURGIR = 220;
    public static final int T_PARTIR = 200;
    private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(Dragao.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public int tempo;
    private UUID invocador;
    private int desejo = -1;
    private int detalhe;

    public Dragao(EntityType<? extends Dragao> tipo, Level mundo) {
        super(tipo, mundo);
        this.noCulling = true;
    }

    public void invocarPor(ServerPlayer jogador) {
        this.invocador = jogador.getUUID();
        this.setYRot(jogador.getYRot() + 180.0f);
    }

    public int fase() {
        return (Integer)this.entityData.get(FASE);
    }

    private void mudarFase(int fase) {
        this.entityData.packDirty(FASE, (Object)fase);
        this.tempo = 0;
    }

    public void updateRenderSubState(EntityDataAccessor<?> chave) {
        super.updateRenderSubState(chave);
        if (this.level().isClientSide && FASE.equals(chave)) {
            this.tempo = 0;
        }
    }

    public void tick() {
        super.tick();
        ++this.tempo;
        if (this.level().isClientSide) {
            if (this.fase() == 0) {
                this.level().addParticle((ParticleOptions)ParticleTypes.SQUID_INK, this.getX() + (this.random.nextDouble() - 0.5) * 4.0, this.getY() + 0.5, this.getZ() + (this.random.nextDouble() - 0.5) * 4.0, 0.0, 0.1, 0.0);
            }
            return;
        }
        ServerPlayer jogador = this.invocador == null ? null : this.level().getServer().getPlayerList().getPlayer(this.invocador);
        switch (this.fase()) {
            case 0: {
                int intervalo = Math.max(3, 20 - this.tempo / 5);
                if (this.tempo % intervalo == 0) {
                    this.som(SoundEvents.BEACON_AMBIENT, 2.0f, 0.5f + (float)this.tempo / 80.0f);
                }
                if (this.tempo < 100) break;
                this.som(SoundEvents.LIGHTNING_BOLT_THUNDER, 6.0f, 0.6f);
                this.mudarFase(1);
                break;
            }
            case 1: {
                if (this.tempo < 220) break;
                this.som((SoundEvent)DesejosMod.VOZ.get(), 8.0f, 1.0f);
                if (jogador != null) {
                    jogador.connection.send((Packet)new ClientboundSetTitleTextPacket((Component)Component.literal((String)"You Have One Wish")));
                }
                this.mudarFase(2);
                break;
            }
            case 2: {
                if (this.tempo >= 80 && this.tempo % 80 == 0 && jogador != null) {
                    Rede.abrirDesejos(jogador, this.getId(), ModList.get().isLoaded("colisao"));
                }
                if (this.tempo <= 3600) break;
                this.mudarFase(3);
                this.som(SoundEvents.BEACON_DEACTIVATE, 4.0f, 0.6f);
                break;
            }
            default: {
                if (this.tempo == 1) {
                    this.som(SoundEvents.BEACON_ACTIVATE, 6.0f, 1.4f);
                }
                if (this.tempo == 60) {
                    this.som(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6.0f, 0.5f);
                }
                if (this.tempo == 110) {
                    this.som(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6.0f, 0.6f);
                }
                if (this.tempo < 200) break;
                if (jogador != null && this.desejo >= 0) {
                    Desejos.realizar(jogador, this.desejo, this.detalhe);
                }
                this.discard();
            }
        }
    }

    public void escolher(ServerPlayer jogador, int novoDesejo, int novoDetalhe) {
        if (this.fase() != 2 || !jogador.getUUID().equals(this.invocador)) {
            return;
        }
        this.desejo = novoDesejo;
        this.detalhe = novoDetalhe;
        this.mudarFase(3);
    }

    private void som(SoundEvent som, float volume, float tom) {
        this.level().playSound(null, this.blockPosition(), som, SoundSource.HOSTILE, volume, tom);
    }

    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(80.0);
    }

    public boolean shouldRenderAtSqrDistance(double distancia) {
        return true;
    }

    protected void defineSynchedData() {
        this.entityData.define(FASE, (Object)0);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

