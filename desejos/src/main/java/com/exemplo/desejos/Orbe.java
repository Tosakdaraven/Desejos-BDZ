package com.exemplo.desejos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

/** A orbe flutuando no mundo, à espera de ser recolhida. */
public class Orbe extends Entity {
    private static final EntityDataAccessor<Integer> NUMERO =
            SynchedEntityData.defineId(Orbe.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> LARGADA =
            SynchedEntityData.defineId(Orbe.class, EntityDataSerializers.BOOLEAN);

    public Orbe(EntityType<? extends Orbe> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public void definirNumero(int numero) {
        entityData.set(NUMERO, numero);
    }

    public void definirLargada() {
        entityData.set(LARGADA, true);
    }

    public int numero() {
        return entityData.get(NUMERO);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (!entityData.get(LARGADA) && random.nextInt(8) == 0) {
                level().addParticle(ParticleTypes.SQUID_INK, getX() + (random.nextDouble() - 0.5),
                        getY() + 0.5, getZ() + (random.nextDouble() - 0.5), 0, 0.02, 0);
            }
            return;
        }
        if (tickCount % 20 == 5 && level() instanceof ServerLevel mundo
                && !mundo.getFluidState(blockPosition()).isEmpty()) {
            BlockPos seco = Chao.procurar(mundo, blockPosition().getX(), blockPosition().getZ(), 32);
            if (seco != null) {
                teleportTo(seco.getX() + 0.5, seco.getY(), seco.getZ() + 0.5);
            } else {
                Dados.obter(mundo.getServer()).esconder(mundo.getServer().overworld(), numero());
                discard();
            }
            return;
        }
        // orbe largada cai se tirarem o chão; as dos esconderijos ficam onde estão
        if (entityData.get(LARGADA) && !isInWater()) {
            setDeltaMovement(0, onGround() && tickCount > 2 ? -0.04 : getDeltaMovement().y - 0.04, 0);
            move(MoverType.SELF, getDeltaMovement());
        }
        if (tickCount % 20 == 0 && level().getServer() != null) {
            Dados dados = Dados.obter(level().getServer());
            if (getY() < level().getMinBuildHeight() - 5) { // caiu no vazio: ganha outro esconderijo
                dados.esconder(level().getServer().overworld(), numero());
                discard();
            } else if (level().dimension() == Level.OVERWORLD) {
                dados.registrar(numero(), blockPosition().getX(), blockPosition().getZ());
            }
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
        entityData.define(LARGADA, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        definirNumero(tag.getInt("numero"));
        if (tag.getBoolean("largada")) definirLargada();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("numero", entityData.get(NUMERO));
        tag.putBoolean("largada", entityData.get(LARGADA));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
