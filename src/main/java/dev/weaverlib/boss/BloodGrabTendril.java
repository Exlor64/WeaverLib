package dev.weaverlib.boss;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A hittable visual tether. Three hits from its captive break the grab. */
public final class BloodGrabTendril extends Entity {
    private static final EntityDataAccessor<Integer> BOSS = SynchedEntityData.defineId(BloodGrabTendril.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAPTIVE = SynchedEntityData.defineId(BloodGrabTendril.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HITS = SynchedEntityData.defineId(BloodGrabTendril.class, EntityDataSerializers.INT);

    public BloodGrabTendril(EntityType<? extends BloodGrabTendril> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    void bind(BloodElemental boss, Player captive) {
        entityData.set(BOSS, boss.getId());
        entityData.set(CAPTIVE, captive.getId());
        setPos(frontOf(captive));
    }

    public BloodElemental boss() {
        Entity entity = level().getEntity(entityData.get(BOSS));
        return entity instanceof BloodElemental blood ? blood : null;
    }

    public LivingEntity captive() {
        Entity entity = level().getEntity(entityData.get(CAPTIVE));
        return entity instanceof LivingEntity living ? living : null;
    }

    public int escapeHits() { return entityData.get(HITS); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BOSS, -1);
        builder.define(CAPTIVE, -1);
        builder.define(HITS, 0);
    }

    @Override public void tick() {
        super.tick();
        LivingEntity player = captive();
        if (boss() == null || player == null || !player.isAlive()) {
            discard();
            return;
        }
        setPos(frontOf(player));
    }

    private static Vec3 frontOf(LivingEntity player) {
        return player.getEyePosition().add(player.getLookAngle().scale(.85)).add(0, -.3, 0);
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !(source.getEntity() instanceof Player attacker)
                || captive() != attacker || amount <= 0 || !Float.isFinite(amount)) return false;
        int hits = entityData.get(HITS) + 1;
        entityData.set(HITS, hits);
        level().playSound(null, this, hits >= 3 ? SoundEvents.CHAIN_BREAK : SoundEvents.CHAIN_HIT,
            SoundSource.HOSTILE, 1.0F, .55F + hits * .15F);
        attacker.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        if (hits >= 3) {
            BloodElemental blood = boss();
            if (blood != null) blood.releaseGrab(attacker, true);
            discard();
        }
        return true;
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Boss", entityData.get(BOSS));
        tag.putInt("Captive", entityData.get(CAPTIVE));
        tag.putInt("Hits", entityData.get(HITS));
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(BOSS, tag.getInt("Boss"));
        entityData.set(CAPTIVE, tag.getInt("Captive"));
        entityData.set(HITS, Math.clamp(tag.getInt("Hits"), 0, 3));
    }

    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean isAttackable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith() { return !isRemoved(); }
    @Override public boolean isPushable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
}
