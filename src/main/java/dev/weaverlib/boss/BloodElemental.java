package dev.weaverlib.boss;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

/** Server-authoritative boss state and combat for the Blood Elemental. */
public final class BloodElemental extends Monster {
    public static final int MAX_TENDRILS = 10;
    public static final int HITS_PER_TENDRIL = 50;
    public static final double ATTACK_RANGE = 16.0;
    private static final float STARTING_HEALTH = 1000.0F;
    private static final EntityDataAccessor<Integer> TENDRILS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TENDRIL_HITS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LASH_ANIMATION = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LASH_TARGET = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ROLL_TICKS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BUBBLE_TICKS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MIST_STATE = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MIST_TICKS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> MIST_RADIUS = SynchedEntityData.defineId(BloodElemental.class, EntityDataSerializers.FLOAT);
    private static final ResourceKey<DamageType> BLOOD_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
        ResourceLocation.fromNamespaceAndPath("weaverlib", "blood_tendril"));

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "weaverlib");
    public static final DeferredHolder<EntityType<?>, EntityType<BloodElemental>> TYPE = ENTITIES.register("blood_elemental",
        () -> EntityType.Builder.<BloodElemental>of(BloodElemental::new, MobCategory.MONSTER)
            .sized(4.5F, 6.5F).clientTrackingRange(16).updateInterval(2).build("weaverlib:blood_elemental"));
    public static final DeferredHolder<EntityType<?>, EntityType<BloodSpike>> BLOOD_SPIKE = ENTITIES.register("blood_spike",
        () -> EntityType.Builder.<BloodSpike>of(BloodSpike::new, MobCategory.MISC).sized(.35F, .8F)
            .noSave().noSummon().clientTrackingRange(48).updateInterval(1).build("weaverlib:blood_spike"));
    public static final DeferredHolder<EntityType<?>, EntityType<BloodGrabTendril>> GRAB_TENDRIL = ENTITIES.register("blood_grab_tendril",
        () -> EntityType.Builder.<BloodGrabTendril>of(BloodGrabTendril::new, MobCategory.MISC).sized(.7F, .9F)
            .noSave().noSummon().clientTrackingRange(48).updateInterval(1).build("weaverlib:blood_grab_tendril"));

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.translatable("entity.weaverlib.blood_elemental"), BossEvent.BossBarColor.RED,
        BossEvent.BossBarOverlay.PROGRESS);
    private UUID grabbedPlayer;
    private int grabTime;
    private int drainCooldown;
    private int attackCooldown;
    private int spikeCooldown;
    private int mistCooldown;
    private int mistElapsed;
    private BloodGrabTendril grabTendril;
    private float displayedProgress = -1.0F;

    public BloodElemental(EntityType<? extends BloodElemental> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 100;
    }

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener(BloodElemental::attributes);
        NeoForge.EVENT_BUS.addListener(BloodElemental::playerDeath);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(TYPE.get(), Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, STARTING_HEALTH)
            .add(Attributes.MOVEMENT_SPEED, 0.31)
            .add(Attributes.ATTACK_DAMAGE, 4.0)
            .add(Attributes.FOLLOW_RANGE, 40.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
            .add(Attributes.ARMOR, 0.0)
            .build());
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new BloodCombatGoal());
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TENDRILS, MAX_TENDRILS);
        builder.define(TENDRIL_HITS, 0);
        builder.define(PHASE, 1);
        builder.define(LASH_ANIMATION, 0);
        builder.define(LASH_TARGET, -1);
        builder.define(ROLL_TICKS, 0);
        builder.define(BUBBLE_TICKS, 0);
        builder.define(MIST_STATE, 0);
        builder.define(MIST_TICKS, 0);
        builder.define(MIST_RADIUS, 0.0F);
    }

    public int tendrils() { return entityData.get(TENDRILS); }
    public int hitsOnCurrentTendril() { return entityData.get(TENDRIL_HITS); }
    public boolean phaseTwo() { return entityData.get(PHASE) >= 2; }
    public int lashAnimation() { return entityData.get(LASH_ANIMATION); }
    public LivingEntity lashTarget() {
        var target = level().getEntity(entityData.get(LASH_TARGET));
        return target instanceof LivingEntity living ? living : null;
    }
    public int bubbleTicks() { return entityData.get(BUBBLE_TICKS); }
    public int mistState() { return entityData.get(MIST_STATE); }
    public int mistTicks() { return entityData.get(MIST_TICKS); }
    public float mistRadius() { return entityData.get(MIST_RADIUS); }

    @Override public boolean isPushable() { return false; }
    public boolean rolling() { return entityData.get(ROLL_TICKS) > 0; }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || amount <= 0 || !Float.isFinite(amount) || isInvulnerableTo(source)) return false;
        if (tendrils() > 0) {
            int hitCount = hitsOnCurrentTendril() + 1;
            if (hitCount >= HITS_PER_TENDRIL) {
                entityData.set(TENDRILS, tendrils() - 1);
                entityData.set(TENDRIL_HITS, 0);
                level().playSound(null, this, SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.4F, .45F + tendrils() * .025F);
                refreshBossBar();
            } else {
                entityData.set(TENDRIL_HITS, hitCount);
                level().playSound(null, this, SoundEvents.STONE_HIT, SoundSource.HOSTILE, .8F, .55F + level().random.nextFloat() * .25F);
            }
            return true;
        }

        // The exposed core loses exactly one percent of its maximum health per accepted hit.
        float fixedDamage = getMaxHealth() * .01F;
        invulnerableTime = 0;
        boolean damaged = super.hurt(source, fixedDamage);
        if (damaged) {
            if (source.getEntity() instanceof LivingEntity attacker) setLastHurtByMob(attacker);
            refreshPhase();
            refreshBossBar();
        }
        return damaged;
    }

    private void restoreTendril() {
        if (isRemoved() || !isAlive() || tendrils() >= MAX_TENDRILS) return;
        entityData.set(TENDRILS, tendrils() + 1);
        entityData.set(TENDRIL_HITS, 0);
        level().playSound(null, this, SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.0F, .55F);
        refreshBossBar();
    }

    private static void playerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player dead) || dead.level().isClientSide) return;
        for (BloodElemental boss : dead.level().getEntitiesOfClass(BloodElemental.class,
                dead.getBoundingBox().inflate(32), BloodElemental::isAlive)) {
            boss.restoreTendril();
        }
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        refreshPhase();
        refreshBossBar();
        if (attackCooldown > 0) attackCooldown--;
        if (drainCooldown > 0) drainCooldown--;
        if (grabTime > 0) tickGrab();
        if (entityData.get(ROLL_TICKS) > 0) entityData.set(ROLL_TICKS, entityData.get(ROLL_TICKS) - 1);
        if (spikeCooldown > 0) spikeCooldown--;
        if (mistCooldown > 0) mistCooldown--;
        tickBubbleAttack();
        tickMistAttack();
    }

    private void refreshPhase() {
        if (entityData.get(PHASE) == 1 && getHealth() <= getMaxHealth() * .5F) {
            entityData.set(PHASE, 2);
            entityData.set(TENDRILS, Math.min(MAX_TENDRILS, tendrils() + MAX_TENDRILS / 2));
            entityData.set(TENDRIL_HITS, 0);
            spikeCooldown = 60;
            mistCooldown = 120;
            level().playSound(null, this, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.3F, .55F);
            if (level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                serverLevel.players().stream().filter(p -> p.distanceToSqr(this) <= 64 * 64)
                    .forEach(p -> p.displayClientMessage(Component.literal("The Blood Elemental's core splits open!"), false));
            }
        }
    }

    private void refreshBossBar() {
        float progress = Math.clamp(getHealth() / getMaxHealth(), 0.0F, 1.0F);
        if (progress != displayedProgress) {
            displayedProgress = progress;
            bossBar.setProgress(progress);
        }
    }

    private DamageSource bloodDamage() {
        var type = level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BLOOD_DAMAGE);
        return new DamageSource(type, this, this);
    }

    private void lash(Player target) {
        if (!target.isAlive() || target.isSpectator() || !hasLineOfSight(target)) return;
        entityData.set(LASH_ANIMATION, tickCount);
        entityData.set(LASH_TARGET, target.getId());
        float before = target.getHealth();
        target.hurt(bloodDamage(), Math.max(.1F, target.getMaxHealth() * .05F));
        float drained = Math.max(0, before - target.getHealth());
        if (drained > 0 && tendrils() == 0) heal(drained);
        Vec3 away = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        target.push(away.x * .32, .15, away.z * .32);
        target.hurtMarked = true;
        level().playSound(null, this, SoundEvents.SLIME_ATTACK, SoundSource.HOSTILE, 1.1F, .55F + level().random.nextFloat() * .2F);
    }

    private void beginGrab(Player target) {
        BloodGrabTendril tether = new BloodGrabTendril(GRAB_TENDRIL.get(), level());
        tether.bind(this, target);
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server) || !server.addFreshEntity(tether)) {
            tether.discard();
            return;
        }
        grabbedPlayer = target.getUUID();
        grabTendril = tether;
        grabTime = 50;
        level().playSound(null, this, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.2F, .45F);
    }

    public void releaseGrab(Player captive, boolean escaped) {
        if (captive == null || grabbedPlayer == null || !grabbedPlayer.equals(captive.getUUID())) return;
        finishGrab(escaped ? captive : null, escaped);
    }

    private void finishGrab(Player captive, boolean escaped) {
        grabbedPlayer = null;
        grabTime = 0;
        if (grabTendril != null && !grabTendril.isRemoved()) grabTendril.discard();
        grabTendril = null;
        if (escaped && captive != null) captive.displayClientMessage(Component.literal("You tear free of the Blood Elemental's tendril!"), true);
    }

    private void tickGrab() {
        Player target = level() instanceof net.minecraft.server.level.ServerLevel server
            ? server.getServer().getPlayerList().getPlayer(grabbedPlayer) : null;
        if (target == null || target.level() != level() || !target.isAlive() || target.isSpectator()
                || target.distanceToSqr(this) > grabRange(target) * grabRange(target)) {
            finishGrab(null, false);
            return;
        }
        Vec3 towardCore = position().add(0, 1.5, 0).subtract(target.position());
        if (towardCore.lengthSqr() > 2.5 * 2.5) {
            Vec3 pull = towardCore.normalize().scale(.045);
            target.setDeltaMovement(target.getDeltaMovement().scale(.72).add(pull));
        } else {
            target.setDeltaMovement(Vec3.ZERO);
        }
        target.hurtMarked = true;
        if (grabTime % 20 == 0) {
            float before = target.getHealth();
            target.hurt(bloodDamage(), Math.max(.1F, target.getMaxHealth() * .05F));
            float drained = Math.max(0, before - target.getHealth());
            if (drained > 0) heal(drained);
        }
        if (--grabTime == 0) finishGrab(null, false);
    }

    private static double grabRange(Player player) {
        boolean flying = player.getAbilities().flying || player.isFallFlying();
        return ATTACK_RANGE * (flying ? 2.5 : 1.0);
    }

    private void beginBubbleAttack() {
        entityData.set(BUBBLE_TICKS, 40);
        spikeCooldown = 110;
        level().playSound(null, this, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.5F, .35F);
    }

    private void tickBubbleAttack() {
        int remaining = bubbleTicks();
        if (remaining <= 0) return;
        remaining--;
        entityData.set(BUBBLE_TICKS, remaining);
        if (remaining > 0 && remaining % 10 == 0) {
            level().playSound(null, this, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, .8F, .4F + level().random.nextFloat() * .15F);
        }
        if (remaining == 0) launchSpikeVolley();
    }

    private void launchSpikeVolley() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        Player target = getTarget() instanceof Player player && player.isAlive() && !player.isSpectator()
            && distanceToSqr(player) <= ATTACK_RANGE * ATTACK_RANGE ? player : null;
        if (target == null) return;
        for (int i = 0; i < 3; i++) {
            BloodSpike spike = new BloodSpike(level(), this, target, false);
            spike.setDeltaMovement(spike.getDeltaMovement().add((i - 1) * .12, 0, (1 - i) * .08).normalize().scale(.68));
            server.addFreshEntity(spike);
        }
        level().playSound(null, this, SoundEvents.BONE_BLOCK_BREAK, SoundSource.HOSTILE, 1.2F, .65F);
    }

    private void beginMistAttack() {
        entityData.set(MIST_STATE, 1);
        entityData.set(MIST_TICKS, 50);
        entityData.set(MIST_RADIUS, 0.0F);
        mistElapsed = 0;
        getNavigation().stop();
        level().playSound(null, this, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.5F, .45F);
    }

    private void tickMistAttack() {
        int state = mistState();
        if (state == 0) return;
        int left = Math.max(0, mistTicks() - 1);
        if (state == 1 && left == 0) {
            entityData.set(MIST_STATE, 2);
            entityData.set(MIST_TICKS, 240);
            mistElapsed = 0;
            level().playSound(null, this, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 1.2F, .55F);
            updateMistRadius();
            return;
        }
        if (state == 2) {
            mistElapsed++;
            if (mistElapsed > 0 && mistElapsed % 45 == 0) summonGroundSpikes();
            if (left == 0) {
                entityData.set(MIST_STATE, 3);
                entityData.set(MIST_TICKS, 60);
                mistCooldown = 240;
            } else entityData.set(MIST_TICKS, left);
        } else if (state == 3) {
            if (left == 0) {
                entityData.set(MIST_STATE, 0);
                entityData.set(MIST_RADIUS, 0.0F);
                return;
            }
            entityData.set(MIST_TICKS, left);
        } else {
            entityData.set(MIST_TICKS, left);
        }
        updateMistRadius();
    }

    private void updateMistRadius() {
        int state = mistState();
        int left = mistTicks();
        float radius = 0;
        if (state == 2) {
            int elapsed = 240 - left;
            if (elapsed < 60) {
                float t = elapsed / 60.0F;
                t = t * t * (3.0F - 2.0F * t);
                radius = 4 + 28 * t;
            } else if (left < 60) {
                float t = left / 60.0F;
                radius = 32 * t * t * (3.0F - 2.0F * t);
            } else radius = 32;
        } else if (state == 3) {
            float t = left / 60.0F;
            radius = 32 * t * t * (3.0F - 2.0F * t);
        }
        entityData.set(MIST_RADIUS, radius);
    }

    private void summonGroundSpikes() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        double radius = mistRadius();
        var targets = server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius), player ->
            player.isAlive() && !player.isSpectator() && distanceToSqr(player) <= radius * radius).stream().limit(8).toList();
        for (Player player : targets) {
            BloodSpike spike = new BloodSpike(level(), this, player, true);
            server.addFreshEntity(spike);
        }
        if (!targets.isEmpty()) level().playSound(null, this, SoundEvents.STONE_PLACE, SoundSource.HOSTILE, .85F, .5F);
    }

    private void beginRoll(Player target) {
        Vec3 direction = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        setDeltaMovement(direction.scale(1.15).add(0, .08, 0));
        hasImpulse = true;
        entityData.set(ROLL_TICKS, 18);
        level().playSound(null, this, SoundEvents.SLIME_JUMP, SoundSource.HOSTILE, 1.5F, .55F);
    }

    @Override public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tendrils", tendrils());
        tag.putInt("TendrilHits", hitsOnCurrentTendril());
        tag.putInt("Phase", phaseTwo() ? 2 : 1);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TENDRILS, tag.contains("Tendrils")
            ? Math.clamp(tag.getInt("Tendrils"), 0, MAX_TENDRILS) : MAX_TENDRILS);
        entityData.set(TENDRIL_HITS, tag.contains("TendrilHits")
            ? Math.clamp(tag.getInt("TendrilHits"), 0, HITS_PER_TENDRIL - 1) : 0);
        entityData.set(PHASE, tag.getInt("Phase") >= 2 ? 2 : 1);
        refreshBossBar();
    }

    private final class BloodCombatGoal extends Goal {
        BloodCombatGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return getTarget() instanceof Player player && player.isAlive() && !player.isSpectator(); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void tick() {
            if (!(getTarget() instanceof Player target)) return;
            getLookControl().setLookAt(target, 30, 30);
            double distance = distanceToSqr(target);
            if (bubbleTicks() > 0 || mistState() == 1) {
                getNavigation().stop();
                return;
            }
            if (distance > 8 * 8) getNavigation().moveTo(target, phaseTwo() ? 1.45 : 1.15);
            else getNavigation().stop();

            if (distance <= ATTACK_RANGE * ATTACK_RANGE && attackCooldown <= 0 && tendrils() > 0) {
                lash(target);
                attackCooldown = phaseTwo() ? 4 : 7;
            }

            if (phaseTwo() && mistState() == 0 && bubbleTicks() == 0
                    && distance <= ATTACK_RANGE * ATTACK_RANGE && spikeCooldown <= 0) {
                beginBubbleAttack();
                return;
            }
            if (phaseTwo() && mistState() == 0 && bubbleTicks() == 0
                    && distance <= 32 * 32 && mistCooldown <= 0) {
                beginMistAttack();
                return;
            }

            if (distance <= grabRange(target) * grabRange(target) && drainCooldown <= 0 && grabTime <= 0) {
                beginGrab(target);
                drainCooldown = phaseTwo() ? 120 : 180;
            } else if (distance > 4 * 4 && distance <= ATTACK_RANGE * ATTACK_RANGE
                    && !rolling() && onGround() && level().random.nextInt(70) == 0) {
                beginRoll(target);
            }
        }
    }
}
