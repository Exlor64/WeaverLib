package dev.weaverlib.essentia;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import com.leclowndu93150.thaumaturge.content.essentia.jar.BlockEntityJar;
import com.leclowndu93150.thaumaturge.content.infusion.BlockPedestal;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.serialization.Codec;
import dev.weaverlib.WeaverLib;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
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
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Server-authoritative primal-aspect infusion, ritual consumption, forms and powers. */
public final class EssentiaInfusion {
    public static final int STARTING_RESERVE = 100;
    public static final int MAX_RESERVE_CAPACITY = 100_000;
    public static final int CAPACITY_PER_LEVEL = 100;
    public static final int MAX_LEVEL = MAX_RESERVE_CAPACITY / CAPACITY_PER_LEVEL;
    /** Kept as the initial HUD scale for source compatibility; live HUDs should use maxReserve(player). */
    public static final int CAPACITY = STARTING_RESERVE;
    private static final int RITUAL_ESSENTIA_COST = 4000;
    private static final int JAR_COST = AbstractBlockEntityJar.CAPACITY;
    private static final int JAR_COUNT = RITUAL_ESSENTIA_COST / JAR_COST;
    private static final int POWER_COOLDOWN = 60;
    private static final int AER_ACTION_COST = 10;
    private static final int AER_JUMP_COST = 5;
    private static final int ESSENTIA_PER_CAPACITY = 10;

