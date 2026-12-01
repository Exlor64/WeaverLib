package dev.weaverlib.essentia;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import com.leclowndu93150.thaumaturge.content.essentia.jar.BlockEntityJar;
import com.leclowndu93150.thaumaturge.content.infusion.BlockPedestal;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.mojang.serialization.Codec;
import dev.weaverlib.WeaverLib;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Server-authoritative primal-aspect infusion, ritual consumption, forms and powers. */
public final class EssentiaInfusion {
    public static final int CAPACITY = 1000;
    private static final int JAR_COST = AbstractBlockEntityJar.CAPACITY;
    private static final int JAR_COUNT = 4;
    private static final int POWER_COOLDOWN = 60;

    private static final DeferredRegister<AttachmentType<?>> DATA =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ASPECT = DATA.register(
        "essentia_aspect", () -> AttachmentType.builder(() -> EssentiaAspect.NONE.ordinal())
            .serialize(Codec.intRange(0, EssentiaAspect.values().length - 1)).copyOnDeath()
            .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> RESERVE = DATA.register(
        "essentia_reserve", () -> AttachmentType.builder(() -> 0)
            .serialize(Codec.intRange(0, CAPACITY)).copyOnDeath()
            .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ACTIVE = DATA.register(
        "essentia_form_active", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL).copyOnDeath().sync(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(WeaverLib.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WeaverLib.ID);
    public static final DeferredHolder<Block, EssentiaRitualTable> TABLE = BLOCKS.register("essentia_ritual_table",
        () -> new EssentiaRitualTable(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD)));
    public static final DeferredHolder<Item, BlockItem> TABLE_ITEM = ITEMS.register("essentia_ritual_table",
        () -> new BlockItem(TABLE.get(), new Item.Properties()));

    // Eight arcane pedestals form the inner ring; four full jars sit at the cardinal points outside it.
    private static final int[][] PEDESTALS = {
        {-2, -2}, {-2, 0}, {-2, 2}, {0, -2}, {0, 2}, {2, -2}, {2, 0}, {2, 2}
    };
    private static final int[][] JARS = {{0, -3}, {3, 0}, {0, 3}, {-3, 0}};
    private static final ConcurrentHashMap<UUID, Long> NEXT_POWER = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> NEXT_NODE_TAP = new ConcurrentHashMap<>();

    private EssentiaInfusion() {}

    public static void register(IEventBus bus) {
        DATA.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(EssentiaInfusion::creativeTab);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::tick);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::logout);
    }

    public static EssentiaAspect aspect(Player player) {
        return EssentiaAspect.fromOrdinal(player.getExistingData(ASPECT).orElse(EssentiaAspect.NONE.ordinal()));
    }

    public static int reserve(Player player) {
        return Math.clamp(player.getExistingData(RESERVE).orElse(0), 0, CAPACITY);
    }

    public static boolean active(Player player) {
        return player.getExistingData(ACTIVE).orElse(false);
    }

    public static boolean hasImbuement(Player player) {
        return aspect(player) != EssentiaAspect.NONE && reserve(player) > 0;
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(TABLE_ITEM.get());
    }

