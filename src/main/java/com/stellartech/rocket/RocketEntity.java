package com.stellartech.rocket;

import com.stellartech.ModRegistry;
import com.stellartech.SpaceEvents;
import com.stellartech.StellarTech;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

public class RocketEntity extends Entity {
    public static final int FUEL_NEEDED = 3;
    private static final int COUNTDOWN = 100;
    private static final double FLIGHT_HEIGHT = 320;

    private static final EntityDataAccessor<Integer> FUEL =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LAUNCHED =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.BOOLEAN);

    private int countdown;
    private boolean arriving;

    public RocketEntity(EntityType<? extends RocketEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(FUEL, 0);
        entityData.define(LAUNCHED, false);
    }

    public boolean isLaunched() {
        return entityData.get(LAUNCHED);
    }

    public boolean isArriving() {
        return arriving;
    }

    private int fuel() {
        return entityData.get(FUEL);
    }

    @Override
    public void tick() {
        super.tick();
        if (isLaunched()) {
            fly();
        } else {
            if (!level().isClientSide) {
                tickCountdown();
            }
            // гравитация, пока стоим на площадке
            double fall = onGround() ? -0.01 : Math.max(getDeltaMovement().y - 0.04, -1.0);
            setDeltaMovement(0, fall, 0);
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    private void tickCountdown() {
        if (!(getFirstPassenger() instanceof ServerPlayer player)) {
            countdown = 0;
            return;
        }
        if (fuel() < FUEL_NEEDED) {
            if (tickCount % 20 == 0) {
                player.displayClientMessage(Component.translatable("message.stellartech.need_fuel", fuel(), FUEL_NEEDED), true);
            }
            return;
        }
        if (level().dimension() != Level.OVERWORLD && level().dimension() != StellarTech.MOON) {
            player.displayClientMessage(Component.translatable("message.stellartech.wrong_dimension"), true);
            return;
        }
        if (!level().canSeeSky(blockPosition().above(3))) {
            countdown = 0;
            player.displayClientMessage(Component.translatable("message.stellartech.no_sky"), true);
            return;
        }
        if (countdown % 20 == 0) {
            player.displayClientMessage(Component.translatable("message.stellartech.countdown", (COUNTDOWN - countdown) / 20), true);
            level().playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        if (++countdown >= COUNTDOWN) {
            countdown = 0;
            entityData.set(LAUNCHED, true);
            level().playSound(null, blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 4.0F, 0.5F);
        }
    }

    private void fly() {
        double speed = Math.min(Math.max(getDeltaMovement().y, 0) + 0.02, 1.2);
        setDeltaMovement(0, speed, 0);
        move(MoverType.SELF, getDeltaMovement());

        if (level().isClientSide) {
            for (int i = 0; i < 6; i++) {
                double dx = (random.nextDouble() - 0.5) * 0.5;
                double dz = (random.nextDouble() - 0.5) * 0.5;
                level().addParticle(ParticleTypes.FLAME, getX() + dx, getY() - 0.1, getZ() + dz, dx * 0.2, -0.4, dz * 0.2);
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + dx, getY() - 0.5, getZ() + dz, dx * 0.3, -0.2, dz * 0.3);
            }
            return;
        }
        if (verticalCollision) {
            entityData.set(LAUNCHED, false);
            entityData.set(FUEL, 0);
            return;
        }
        if (getY() >= FLIGHT_HEIGHT) {
            travel();
        }
    }

    private void travel() {
        if (!(getFirstPassenger() instanceof ServerPlayer player)) {
            discard();
            return;
        }
        boolean fromMoon = level().dimension() == StellarTech.MOON;
        ServerLevel destination = player.server.getLevel(fromMoon ? Level.OVERWORLD : StellarTech.MOON);
        if (destination == null) {
            player.displayClientMessage(Component.translatable("message.stellartech.no_moon"), false);
            entityData.set(LAUNCHED, false);
            return;
        }
        double x = Mth.floor(getX()) + 0.5;
        double z = Mth.floor(getZ()) + 0.5;
        int rocketY = surface(destination, x, z);
        int playerY = surface(destination, x + 2, z);

        arriving = true;
        player.stopRiding();
        player.teleportTo(destination, x + 2, playerY, z, player.getYRot(), player.getXRot());
        player.fallDistance = 0;

        RocketEntity landed = ModRegistry.ROCKET_ENTITY.get().create(destination);
        if (landed != null) {
            landed.setPos(x, rocketY, z);
            destination.addFreshEntity(landed);
        }
        player.displayClientMessage(Component.translatable(
                fromMoon ? "message.stellartech.welcome_home" : "message.stellartech.welcome_moon"), false);
        discard();
    }

    private static int surface(ServerLevel level, double x, double z) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        level.getChunk(bx >> 4, bz >> 4); // догружаем чанк, иначе высота неизвестна
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
        return y <= level.getMinBuildHeight() ? 100 : y;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isLaunched()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModRegistry.FUEL_CANISTER.get())) {
            if (!level().isClientSide) {
                if (fuel() < FUEL_NEEDED) {
                    entityData.set(FUEL, fuel() + 1);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ModRegistry.EMPTY_CANISTER.get()));
                    }
                }
                player.displayClientMessage(Component.translatable("message.stellartech.fuel", fuel(), FUEL_NEEDED), true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) {
            boolean toMoon = level().dimension() != StellarTech.MOON;
            if (toMoon && !player.isCreative() && !SpaceEvents.hasSuit(player)) {
                player.displayClientMessage(Component.translatable("message.stellartech.need_suit"), true);
            } else {
                player.startRiding(this);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || isLaunched() || isVehicle()
                || !(source.getEntity() instanceof Player player)) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            spawnAtLocation(ModRegistry.ROCKET.get());
        }
        discard();
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.6;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(FUEL, tag.getInt("Fuel"));
        entityData.set(LAUNCHED, tag.getBoolean("Launched"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuel", fuel());
        tag.putBoolean("Launched", isLaunched());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