    private static final DeferredRegister<AttachmentType<?>> DATA =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> ASPECT = DATA.register(
        "essentia_aspect", () -> AttachmentType.builder(() -> EssentiaAspect.NONE.ordinal())
            .serialize(Codec.intRange(0, EssentiaAspect.values().length - 1)).copyOnDeath()
            .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> RESERVE = DATA.register(
        "essentia_reserve", () -> AttachmentType.builder(() -> 0)
            .serialize(Codec.intRange(0, MAX_RESERVE_CAPACITY)).copyOnDeath()
            .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MAX_RESERVE = DATA.register(
        "essentia_max_reserve", () -> AttachmentType.builder(() -> STARTING_RESERVE)
            .serialize(Codec.intRange(STARTING_RESERVE, MAX_RESERVE_CAPACITY)).copyOnDeath()
            .sync(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> NODE_NURTURING = DATA.register(
        "essentia_node_nurturing", () -> AttachmentType.builder(() -> 0)
            .serialize(Codec.intRange(0, ESSENTIA_PER_CAPACITY - 1)).copyOnDeath()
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

    // Eight arcane pedestals form the inner ring; sixteen full jars supply 4,000 matching essentia.
    private static final int[][] PEDESTALS = {
        {-2, -2}, {-2, 0}, {-2, 2}, {0, -2}, {0, 2}, {2, -2}, {2, 0}, {2, 2}
    };
    private static final int[][] JARS = {
        {0, -4}, {2, -4}, {4, -2}, {4, 0}, {4, 2}, {2, 4}, {0, 4}, {-2, 4},
        {-4, 2}, {-4, 0}, {-4, -2}, {-2, -4}, {4, -4}, {4, 4}, {-4, 4}, {-4, -4}
    };
    private static final ConcurrentHashMap<UUID, Long> NEXT_POWER = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> NEXT_NODE_TAP = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> NEXT_AER_JUMP = new ConcurrentHashMap<>();

    private EssentiaInfusion() {}

    public static void register(IEventBus bus) {
        DATA.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(EssentiaInfusion::creativeTab);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::tick);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::jump);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::logout);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::registerCommands);
    }

    public static EssentiaAspect aspect(Player player) {
        return EssentiaAspect.fromOrdinal(player.getExistingData(ASPECT).orElse(EssentiaAspect.NONE.ordinal()));
    }

    public static int reserve(Player player) {
        return Math.clamp(player.getExistingData(RESERVE).orElse(0), 0, maxReserve(player));
    }

    public static int maxReserve(Player player) {
        if (aspect(player) == EssentiaAspect.NONE) return 0;
        // Save-compatible default for players imbued before this capacity attachment existed.
        return Math.clamp(player.getExistingData(MAX_RESERVE).orElse(STARTING_RESERVE),
            STARTING_RESERVE, MAX_RESERVE_CAPACITY);
    }

    /** Levels are derived from capacity: level 1 is 100 reserve, and every level adds 100. */
    public static int level(Player player) {
        if (aspect(player) == EssentiaAspect.NONE) return 0;
        return Math.clamp(maxReserve(player) / CAPACITY_PER_LEVEL, 1, MAX_LEVEL);
    }

    public static void setImbuement(ServerPlayer player, EssentiaAspect chosen, int level) {
        int capacity = capacityForLevel(level);
        player.setData(ASPECT, chosen.ordinal());
        player.setData(MAX_RESERVE, capacity);
        player.setData(RESERVE, capacity);
        player.setData(NODE_NURTURING, 0);
        player.setData(ACTIVE, false);
        clearWeaving(player);
    }

    public static boolean setAspect(ServerPlayer player, EssentiaAspect chosen) {
        if (dev.weaverlib.angel.Angels.rank(player) > 0) return false;
        int currentLevel = level(player);
        int currentReserve = reserve(player);
        int capacity = currentLevel == 0 ? STARTING_RESERVE : maxReserve(player);
        player.setData(ASPECT, chosen.ordinal());
        player.setData(MAX_RESERVE, capacity);
        player.setData(RESERVE, currentLevel == 0 ? capacity : Math.min(currentReserve, capacity));
        player.setData(NODE_NURTURING, 0);
        player.setData(ACTIVE, false);
        clearWeaving(player);
        return true;
    }

    public static boolean setLevel(ServerPlayer player, int level) {
        if (aspect(player) == EssentiaAspect.NONE || dev.weaverlib.angel.Angels.rank(player) > 0) return false;
        int capacity = capacityForLevel(level);
        player.setData(MAX_RESERVE, capacity);
        player.setData(RESERVE, Math.min(reserve(player), capacity));
        player.setData(NODE_NURTURING, 0);
        return true;
    }

    private static int capacityForLevel(int level) {
        if (level < 1 || level > MAX_LEVEL) throw new IllegalArgumentException("Invalid imbuement level");
        return level * CAPACITY_PER_LEVEL;
    }

    private static void clearWeaving(ServerPlayer player) {
        NEXT_POWER.remove(player.getUUID());
        dev.weaverlib.spell.EternalSpells.clearWoven(player);
        dev.weaverlib.spell.ChannelSpells.clearWoven(player);
    }

    public static int nodeNurturingProgress(Player player) {
        return player.getExistingData(NODE_NURTURING).orElse(0);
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

    private static void registerCommands(RegisterCommandsEvent event) {
        var aspectArgument = Commands.argument("aspect", StringArgumentType.word())
            .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                List.of("aer", "aqua", "ignis", "terra", "herba", "victus"), builder));
        event.getDispatcher().register(Commands.literal("weaverimbued")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("set")
                .then(Commands.argument("player", EntityArgument.player())
                    .then(Commands.argument("aspect", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                            List.of("aer", "aqua", "ignis", "terra", "herba", "victus"), builder))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, MAX_LEVEL))
                            .executes(context -> commandSet(context.getSource(),
                                EntityArgument.getPlayer(context, "player"),
                                StringArgumentType.getString(context, "aspect"),
                                IntegerArgumentType.getInteger(context, "level")))))))
            .then(Commands.literal("type")
                .then(Commands.argument("player", EntityArgument.player())
                    .then(aspectArgument
                        .executes(context -> commandType(context.getSource(),
                            EntityArgument.getPlayer(context, "player"),
                            StringArgumentType.getString(context, "aspect"))))))
            .then(Commands.literal("level")
                .then(Commands.argument("player", EntityArgument.player())
                    .then(Commands.argument("level", IntegerArgumentType.integer(1, MAX_LEVEL))
                        .executes(context -> commandLevel(context.getSource(),
                            EntityArgument.getPlayer(context, "player"),
                            IntegerArgumentType.getInteger(context, "level"))))))
            .then(Commands.literal("info")
                .then(Commands.argument("player", EntityArgument.player())
                    .executes(context -> commandInfo(context.getSource(),
                        EntityArgument.getPlayer(context, "player")))))
            .then(Commands.literal("clear")
                .then(Commands.argument("player", EntityArgument.player())
                    .executes(context -> commandClear(context.getSource(),
                        EntityArgument.getPlayer(context, "player"))))));
    }

    private static EssentiaAspect commandAspect(String value) {
        for (EssentiaAspect aspect : EssentiaAspect.values()) {
            if (aspect != EssentiaAspect.NONE && aspect.id().equalsIgnoreCase(value)) return aspect;
        }
        return null;
    }

    private static int commandSet(net.minecraft.commands.CommandSourceStack source, ServerPlayer player,
                                  String aspectName, int level) {
        EssentiaAspect chosen = commandAspect(aspectName);
        if (chosen == null) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_invalid_aspect"));
            return 0;
        }
        if (dev.weaverlib.angel.Angels.rank(player) > 0) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_angel"));
            return 0;
        }
        setImbuement(player, chosen, level);
        source.sendSuccess(() -> Component.translatable("weaverlib.essentia.command_set",
            player.getDisplayName(), Component.translatable("weaverlib.essentia.aspect." + chosen.id()), level), false);
        return 1;
    }

    private static int commandType(net.minecraft.commands.CommandSourceStack source, ServerPlayer player,
                                   String aspectName) {
        EssentiaAspect chosen = commandAspect(aspectName);
        if (chosen == null) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_invalid_aspect"));
            return 0;
        }
        if (!setAspect(player, chosen)) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_angel"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("weaverlib.essentia.command_type",
            player.getDisplayName(), Component.translatable("weaverlib.essentia.aspect." + chosen.id()), level(player)), false);
        return 1;
    }

    private static int commandLevel(net.minecraft.commands.CommandSourceStack source, ServerPlayer player, int level) {
        if (aspect(player) == EssentiaAspect.NONE) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_not_imbued", player.getDisplayName()));
            return 0;
        }
        if (!setLevel(player, level)) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_angel"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("weaverlib.essentia.command_level",
            player.getDisplayName(), level, reserve(player), maxReserve(player)), false);
        return 1;
    }

    private static int commandInfo(net.minecraft.commands.CommandSourceStack source, ServerPlayer player) {
        EssentiaAspect aspect = aspect(player);
        if (aspect == EssentiaAspect.NONE) {
            source.sendFailure(Component.translatable("weaverlib.essentia.command_not_imbued", player.getDisplayName()));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("weaverlib.essentia.command_info",
            player.getDisplayName(), Component.translatable("weaverlib.essentia.aspect." + aspect.id()),
            level(player), reserve(player), maxReserve(player)), false);
        return 1;
    }

    private static int commandClear(net.minecraft.commands.CommandSourceStack source, ServerPlayer player) {
        player.setData(ASPECT, EssentiaAspect.NONE.ordinal());
        player.setData(RESERVE, 0);
        player.setData(MAX_RESERVE, STARTING_RESERVE);
        player.setData(NODE_NURTURING, 0);
        player.setData(ACTIVE, false);
        clearWeaving(player);
        source.sendSuccess(() -> Component.translatable("weaverlib.essentia.command_clear", player.getDisplayName()), false);
        return 1;
    }

    public static ServerPlayer sleeperAt(Level level, BlockPos center) {
        AABB area = new AABB(center).inflate(1.5, 1.5, 1.5);
        return level.getEntitiesOfClass(ServerPlayer.class, area, player -> player.isSleeping()
            && player.getSleepingPos().map(center::equals).orElse(false)).stream().findFirst().orElse(null);
    }

    public static void performRitual(ServerPlayer activator, ServerPlayer target, BlockPos center) {
        if (activator == target || target.level() != activator.level() || !target.isSleeping()
                || target.getSleepingPos().filter(center::equals).isEmpty()) return;
        Level level = target.level();
        if (dev.weaverlib.angel.Angels.rank(target) > 0) {
            target.stopSleeping();
            level.explode(null, target.getX(), target.getY(), target.getZ(), 14.0F, Level.ExplosionInteraction.BLOCK);
            target.displayClientMessage(Component.translatable("weaverlib.essentia.angel_ritual_failure"), false);
            return;
        }
        if (hasImbuement(target)) {
            target.displayClientMessage(Component.translatable("weaverlib.essentia.already_imbued"), true);
            return;
        }
        for (int[] offset : PEDESTALS) {
            BlockPos pedestalPos = center.offset(offset[0], 0, offset[1]);
            if (!level.hasChunkAt(pedestalPos) || !(level.getBlockState(pedestalPos).getBlock() instanceof BlockPedestal)) {
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_missing_pedestal"), true);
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
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_need_full_jars"), true);
                return;
            }
            EssentiaAspect fromJar = aspectFromKey(jar.aspectKey());
            if (fromJar == null) {
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_invalid_aspect"), true);
                return;
            }
            if (chosen != null && chosen != fromJar) {
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_mixed_aspects"), true);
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
            activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_invalid_aspect"), true);
            return;
        }
        for (BlockEntityJar jar : jars) {
            if (jar.extract(holder, JAR_COST, Direction.UP, true) != JAR_COST) {
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_need_full_jars"), true);
                return;
            }
        }
        int drained = 0;
        for (BlockEntityJar jar : jars) {
            if (jar.extract(holder, JAR_COST, Direction.UP, false) != JAR_COST) {
                for (int i = 0; i < drained; i++) jars.get(i).insert(holder, JAR_COST, Direction.UP, false);
                activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_failed"), true);
                return;
            }
            drained++;
        }

        target.setData(ASPECT, chosen.ordinal());
        target.setData(MAX_RESERVE, STARTING_RESERVE);
        target.setData(RESERVE, STARTING_RESERVE);
        target.setData(NODE_NURTURING, 0);
        target.setData(ACTIVE, false);
        NEXT_POWER.remove(target.getUUID());
        dev.weaverlib.spell.EternalSpells.clearWoven(target);
        dev.weaverlib.spell.ChannelSpells.clearWoven(target);
        target.stopSleeping();
        target.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_complete",
            Component.translatable("weaverlib.essentia.aspect." + chosen.id())), false);
        activator.displayClientMessage(Component.translatable("weaverlib.essentia.ritual_assisted",
            target.getDisplayName(), Component.translatable("weaverlib.essentia.aspect." + chosen.id())), false);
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
        } else {
            castAerAction(player, action.action());
        }
    }

    private static void castAerAction(ServerPlayer player, int action) {
        if (aspect(player) != EssentiaAspect.AER || !active(player) || !player.getMainHandItem().isEmpty()) return;
        double strength = powerMultiplier(player);
        if (action == EssentiaFormAction.AER_JUMP) {
            long now = player.serverLevel().getGameTime();
            if (player.onGround() || player.onClimbable() || NEXT_AER_JUMP.getOrDefault(player.getUUID(), 0L) > now) return;
            if (!spend(player, AER_JUMP_COST)) return;
            NEXT_AER_JUMP.put(player.getUUID(), now + 2);
            Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
            Vec3 velocity = player.getDeltaMovement();
            player.setDeltaMovement(velocity.x + look.x * 0.18 * strength,
                Math.max(0.62 * strength, velocity.y), velocity.z + look.z * 0.18 * strength);
            player.hurtMarked = true;
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_SMALL,
                player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
            return;
        }
        if (action < EssentiaFormAction.AER_BLOCK_BURST || action > EssentiaFormAction.AER_REPULSE
                || NEXT_POWER.getOrDefault(player.getUUID(), 0L) > player.serverLevel().getGameTime()) return;
        if (action == EssentiaFormAction.AER_BLOCK_BURST) {
            var hit = player.pick(player.blockInteractionRange(), 1.0F, false);
            if (!(hit instanceof net.minecraft.world.phys.BlockHitResult blockHit)
                    || blockHit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        }
        if (!spend(player, AER_ACTION_COST)) return;
        NEXT_POWER.put(player.getUUID(), player.serverLevel().getGameTime() + 10);
        switch (action) {
            case EssentiaFormAction.AER_BLOCK_BURST -> aerBlockBurst(player);
            case EssentiaFormAction.AER_AIR_PUSH -> aerAirPush(player);
            case EssentiaFormAction.AER_WIND_BLADE -> aerWindBlade(player);
            case EssentiaFormAction.AER_REPULSE -> aerRepulse(player);
            default -> { }
        }
    }

    private static boolean spend(ServerPlayer player, int amount) {
        if (reserve(player) < amount) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.not_enough"), true);
            return false;
        }
        player.setData(RESERVE, reserve(player) - amount);
        if (reserve(player) == 0) deplete(player);
        return true;
    }

    /** Capacity growth also strengthens the imbued's elemental powers, up to three times their base strength. */
    private static double powerMultiplier(Player player) {
        return 1.0 + Math.min(2.0, Math.max(0, maxReserve(player) - STARTING_RESERVE) / 900.0);
    }

    private static void aerBlockBurst(ServerPlayer player) {
        var hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        Vec3 center = hit.getLocation();
        double strength = powerMultiplier(player);
        for (Entity entity : player.serverLevel().getEntities(player,
                AABB.ofSize(center, 7 * strength, 7 * strength, 7 * strength), Entity::isPushable)) {
            Vec3 away = entity.position().subtract(center);
            double distance = Math.max(0.5, away.length());
            Vec3 impulse = away.normalize().scale(Math.max(0.15, (3.2 * strength - distance) * 0.55))
                .add(0, 0.28 * strength, 0);
            entity.setDeltaMovement(entity.getDeltaMovement().add(impulse));
            entity.hasImpulse = true;
            if (entity instanceof LivingEntity living) living.hurtMarked = true;
        }
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_LARGE,
            center.x, center.y, center.z, 1, 0, 0, 0, 0);
        player.serverLevel().playSound(null, BlockPos.containing(center),
            net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.7F);
    }

    private static void aerAirPush(ServerPlayer player) {
        Vec3 look = player.getLookAngle().normalize();
        double strength = powerMultiplier(player);
        for (LivingEntity target : targetsAhead(player, 12 * strength, 1.8 * strength)) {
            target.push(look.x * 1.6 * strength, 0.22 * strength, look.z * 1.6 * strength);
            target.hurtMarked = true;
        }
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
            player.getX() + look.x, player.getEyeY() - 0.2, player.getZ() + look.z, 10, 0.25, 0.2, 0.25, 0.02);
    }

    private static void aerWindBlade(ServerPlayer player) {
        double strength = powerMultiplier(player);
        for (LivingEntity target : targetsAhead(player, 18 * strength, 1.0 * strength)) {
            // A single hit calculated against half armor avoids hurt-time suppressing a second damage event.
            float toughness = (float) target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
            float adjustedDamage = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(
                target, (float)(8.0 * strength), player.damageSources().magic(), target.getArmorValue() * 0.5F, toughness);
            target.hurt(player.damageSources().magic(), adjustedDamage);
            Vec3 look = player.getLookAngle().normalize();
            target.push(look.x * 0.85 * strength, 0.12 * strength, look.z * 0.85 * strength);
            target.hurtMarked = true;
        }
        Vec3 look = player.getLookAngle().normalize();
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
            player.getX() + look.x * 2, player.getEyeY(), player.getZ() + look.z * 2,
            16, 0.18, 0.18, 0.18, 0.03);
    }

    private static void aerRepulse(ServerPlayer player) {
        double strength = powerMultiplier(player);
        AABB area = player.getBoundingBox().inflate(6.0 * strength);
        for (Entity entity : player.serverLevel().getEntities(player, area, Entity::isPushable)) {
            Vec3 away = entity.position().subtract(player.position());
            double distance = Math.max(0.5, away.length());
            double impulseStrength = Math.max(0.25, 1.8 * strength * (1.0 - distance / (8.0 * strength)));
            Vec3 impulse = away.normalize().scale(impulseStrength).add(0, 0.35 * strength, 0);
            entity.setDeltaMovement(entity.getDeltaMovement().add(impulse));
            entity.hasImpulse = true;
            if (entity instanceof LivingEntity living) living.hurtMarked = true;
        }
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_SMALL,
            player.getX(), player.getY() + 0.5, player.getZ(), 8, 2.5, 0.5, 2.5, 0.1);
    }

    private static void jump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isSprinting()
                || aspect(player) != EssentiaAspect.AER || !active(player) || !player.getMainHandItem().isEmpty()
                || reserve(player) < AER_JUMP_COST) return;
        if (!spend(player, AER_JUMP_COST)) return;
        Vec3 forward = player.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 velocity = player.getDeltaMovement();
        double strength = powerMultiplier(player);
        player.setDeltaMovement(velocity.add(forward.scale(0.75 * strength)).add(0, 0.12 * strength, 0));
        player.hurtMarked = true;
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
            player.getX() - forward.x * 0.45, player.getY() + 0.15, player.getZ() - forward.z * 0.45,
            8, 0.35, 0.15, 0.35, 0.04);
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
        player.setData(MAX_RESERVE, STARTING_RESERVE);
        player.setData(NODE_NURTURING, 0);
        NEXT_POWER.remove(player.getUUID());
        NEXT_AER_JUMP.remove(player.getUUID());
        player.displayClientMessage(Component.translatable("weaverlib.essentia.depleted"), true);
    }

    /** Normal taps recharge reserve; sneaking taps feed the inner node and grow its capacity. */
    public static void drainNode(ServerPlayer player, BlockPos pos, boolean nurture) {
        if (!hasImbuement(player) || !player.getMainHandItem().isEmpty()
                || nurture && maxReserve(player) >= MAX_RESERVE_CAPACITY
                || !nurture && reserve(player) >= maxReserve(player)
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
            receiveNodeEssentia(player, nurture);
            NEXT_NODE_TAP.put(player.getUUID(), now + 5);
            return;
        }
        for (AspectInstance stored : node.getAspects().entries()) {
            if (stored.amount() < 2 || stored.aspect().unwrapKey().map(ResourceKey::location)
                    .filter(infusedKey.location()::equals).isPresent()) continue;
            if (node.drain(stored.aspect(), 2)) {
                receiveNodeEssentia(player, nurture);
                NEXT_NODE_TAP.put(player.getUUID(), now + 5);
                return;
            }
        }
    }

    private static void receiveNodeEssentia(ServerPlayer player, boolean nurture) {
        if (!nurture) {
            player.setData(RESERVE, Math.min(maxReserve(player), reserve(player) + 1));
            return;
        }
        int progress = player.getExistingData(NODE_NURTURING).orElse(0) + 1;
        if (progress >= ESSENTIA_PER_CAPACITY) {
            int newCapacity = Math.min(MAX_RESERVE_CAPACITY, maxReserve(player) + 1);
            player.setData(MAX_RESERVE, newCapacity);
            player.setData(NODE_NURTURING, 0);
            player.displayClientMessage(Component.translatable("weaverlib.essentia.node_grown", newCapacity), true);
        } else {
            player.setData(NODE_NURTURING, progress);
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
        double strength = powerMultiplier(player);
        Vec3 velocity = player.getLookAngle().scale(1.2 * strength).add(0, 0.55 * strength, 0);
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
        NEXT_AER_JUMP.remove(event.getEntity().getUUID());
    }
}