    public static void performRitual(ServerPlayer player, BlockPos center) {
        Level level = player.level();
        if (dev.weaverlib.angel.Angels.rank(player) > 0) {
            level.explode(null, player.getX(), player.getY(), player.getZ(), 14.0F, Level.ExplosionInteraction.BLOCK);
            player.displayClientMessage(Component.translatable("weaverlib.essentia.angel_ritual_failure"), false);
            return;
        }
        for (int[] offset : PEDESTALS) {
            BlockPos pedestalPos = center.offset(offset[0], 0, offset[1]);
            if (!level.hasChunkAt(pedestalPos) || !(level.getBlockState(pedestalPos).getBlock() instanceof BlockPedestal)) {
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_missing_pedestal"), true);
                return;
            }
        }

        List<BlockEntityJar> jars = new ArrayList<>(JAR_COUNT);
        EssentiaAspect chosen = null;
        for (int[] offset : JARS) {
            BlockPos jarPos = center.offset(offset[0], 0, offset[1]);
            if (!level.hasChunkAt(jarPos) || !level.getBlockState(jarPos).is(TTBlocks.JAR_NORMAL.get())
                    || !(level.getBlockEntity(jarPos) instanceof BlockEntityJar jar)
                    || jar.amount() != JAR_COST || jar.aspectKey() == null) {
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_need_full_jars"), true);
                return;
            }
            EssentiaAspect fromJar = aspectFromKey(jar.aspectKey());
            if (fromJar == null) {
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_invalid_aspect"), true);
                return;
            }
            if (chosen != null && chosen != fromJar) {
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_mixed_aspects"), true);
                return;
            }
            chosen = fromJar;
            jars.add(jar);
        }

        if (chosen == null) return;
        Holder<IAspect> holder;
        try {
            ResourceKey<IAspect> key = ResourceKey.create(IAspect.REGISTRY_KEY, chosen.thaumaturgeId());
            holder = level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY).getHolderOrThrow(key);
        } catch (IllegalStateException | IllegalArgumentException missingAspect) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_invalid_aspect"), true);
            return;
        }
        for (BlockEntityJar jar : jars) {
            if (jar.extract(holder, JAR_COST, Direction.UP, true) != JAR_COST) {
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_need_full_jars"), true);
                return;
            }
        }
        int drained = 0;
        for (BlockEntityJar jar : jars) {
            if (jar.extract(holder, JAR_COST, Direction.UP, false) != JAR_COST) {
                for (int i = 0; i < drained; i++) jars.get(i).insert(holder, JAR_COST, Direction.UP, false);
                player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_failed"), true);
                return;
            }
            drained++;
        }

        player.setData(ASPECT, chosen.ordinal());
        player.setData(RESERVE, CAPACITY);
        player.setData(ACTIVE, false);
        NEXT_POWER.remove(player.getUUID());
        dev.weaverlib.spell.EternalSpells.clearWoven(player);
        dev.weaverlib.spell.ChannelSpells.clearWoven(player);
        player.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_complete",
            Component.translatable("weaverlib.essentia.aspect." + chosen.id())), false);
        level.playSound(null, center, net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,
            net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
    }

    private static EssentiaAspect aspectFromKey(ResourceKey<IAspect> key) {
        for (EssentiaAspect aspect : EssentiaAspect.values()) {
            if (aspect != EssentiaAspect.NONE && aspect.thaumaturgeId().equals(key.location())) return aspect;
        }
        return null;
    }

    public static void handle(ServerPlayer player, EssentiaFormAction action) {
        if (action.action() == EssentiaFormAction.TOGGLE) {
            toggle(player);
        } else if (action.action() == EssentiaFormAction.POWER) {
            castPower(player);
        }
    }

    private static void toggle(ServerPlayer player) {
        if (aspect(player) == EssentiaAspect.NONE) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.not_imbued"), true);
            return;
        }
        if (active(player)) {
            player.setData(ACTIVE, false);
            player.displayClientMessage(Component.translatable("weaverlib.essentia.form_off"), true);
            return;
        }
        if (reserve(player) <= 0) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.empty"), true);
            return;
        }
        player.setData(ACTIVE, true);
        player.displayClientMessage(Component.translatable("weaverlib.essentia.form_on",
            Component.translatable("weaverlib.essentia.aspect." + aspect(player).id())), true);
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !active(player)) return;
        long now = player.serverLevel().getGameTime();
        if (now % 20 != 0) return;
        int remaining = reserve(player) - 1;
        if (remaining <= 0) {
            deplete(player);
            return;
        }
        player.setData(RESERVE, remaining);
        switch (aspect(player)) {
            case AER -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, true, false, true));
            }
            case AQUA -> {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 45, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 45, 0, true, false, true));
            }
            case IGNIS -> player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 45, 0, true, false, true));
            case TERRA -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false, true));
            case HERBA -> player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false, true));
            case VICTUS -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 1, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 45, 0, true, false, true));
            }
            case NONE -> player.setData(ACTIVE, false);
        }
    }

    private static void deplete(ServerPlayer player) {
        player.setData(RESERVE, 0);
        player.setData(ACTIVE, false);
        player.setData(ASPECT, EssentiaAspect.NONE.ordinal());
        NEXT_POWER.remove(player.getUUID());
        player.displayClientMessage(Component.translatable("weaverlib.essentia.depleted"), true);
    }

    /** One wand-style node tap: one matching point, or two points of any other aspect. */
    public static void drainNode(ServerPlayer player, BlockPos pos) {
        if (!hasImbuement(player) || !player.getMainHandItem().isEmpty() || reserve(player) >= CAPACITY
                || !player.serverLevel().hasChunkAt(pos)
                || !(player.serverLevel().getBlockEntity(pos) instanceof BlockEntityNode node)) return;
        long now = player.serverLevel().getGameTime();
        if (NEXT_NODE_TAP.getOrDefault(player.getUUID(), 0L) > now) return;
        var hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof net.minecraft.world.phys.BlockHitResult blockHit)
                || !blockHit.getBlockPos().equals(pos)) return;

        EssentiaAspect infused = aspect(player);
        ResourceKey<IAspect> infusedKey = ResourceKey.create(IAspect.REGISTRY_KEY, infused.thaumaturgeId());
        Holder<IAspect> matching = player.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY)
            .getHolderOrThrow(infusedKey);
        if (node.amountOf(matching) > 0 && node.drain(matching, 1)) {
            player.setData(RESERVE, reserve(player) + 1);
            NEXT_NODE_TAP.put(player.getUUID(), now + 5);
            return;
        }
        for (AspectInstance stored : node.getAspects().entries()) {
            if (stored.amount() < 2 || stored.aspect().unwrapKey().map(ResourceKey::location)
                    .filter(infusedKey.location()::equals).isPresent()) continue;
            if (node.drain(stored.aspect(), 2)) {
                player.setData(RESERVE, reserve(player) + 1);
                NEXT_NODE_TAP.put(player.getUUID(), now + 5);
                return;
            }
        }
    }

    private static void castPower(ServerPlayer player) {
        EssentiaAspect aspect = aspect(player);
        if (aspect == EssentiaAspect.NONE || !active(player)) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.form_required"), true);
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (NEXT_POWER.getOrDefault(player.getUUID(), 0L) > now) return;
        int cost = aspect == EssentiaAspect.VICTUS ? 80 : 50;
        if (reserve(player) < cost) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.not_enough"), true);
            return;
        }
        player.setData(RESERVE, reserve(player) - cost);
        NEXT_POWER.put(player.getUUID(), now + POWER_COOLDOWN);
        switch (aspect) {
            case AER -> airBurst(player);
            case AQUA -> waterBurst(player);
            case IGNIS -> fireBurst(player);
            case TERRA -> earthBurst(player);
            case HERBA -> lifeBloom(player);
            case VICTUS -> vitalPulse(player);
            case NONE -> { return; }
        }
        if (reserve(player) <= 0) deplete(player);
    }

    private static void airBurst(ServerPlayer player) {
        Vec3 velocity = player.getLookAngle().scale(1.2).add(0, 0.55, 0);
        player.setDeltaMovement(player.getDeltaMovement().add(velocity));
        player.hurtMarked = true;
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ELYTRA_FLYING,
            net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    private static void waterBurst(ServerPlayer player) {
        for (LivingEntity target : targetsAhead(player, 9, 1.7)) {
            target.clearFire();
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
            Vec3 push = target.position().subtract(player.position()).normalize().scale(0.9);
            target.push(push.x, 0.25, push.z);
            target.hurtMarked = true;
        }
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_SPLASH,
            net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private static void fireBurst(ServerPlayer player) {
        List<LivingEntity> targets = targetsAhead(player, 10, 1.4);
        for (LivingEntity target : targets) {
            target.igniteForSeconds(5);
            target.hurt(player.damageSources().playerAttack(player), 4.0F);
        }
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.BLAZE_SHOOT,
            net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    private static void earthBurst(ServerPlayer player) {
        for (LivingEntity target : player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(4.0), entity -> entity != player && entity.isAlive())) {
            target.hurt(player.damageSources().playerAttack(player), 5.0F);
            Vec3 push = target.position().subtract(player.position()).normalize().scale(1.1);
            target.push(push.x, 0.55, push.z);
            target.hurtMarked = true;
        }
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),
            net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 0.65F);
    }

    private static void lifeBloom(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(6.0);
        for (LivingEntity target : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && !entity.isInvertedHealAndHarm())) {
            target.heal(target == player ? 6.0F : 3.0F);
            target.removeEffect(MobEffects.POISON);
        }
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
            net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, 1.2F);
    }

    private static void vitalPulse(ServerPlayer player) {
        for (LivingEntity target : player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(7.0), LivingEntity::isAlive)) {
            if (target.isInvertedHealAndHarm()) target.hurt(player.damageSources().magic(), 5.0F);
            else target.heal(target == player ? 8.0F : 5.0F);
        }
        player.serverLevel().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.TOTEM_USE,
            net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.5F);
    }

    private static List<LivingEntity> targetsAhead(ServerPlayer player, double range, double inflate) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(inflate);
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, box, target -> {
            if (target == player || !target.isAlive()) return false;
            Vec3 offset = target.getBoundingBox().getCenter().subtract(eye);
            return offset.length() <= range && offset.normalize().dot(look) > 0.82;
        });
    }

    private static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        NEXT_POWER.remove(event.getEntity().getUUID());
        NEXT_NODE_TAP.remove(event.getEntity().getUUID());
    }
}
