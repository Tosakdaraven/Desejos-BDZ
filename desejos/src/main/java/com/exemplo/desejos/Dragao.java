package com.exemplo.desejos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

/** Conduz o ritual inteiro: orbes piscando, dragão surgindo, desejo e despedida. */
public class Dragao extends Entity {
    public static final int RITUAL = 0, SURGINDO = 1, ESPERANDO = 2, PARTINDO = 3;
    public static final int T_RITUAL = 100, T_SURGIR = 220, T_PARTIR = 200;
    private static final EntityDataAccessor<Integer> FASE =
            SynchedEntityData.defineId(Dragao.class, EntityDataSerializers.INT);

    /** Ticks desde o começo da fase atual, contados dos dois lados. */
    public int tempo;
    private UUID invocador;
    private int desejo = -1, detalhe;

    public Dragao(EntityType<? extends Dragao> tipo, Level mundo) {
        super(tipo, mundo);
        this.noCulling = true;
    }

    public void invocarPor(ServerPlayer jogador) {
        invocador = jogador.getUUID();
        setYRot(jogador.getYRot() + 180); // de frente para o jogador
    }

    public int fase() {
        return entityData.get(FASE);
    }

    private void mudarFase(int fase) {
        entityData.set(FASE, fase);
        tempo = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> chave) {
        super.onSyncedDataUpdated(chave);
        if (level().isClientSide && FASE.equals(chave)) tempo = 0;
    }

    @Override
    public void tick() {
        super.tick();
        tempo++;
        if (level().isClientSide) {
            if (fase() == RITUAL) {
                level().addParticle(ParticleTypes.SQUID_INK, getX() + (random.nextDouble() - 0.5) * 4,
                        getY() + 0.5, getZ() + (random.nextDouble() - 0.5) * 4, 0, 0.1, 0);
            }
            return;
        }
        ServerPlayer jogador = invocador == null ? null : level().getServer().getPlayerList().getPlayer(invocador);
        switch (fase()) {
            case RITUAL -> {
                int intervalo = Math.max(3, 20 - tempo / 5);
                if (tempo % intervalo == 0) som(SoundEvents.BEACON_AMBIENT, 2, 0.5F + tempo / 80.0F);
                if (tempo >= T_RITUAL) {
                    som(SoundEvents.LIGHTNING_BOLT_THUNDER, 6, 0.6F);
                    mudarFase(SURGINDO);
                }
            }
            case SURGINDO -> {
                if (tempo >= T_SURGIR) {
                    som(DesejosMod.VOZ.get(), 8, 1);
                    if (jogador != null) {
                        jogador.connection.send(new ClientboundSetTitleTextPacket(
                                Component.literal("You Have One Wish")));
                    }
                    mudarFase(ESPERANDO);
                }
            }
            case ESPERANDO -> {
                if (tempo >= 80 && tempo % 80 == 0 && jogador != null) {
                    Rede.abrirDesejos(jogador, getId(), ModList.get().isLoaded("colisao"));
                }
                if (tempo > 20 * 180) { // ninguém escolheu
                    mudarFase(PARTINDO);
                    som(SoundEvents.BEACON_DEACTIVATE, 4, 0.6F);
                }
            }
            default -> {
                if (tempo == 1) som(SoundEvents.BEACON_ACTIVATE, 6, 1.4F);
                if (tempo == 60) som(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6, 0.5F);
                if (tempo == 110) som(SoundEvents.FIREWORK_ROCKET_LAUNCH, 6, 0.6F);
                if (tempo >= T_PARTIR) {
                    if (jogador != null && desejo >= 0) Desejos.realizar(jogador, desejo, detalhe);
                    discard();
                }
            }
        }
    }

    public void escolher(ServerPlayer jogador, int novoDesejo, int novoDetalhe) {
        if (fase() != ESPERANDO || !jogador.getUUID().equals(invocador)) return;
        desejo = novoDesejo;
        detalhe = novoDetalhe;
        mudarFase(PARTINDO);
    }

    private void som(net.minecraft.sounds.SoundEvent som, float volume, float tom) {
        level().playSound(null, blockPosition(), som, SoundSource.HOSTILE, volume, tom);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(80);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distancia) {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(FASE, RITUAL);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
