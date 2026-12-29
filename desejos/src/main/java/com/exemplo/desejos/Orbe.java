package com.exemplo.desejos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

/** A orbe flutuando no mundo, à espera de ser recolhida. */
public class Orbe extends Entity {
    private static final EntityDataAccessor<Integer> NUMERO =
            SynchedEntityData.defineId(Orbe.class, EntityDataSerializers.INT);

    public Orbe(EntityType<? extends Orbe> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public void definirNumero(int numero) {
        entityData.set(NUMERO, numero);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.SQUID_INK, getX() + (random.nextDouble() - 0.5),
                    getY() + 0.5, getZ() + (random.nextDouble() - 0.5), 0, 0.03, 0);
        }
    }

    @Override
    public InteractionResult interact(Player jogador, InteractionHand mao) {
        if (!level().isClientSide && !isRemoved()) {
            ItemHandlerHelper.giveItemToPlayer(jogador,
                    new ItemStack(DesejosMod.ORBES.get(entityData.get(NUMERO)).get()));
            level().playSound(null, blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, 0.6F);
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(NUMERO, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        definirNumero(tag.getInt("numero"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("numero", entityData.get(NUMERO));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
