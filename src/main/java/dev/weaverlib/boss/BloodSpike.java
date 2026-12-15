package dev.weaverlib.boss;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Homing phase-two spike, also used for delayed spikes that rise beneath players in the mist. */
public final class BloodSpike extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Integer> TARGET = SynchedEntityData.defineId(BloodSpike.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(BloodSpike.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GROUND_SPIKE = SynchedEntityData.defineId(BloodSpike.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath("weaverlib", "blood_spike"));
    private static final double SPEED = .68;

    public BloodSpike(EntityType<? extends BloodSpike> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public BloodSpike(Level level, BloodElemental owner, LivingEntity target, boolean groundSpike) {
        this(BloodElemental.BLOOD_SPIKE.get(), level);
        setOwner(owner);
        entityData.set(TARGET, target.getId());
        entityData.set(GROUND_SPIKE, groundSpike);
        entityData.set(DELAY, groundSpike ? 18 : 0);
        Vec3 start = groundSpike
            ? new Vec3(target.getX(), target.getY() + .03, target.getZ())
            : owner.position().add(0, 3.0, 0);
        setPos(start);
        if (!groundSpike) setDeltaMovement(target.getBoundingBox().getCenter().subtract(start).normalize().scale(SPEED));
    }

    @Override protected Item getDefaultItem() { return Items.NETHER_WART; }

    public int riseDelay() { return entityData.get(DELAY); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET, -1);
        builder.define(DELAY, 0);
        builder.define(GROUND_SPIKE, false);
    }

    @Override public void tick() {
        if (entityData.get(DELAY) > 0) {
            entityData.set(DELAY, entityData.get(DELAY) - 1);
            tickCount++;
            return;
        }

        Entity target = level().getEntity(entityData.get(TARGET));
        if (target instanceof LivingEntity living && living.isAlive()) {
            Vec3 desired = living.getBoundingBox().getCenter().subtract(position()).normalize();
            if (entityData.get(GROUND_SPIKE)) desired = desired.add(0, .6, 0).normalize();
            Vec3 current = getDeltaMovement().scale(.86).add(desired.scale(.14));
            if (current.lengthSqr() > 1.0e-5) setDeltaMovement(current.normalize().scale(SPEED));
        }
        super.tick();
    }

    @Override protected void onHitEntity(net.minecraft.world.phys.EntityHitResult hit) {
        if (hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, true, true), getOwner());
            if (living instanceof Player player && !player.getAbilities().invulnerable) {
                DamageSource source = new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(DAMAGE), getOwner(), this);
                player.hurt(source, Math.max(.1F, player.getMaxHealth() * .25F));
            }
        }
        discard();
    }

    @Override protected void onHitBlock(net.minecraft.world.phys.BlockHitResult hit) {
        level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.STONE_HIT,
            net.minecraft.sounds.SoundSource.HOSTILE, .8F, .65F);
        discard();
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Target", entityData.get(TARGET));
        tag.putInt("Delay", entityData.get(DELAY));
        tag.putBoolean("GroundSpike", entityData.get(GROUND_SPIKE));
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TARGET, tag.getInt("Target"));
        entityData.set(DELAY, Math.clamp(tag.getInt("Delay"), 0, 40));
        entityData.set(GROUND_SPIKE, tag.getBoolean("GroundSpike"));
    }
}
