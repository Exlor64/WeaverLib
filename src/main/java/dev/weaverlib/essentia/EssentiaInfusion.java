package dev.weaverlib.essentia;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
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
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Server-authoritative primal-aspect infusion, ritual consumption, and direct powers. */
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
    private static final int AER_WIND_BASE_SIZE_CHARGE_TICKS = 40;
    private static final int AER_JUMP_COST = 5;
    private static final int AER_GLIDE_COST_INTERVAL = 20;
    private static final int AER_SHIELD_DRAIN_INTERVAL = 20;
    private static final int AER_FLIGHT_DRAIN_INTERVAL = 20;
    private static final int AER_FLIGHT_COST_PER_SECOND = 4;
    private static final int AER_VACUUM_DURATION = 60;
    private static final int ESSENTIA_PER_CAPACITY = 10;
    private static final int REGEN_PROGRESS_SCALE = 1_000_000;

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
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> ABILITIES_ENABLED = DATA.register(
        "essentia_abilities_enabled", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL).copyOnDeath().sync(net.minecraft.network.codec.ByteBufCodecs.BOOL).build());
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> NATURAL_REGEN_PROGRESS = DATA.register(
        "essentia_natural_regen_progress", () -> AttachmentType.builder(() -> 0)
            .serialize(Codec.intRange(0, REGEN_PROGRESS_SCALE - 1)).copyOnDeath().build());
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
    private static final ConcurrentHashMap<UUID, Long> AER_WIND_CHARGE_START = new ConcurrentHashMap<>();
    private static final List<WindSlash> WIND_SLASHES = new ArrayList<>();
    private static final List<GustWave> GUST_WAVES = new ArrayList<>();
    private static final List<VacuumField> VACUUM_FIELDS = new ArrayList<>();
    private static final ConcurrentHashMap<UUID, GlideState> AER_GLIDES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, AerShield> AER_SHIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, AerFlight> AER_FLIGHTS = new ConcurrentHashMap<>();

    private EssentiaInfusion() {}

    public static void register(IEventBus bus) {
        DATA.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(EssentiaInfusion::creativeTab);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::jump);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::stopGlideAfterDamage);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::absorbAerShieldDamage);
        NeoForge.EVENT_BUS.addListener(EssentiaInfusion::serverTick);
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

    public static boolean abilitiesEnabled(Player player) {
        return player.getExistingData(ABILITIES_ENABLED).orElse(false);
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
        player.setData(NATURAL_REGEN_PROGRESS, 0);
        player.setData(ABILITIES_ENABLED, false);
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
        player.setData(NATURAL_REGEN_PROGRESS, 0);
        player.setData(ABILITIES_ENABLED, false);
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
        player.setData(NATURAL_REGEN_PROGRESS, 0);
        player.setData(ABILITIES_ENABLED, false);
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
        target.setData(NATURAL_REGEN_PROGRESS, 0);
        target.setData(ABILITIES_ENABLED, false);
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

    public static void handle(ServerPlayer player, EssentiaAction action) {
        if (action.action() == EssentiaAction.AER_FLIGHT_TOGGLE) {
            toggleAerFlight(player);
        } else if (action.action() == EssentiaAction.AER_SHIELD_START) {
            startAerShield(player);
        } else if (action.action() == EssentiaAction.AER_SHIELD_STOP) {
            stopAerShield(player);
        } else if (action.action() == EssentiaAction.AER_GLIDE_START) {
            startAerGlide(player);
        } else if (action.action() == EssentiaAction.AER_GLIDE_STOP) {
            stopAerGlide(player);
        } else if (action.action() == EssentiaAction.AER_WIND_CHARGE_START) {
            startWindCharge(player);
        } else if (action.action() == EssentiaAction.AER_WIND_CHARGE_RELEASE) {
            releaseWindCharge(player);
        } else if (action.action() == EssentiaAction.TOGGLE) {
            toggleAbilities(player);
        } else if (action.action() == EssentiaAction.POWER) {
            castPower(player);
        } else {
            castAerAction(player, action.action());
        }
    }

    private static void startWindCharge(ServerPlayer player) {
        if (abilitiesEnabled(player) && aspect(player) == EssentiaAspect.AER
                && player.getMainHandItem().isEmpty()) {
            AER_WIND_CHARGE_START.put(player.getUUID(), player.serverLevel().getGameTime());
        }
    }

    private static void releaseWindCharge(ServerPlayer player) {
        Long started = AER_WIND_CHARGE_START.remove(player.getUUID());
        if (started == null || !abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty()
                || NEXT_POWER.getOrDefault(player.getUUID(), 0L) > player.serverLevel().getGameTime()) return;
        long elapsed = Math.max(0, player.serverLevel().getGameTime() - started);
        double strength = powerMultiplier(player);
        int capacity = maxReserve(player);
        if (!spend(player, AER_ACTION_COST)) return;
        NEXT_POWER.put(player.getUUID(), player.serverLevel().getGameTime() + 10);
        launchWindSlash(player, elapsed, strength, capacity);
    }

    private static void launchWindSlash(ServerPlayer player, long chargeTicks, double strength, int capacity) {
        long extraHundreds = Math.max(0, capacity - STARTING_RESERVE) / 100L;
        long sizeChargeTicks = AER_WIND_BASE_SIZE_CHARGE_TICKS + extraHundreds * 20L;
        double sizeCharge = Math.min(1.0, chargeTicks / (double) sizeChargeTicks);
        // Visual size plateaus, while damage keeps increasing logarithmically with hold time.
        // This has no charge ceiling but avoids damage and hitbox growth exploding linearly.
        double damageCharge = Math.log1p(chargeTicks / (double) AER_WIND_BASE_SIZE_CHARGE_TICKS)
            / Math.log(2.0);
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 reference = Math.abs(direction.y) > 0.92 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side = direction.cross(reference).normalize();
        Vec3 up = side.cross(direction).normalize();
        double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
        Vec3 slashAxis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle))).normalize();
        double width = (1.4 + sizeCharge * 3.6) * strength;
        float damage = (float) ((5.0 + damageCharge * 11.0) * strength);
        Vec3 start = player.getEyePosition().add(direction.scale(0.8));
        WIND_SLASHES.add(new WindSlash(player.getUUID(), player.serverLevel(), start, direction,
            slashAxis, width, damage, 0, 14.0 * strength));
    }

    private static void launchGust(ServerPlayer player, double strength) {
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 reference = Math.abs(direction.y) > 0.92 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side = direction.cross(reference).normalize();
        Vec3 up = side.cross(direction).normalize();
        Vec3 origin = player.getEyePosition().add(direction.scale(0.35));
        GUST_WAVES.add(new GustWave(player.getUUID(), player.serverLevel(), origin, direction, side, up,
            10.0 * strength, strength, 0, player.getRandom().nextDouble() * Math.PI * 2.0,
            new java.util.HashSet<>()));
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_LARGE,
            origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);
        player.serverLevel().playSound(null, player.blockPosition(),
            net.minecraft.sounds.SoundEvents.BREEZE_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS,
            0.8F, 1.0F + player.getRandom().nextFloat() * 0.2F);
    }

    private static void serverTick(ServerTickEvent.Post event) {
        tickNaturalEssentiaRegen(event);
        tickAerGlides(event);
        tickAerShields(event);
        tickAerFlights(event);
        tickGustWaves(event);
        tickVacuumFields(event);
        var iterator = WIND_SLASHES.iterator();
        while (iterator.hasNext()) {
            WindSlash slash = iterator.next();
            ServerPlayer owner = event.getServer().getPlayerList().getPlayer(slash.owner);
            if (owner == null || owner.serverLevel() != slash.level || slash.traveled >= slash.maxDistance) {
                iterator.remove();
                continue;
            }
            Vec3 next = slash.position.add(slash.direction.scale(1.25));
            var obstruction = slash.level.clip(new net.minecraft.world.level.ClipContext(slash.position, next,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, owner));
            if (obstruction.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                slash.position = obstruction.getLocation();
                emitWindSlash(slash);
                iterator.remove();
                continue;
            }
            slash.position = next;
            slash.traveled += 1.25;
            AABB scan = AABB.ofSize(slash.position, slash.width + 1.5, slash.width + 1.5, slash.width + 1.5);
            for (LivingEntity target : slash.level.getEntitiesOfClass(LivingEntity.class, scan,
                    entity -> entity != owner && entity.isAlive() && !slash.hit.contains(entity.getUUID()))) {
                Vec3 offset = target.getBoundingBox().getCenter().subtract(slash.position);
                double across = Math.abs(offset.dot(slash.axis));
                Vec3 normal = slash.direction.cross(slash.axis).normalize();
                double vertical = Math.abs(offset.dot(normal));
                if (across <= slash.width * 0.5 + target.getBbWidth() * 0.5 && vertical <= 1.1
                        && Math.abs(offset.dot(slash.direction)) <= 1.4 + target.getBbWidth() * 0.5) {
                    target.hurt(owner.damageSources().magic(), slash.damage);
                    Vec3 push = slash.direction.scale(0.75).add(0, 0.08, 0);
                    target.push(push.x, push.y, push.z);
                    target.hurtMarked = true;
                    slash.hit.add(target.getUUID());
                }
            }
            emitWindSlash(slash);
        }
    }

    private static void toggleAerFlight(ServerPlayer player) {
        if (AER_FLIGHTS.containsKey(player.getUUID())) {
            stopAerFlight(player);
            return;
        }
        if (!abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty() || reserve(player) <= 0) return;
        stopAerGlide(player);
        stopAerShield(player);
        var abilities = player.getAbilities();
        float baseSpeed = abilities.getFlyingSpeed();
        int extraHundreds = Math.max(0, maxReserve(player) - STARTING_RESERVE) / 100;
        float flightSpeed = baseSpeed * (1.0F + 0.10F * extraHundreds);
        long now = player.serverLevel().getGameTime();
        AER_FLIGHTS.put(player.getUUID(), new AerFlight(abilities.mayfly, abilities.flying,
            baseSpeed, flightSpeed, now + AER_FLIGHT_DRAIN_INTERVAL));
        abilities.mayfly = true;
        abilities.flying = true;
        abilities.setFlyingSpeed(flightSpeed);
        player.onUpdateAbilities();
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_LARGE,
            player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
        player.serverLevel().playSound(null, player.blockPosition(),
            net.minecraft.sounds.SoundEvents.BREEZE_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS,
            0.9F, 1.25F);
    }

    private static void stopAerFlight(ServerPlayer player) {
        AerFlight flight = AER_FLIGHTS.remove(player.getUUID());
        if (flight == null) return;
        var abilities = player.getAbilities();
        abilities.mayfly = flight.previousMayfly;
        abilities.flying = flight.previousFlying;
        abilities.setFlyingSpeed(flight.previousFlyingSpeed);
        player.onUpdateAbilities();
    }

    private static void tickAerFlights(ServerTickEvent.Post event) {
        for (var entry : AER_FLIGHTS.entrySet()) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            AerFlight flight = entry.getValue();
            if (player == null) continue;
            if (!player.isAlive() || !abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                    || !player.getMainHandItem().isEmpty()) {
                stopAerFlight(player);
                continue;
            }
            long now = player.serverLevel().getGameTime();
            if (now >= flight.nextEssentiaCost) {
                if (!spend(player, AER_FLIGHT_COST_PER_SECOND) || !abilitiesEnabled(player)
                        || aspect(player) != EssentiaAspect.AER) {
                    stopAerFlight(player);
                    continue;
                }
                flight.nextEssentiaCost = now + AER_FLIGHT_DRAIN_INTERVAL;
            }
            int extraHundreds = Math.max(0, maxReserve(player) - STARTING_RESERVE) / 100;
            flight.flightSpeed = flight.previousFlyingSpeed * (1.0F + 0.10F * extraHundreds);
            if (Float.compare(player.getAbilities().getFlyingSpeed(), flight.flightSpeed) != 0) {
                player.getAbilities().setFlyingSpeed(flight.flightSpeed);
                player.onUpdateAbilities();
            }
            if (now % 2 == 0) emitAerFlight(player, now);
        }
    }

    private static void emitAerFlight(ServerPlayer player, long time) {
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.5, 0);
        double phase = time * 0.18;
        for (int i = 0; i < 12; i++) {
            double angle = phase + i * Math.PI / 6.0;
            double radius = 0.72 + 0.14 * Math.sin(phase * 1.7 + i);
            Vec3 point = center.add(Math.cos(angle) * radius,
                Math.sin(angle * 2.0 + phase) * 0.8, Math.sin(angle) * radius);
            var particle = i % 4 == 0
                ? net.minecraft.core.particles.ParticleTypes.END_ROD
                : net.minecraft.core.particles.ParticleTypes.GUST;
            player.serverLevel().sendParticles(particle, point.x, point.y, point.z,
                1, 0.025, 0.035, 0.025, 0.006);
        }
        Vec3 motion = player.getDeltaMovement().multiply(1, 0, 1);
        if (motion.lengthSqr() > 0.02) {
            Vec3 tail = player.position().subtract(motion.normalize().scale(0.8));
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                tail.x, tail.y + 0.25, tail.z, 3, 0.2, 0.15, 0.2, 0.01);
        }
    }

    private static final class AerFlight {
        private final boolean previousMayfly;
        private final boolean previousFlying;
        private final float previousFlyingSpeed;
        private float flightSpeed;
        private long nextEssentiaCost;

        private AerFlight(boolean previousMayfly, boolean previousFlying, float previousFlyingSpeed,
                float flightSpeed, long nextEssentiaCost) {
            this.previousMayfly = previousMayfly;
            this.previousFlying = previousFlying;
            this.previousFlyingSpeed = previousFlyingSpeed;
            this.flightSpeed = flightSpeed;
            this.nextEssentiaCost = nextEssentiaCost;
        }
    }

    private static void startAerShield(ServerPlayer player) {
        if (!abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty() || reserve(player) <= 0
                || AER_SHIELDS.containsKey(player.getUUID())) return;
        int extraHundreds = Math.max(0, maxReserve(player) - STARTING_RESERVE) / 100;
        float shieldHealth = 20.0F + 10.0F * extraHundreds;
        Vec3 anchor = player.position();
        long now = player.serverLevel().getGameTime();
        AER_SHIELDS.put(player.getUUID(), new AerShield(player.serverLevel(), anchor, shieldHealth,
            now + AER_SHIELD_DRAIN_INTERVAL));
        player.serverLevel().playSound(null, player.blockPosition(),
            net.minecraft.sounds.SoundEvents.BREEZE_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS,
            0.8F, 0.75F);
    }

    private static void stopAerShield(ServerPlayer player) {
        AER_SHIELDS.remove(player.getUUID());
    }

    private static void absorbAerShieldDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AerShield shield = AER_SHIELDS.get(player.getUUID());
        float incoming = event.getNewDamage();
        if (shield == null || incoming <= 0) return;
        float absorbed = Math.min(shield.health, incoming);
        shield.health -= absorbed;
        event.setNewDamage(incoming - absorbed);
        player.serverLevel().playSound(null, player.blockPosition(),
            net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, net.minecraft.sounds.SoundSource.PLAYERS,
            0.65F, 1.45F);
        if (shield.health <= 0) stopAerShield(player);
    }

    private static void tickAerShields(ServerTickEvent.Post event) {
        for (var entry : AER_SHIELDS.entrySet()) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            AerShield shield = entry.getValue();
            if (player == null) continue;
            if (player.serverLevel() != shield.level || !player.isAlive() || !abilitiesEnabled(player)
                    || aspect(player) != EssentiaAspect.AER || !player.getMainHandItem().isEmpty()) {
                stopAerShield(player);
                continue;
            }
            long now = player.serverLevel().getGameTime();
            if (now >= shield.nextEssentiaCost) {
                if (!spend(player, 1) || !abilitiesEnabled(player)
                        || aspect(player) != EssentiaAspect.AER) {
                    stopAerShield(player);
                    continue;
                }
                shield.nextEssentiaCost = now + AER_SHIELD_DRAIN_INTERVAL;
            }

            player.setPos(shield.anchor.x, shield.anchor.y, shield.anchor.z);
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            player.hasImpulse = true;
            if (now % 2 == 0) emitAerShield(player, now);
        }
    }

    private static void emitAerShield(ServerPlayer player, long time) {
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.5, 0);
        double phase = time * 0.12;
        for (int band = 0; band < 3; band++) {
            double latitude = (band - 1) * Math.PI / 4.0;
            double horizontalRadius = 0.95 * Math.cos(latitude);
            double y = center.y + 1.15 * Math.sin(latitude);
            for (int point = 0; point < 8; point++) {
                double angle = phase + point * Math.PI / 4.0 + band * 0.3;
                double x = center.x + Math.cos(angle) * horizontalRadius;
                double z = center.z + Math.sin(angle) * horizontalRadius;
                var particle = point % 4 == 0
                    ? net.minecraft.core.particles.ParticleTypes.END_ROD
                    : net.minecraft.core.particles.ParticleTypes.GUST;
                player.serverLevel().sendParticles(particle, x, y, z, 1,
                    0.015, 0.015, 0.015, 0.005);
            }
        }
    }

    private static final class AerShield {
        private final net.minecraft.server.level.ServerLevel level;
        private final Vec3 anchor;
        private float health;
        private long nextEssentiaCost;

        private AerShield(net.minecraft.server.level.ServerLevel level, Vec3 anchor, float health,
                long nextEssentiaCost) {
            this.level = level;
            this.anchor = anchor;
            this.health = health;
            this.nextEssentiaCost = nextEssentiaCost;
        }
    }

    private static void startVacuum(ServerPlayer player, double strength, int capacity) {
        double radius = 10.0 + Math.max(0, capacity - STARTING_RESERVE) / 100;
        long now = player.serverLevel().getGameTime();
        Vec3 center = player.position().add(0, player.getBbHeight() * 0.5, 0);
        VACUUM_FIELDS.add(new VacuumField(player.getUUID(), player.serverLevel(), center, radius, strength,
            now + AER_VACUUM_DURATION, now));
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_LARGE,
            center.x, center.y, center.z, 1, 0, 0, 0, 0);
        player.serverLevel().playSound(null, player.blockPosition(),
            net.minecraft.sounds.SoundEvents.BREEZE_SHOOT, net.minecraft.sounds.SoundSource.PLAYERS,
            1.0F, 0.65F);
    }

    private static void tickVacuumFields(ServerTickEvent.Post event) {
        var iterator = VACUUM_FIELDS.iterator();
        while (iterator.hasNext()) {
            VacuumField field = iterator.next();
            ServerPlayer owner = event.getServer().getPlayerList().getPlayer(field.owner);
            long now = field.level.getGameTime();
            if (owner == null || owner.serverLevel() != field.level || now >= field.endsAt) {
                iterator.remove();
                continue;
            }

            AABB area = AABB.ofSize(field.center, field.radius * 2, field.radius * 2, field.radius * 2);
            for (Entity entity : field.level.getEntities(owner, area,
                    target -> !target.isRemoved())) {
                Vec3 offset = field.center.subtract(entity.getBoundingBox().getCenter());
                double distance = offset.length();
                if (distance > field.radius || distance < 0.01) continue;
                double falloff = 1.0 - distance / field.radius;
                Vec3 pull = offset.scale((0.025 + 0.12 * falloff) * field.strength / distance);
                entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
                entity.hasImpulse = true;
                if (entity instanceof LivingEntity living) {
                    living.hurtMarked = true;
                    if (now >= field.nextDamageAt && !living.canBreatheUnderwater()
                            && !living.hasEffect(MobEffects.WATER_BREATHING)) {
                        living.hurt(owner.damageSources().inWall(), (float) field.strength);
                    }
                }
            }
            if (now >= field.nextDamageAt) field.nextDamageAt = now + 20;
            if (now % 2 == 0) emitVacuum(field, now);
        }
    }

    private static void emitVacuum(VacuumField field, long time) {
        double phase = time * 0.22;
        for (int strand = 0; strand < 3; strand++) {
            double strandPhase = phase + strand * Math.PI * 2.0 / 3.0;
            double radius = field.radius * (0.55 + 0.12 * strand);
            for (int step = 0; step < 8; step++) {
                double angle = strandPhase + step * Math.PI * 2.0 / 8.0;
                double vertical = Math.sin(angle * 1.5 + phase) * 1.2;
                Vec3 point = field.center.add(Math.cos(angle) * radius, vertical,
                    Math.sin(angle) * radius);
                field.level.sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
                    point.x, point.y, point.z, 1, 0.03, 0.04, 0.03, 0.008);
                if (step % 2 == 0) {
                    Vec3 inner = field.center.add(Math.cos(angle) * radius * 0.58,
                        vertical * 0.7, Math.sin(angle) * radius * 0.58);
                    field.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                        inner.x, inner.y, inner.z, 1, 0.04, 0.04, 0.04, 0.012);
                }
            }
        }
    }

    private static final class VacuumField {
        private final UUID owner;
        private final net.minecraft.server.level.ServerLevel level;
        private final Vec3 center;
        private final double radius;
        private final double strength;
        private final long endsAt;
        private long nextDamageAt;

        private VacuumField(UUID owner, net.minecraft.server.level.ServerLevel level, Vec3 center,
                double radius, double strength, long endsAt, long nextDamageAt) {
            this.owner = owner;
            this.level = level;
            this.center = center;
            this.radius = radius;
            this.strength = strength;
            this.endsAt = endsAt;
            this.nextDamageAt = nextDamageAt;
        }
    }

    /** Regenerates at 0.25 reserve per second for each 100 capacity above the starting 100. */
    private static void tickNaturalEssentiaRegen(ServerTickEvent.Post event) {
        long gameTime = event.getServer().overworld().getGameTime();
        if (Math.floorMod(gameTime, 20) != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (!hasImbuement(player) || reserve(player) >= maxReserve(player)) {
                player.setData(NATURAL_REGEN_PROGRESS, 0);
                continue;
            }
            // At least one ambient vis is available at the player's current position.
            if (AuraHelper.getVis(player.serverLevel(), player.blockPosition()) < 1.0F) continue;

            long extraCapacity = Math.max(0, maxReserve(player) - STARTING_RESERVE);
            if (extraCapacity == 0) continue;
            long progress = player.getExistingData(NATURAL_REGEN_PROGRESS).orElse(0)
                + extraCapacity * 2500L;
            int gained = (int) (progress / REGEN_PROGRESS_SCALE);
            int remainder = (int) (progress % REGEN_PROGRESS_SCALE);
            if (gained > 0) {
                player.setData(RESERVE, Math.min(maxReserve(player), reserve(player) + gained));
            }
            player.setData(NATURAL_REGEN_PROGRESS, reserve(player) >= maxReserve(player) ? 0 : remainder);
        }
    }

    private static void startAerGlide(ServerPlayer player) {
        if (!abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty() || reserve(player) <= 0
                || AER_GLIDES.containsKey(player.getUUID())) return;
        var abilities = player.getAbilities();
        double maxHeight = aerGlideHeight(player);
        Vec3 feet = new Vec3(player.getX(), player.getY() + 0.05, player.getZ());
        var floor = player.serverLevel().clip(new net.minecraft.world.level.ClipContext(feet,
            feet.subtract(0, maxHeight + 2.0, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        double startFloorY = floor.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
            ? floor.getLocation().y : player.getY();
        GlideState state = new GlideState(abilities.mayfly, abilities.flying,
            abilities.getFlyingSpeed(), startFloorY, player.serverLevel().getGameTime()
                + AER_GLIDE_COST_INTERVAL);
        AER_GLIDES.put(player.getUUID(), state);
        abilities.mayfly = true;
        abilities.flying = true;
        float glideSpeed = Math.min(0.18F, 0.11F * (float) powerMultiplier(player));
        abilities.setFlyingSpeed(Math.max(state.previousFlyingSpeed, glideSpeed));
        player.onUpdateAbilities();
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST_EMITTER_SMALL,
            player.getX(), player.getY() - 0.3, player.getZ(), 1, 0.15, 0, 0.15, 0);
    }

    private static void stopAerGlide(ServerPlayer player) {
        GlideState state = AER_GLIDES.remove(player.getUUID());
        if (state == null) return;
        var abilities = player.getAbilities();
        abilities.mayfly = state.previousMayfly;
        abilities.flying = state.previousFlying;
        abilities.setFlyingSpeed(state.previousFlyingSpeed);
        player.onUpdateAbilities();
    }

    private static void tickAerGlides(ServerTickEvent.Post event) {
        for (var entry : AER_GLIDES.entrySet()) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            GlideState state = entry.getValue();
            if (player == null) continue;
            if (!player.isAlive() || !abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                    || !player.getMainHandItem().isEmpty()) {
                stopAerGlide(player);
                continue;
            }

            long now = player.serverLevel().getGameTime();
            if (now >= state.nextEssentiaCost) {
                if (!spend(player, 1) || !abilitiesEnabled(player)
                        || aspect(player) != EssentiaAspect.AER) {
                    stopAerGlide(player);
                    continue;
                }
                state.nextEssentiaCost = now + AER_GLIDE_COST_INTERVAL;
            }

            double maxHeight = aerGlideHeight(player);
            Vec3 feet = new Vec3(player.getX(), player.getY() + 0.05, player.getZ());
            Vec3 floorProbe = feet.subtract(0, maxHeight + 2.0, 0);
            var floor = player.serverLevel().clip(new net.minecraft.world.level.ClipContext(feet, floorProbe,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            double floorY = floor.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                ? floor.getLocation().y : state.startFloorY;
            double ceilingY = floorY + maxHeight;
            if (player.getY() >= ceilingY) {
                Vec3 velocity = player.getDeltaMovement();
                if (velocity.y > 0) player.setDeltaMovement(velocity.x, 0, velocity.z);
                player.setPos(player.getX(), ceilingY, player.getZ());
                player.hasImpulse = true;
            }
            Vec3 motion = player.getDeltaMovement().multiply(1, 0, 1);
            Vec3 trail = motion.lengthSqr() > 1.0E-4 ? motion.normalize()
                : player.getLookAngle().multiply(1, 0, 1).normalize();
            for (int i = 1; i <= 3; i++) {
                Vec3 point = player.position().add(0, -0.32, 0).subtract(trail.scale(i * 0.32));
                player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    point.x, point.y, point.z, 1, 0.16, 0.035, 0.16, 0.012);
                if (i == 1 || i == 3) {
                    player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
                        point.x, point.y + 0.08, point.z, 1, 0.08, 0.02, 0.08, 0.008);
                }
            }
        }
    }

    private static double aerGlideHeight(Player player) {
        return 5.0 + Math.max(0, maxReserve(player) - STARTING_RESERVE) / 100;
    }

    private static final class GlideState {
        private final boolean previousMayfly;
        private final boolean previousFlying;
        private final float previousFlyingSpeed;
        private final double startFloorY;
        private long nextEssentiaCost;

        private GlideState(boolean previousMayfly, boolean previousFlying, float previousFlyingSpeed,
                double startFloorY, long nextEssentiaCost) {
            this.previousMayfly = previousMayfly;
            this.previousFlying = previousFlying;
            this.previousFlyingSpeed = previousFlyingSpeed;
            this.startFloorY = startFloorY;
            this.nextEssentiaCost = nextEssentiaCost;
        }
    }

    private static void tickGustWaves(ServerTickEvent.Post event) {
        var iterator = GUST_WAVES.iterator();
        while (iterator.hasNext()) {
            GustWave gust = iterator.next();
            ServerPlayer owner = event.getServer().getPlayerList().getPlayer(gust.owner);
            if (owner == null || owner.serverLevel() != gust.level || gust.distance >= gust.range) {
                iterator.remove();
                continue;
            }

            gust.distance = Math.min(gust.range, gust.distance + 1.25 * gust.strength);
            Vec3 center = gust.origin.add(gust.direction.scale(gust.distance));
            double radius = gust.distance * 0.52;
            AABB slice = AABB.ofSize(center, radius * 2.0 + 2.0, radius * 2.0 + 2.0, radius * 2.0 + 2.0);
            for (Entity entity : gust.level.getEntities(owner, slice,
                    target -> !target.isRemoved() && !gust.hit.contains(target.getUUID()))) {
                Vec3 offset = entity.getBoundingBox().getCenter().subtract(gust.origin);
                double depth = offset.dot(gust.direction);
                if (depth < gust.distance - 1.5 - entity.getBbWidth()
                        || depth > gust.distance + 1.5 + entity.getBbWidth()) continue;
                Vec3 lateral = offset.subtract(gust.direction.scale(depth));
                double coneRadius = Math.max(0.8, depth * 0.52);
                if (lateral.length() > coneRadius + entity.getBbWidth() * 0.5) continue;

                double falloff = 1.0 - Math.clamp(depth / gust.range, 0.0, 1.0) * 0.45;
                double force = (entity instanceof net.minecraft.world.entity.projectile.Projectile
                    ? 3.0 : 1.65) * gust.strength * falloff;
                Vec3 impulse = gust.direction.scale(force).add(0, 0.12 * gust.strength, 0);
                entity.setDeltaMovement(entity.getDeltaMovement().add(impulse));
                entity.hasImpulse = true;
                gust.hit.add(entity.getUUID());
                if (entity instanceof LivingEntity living) living.hurtMarked = true;
            }

            emitGustCone(gust, center, radius);
        }
    }

    private static void emitGustCone(GustWave gust, Vec3 front, double radius) {
        int points = 20;
        double phase = gust.phase + gust.distance * 0.45;
        for (int i = 0; i < points; i++) {
            double angle = phase + Math.PI * 2.0 * i / points;
            Vec3 ringOffset = gust.side.scale(Math.cos(angle) * radius)
                .add(gust.up.scale(Math.sin(angle) * radius));
            Vec3 outer = front.add(ringOffset);
            gust.level.sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
                outer.x, outer.y, outer.z, 1, 0.025, 0.025, 0.025, 0.01);

            if (i % 2 == 0 && radius > 0.6) {
                Vec3 inner = front.add(ringOffset.scale(0.58));
                gust.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    inner.x, inner.y, inner.z, 1, 0.025, 0.025, 0.025, 0.015);
            }
        }
        for (int ray = 0; ray < 6; ray++) {
            double angle = phase + Math.PI * 2.0 * ray / 6.0;
            Vec3 edge = gust.side.scale(Math.cos(angle) * radius)
                .add(gust.up.scale(Math.sin(angle) * radius));
            for (double t : new double[]{0.35, 0.65}) {
                Vec3 streak = gust.origin.add(gust.direction.scale(gust.distance * t))
                    .add(edge.scale(t));
                gust.level.sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
                    streak.x, streak.y, streak.z, 1, 0.02, 0.02, 0.02, 0.005);
            }
        }
    }

    private static final class GustWave {
        private final UUID owner;
        private final net.minecraft.server.level.ServerLevel level;
        private final Vec3 origin;
        private final Vec3 direction;
        private final Vec3 side;
        private final Vec3 up;
        private final double range;
        private final double strength;
        private double distance;
        private final double phase;
        private final java.util.Set<UUID> hit;

        private GustWave(UUID owner, net.minecraft.server.level.ServerLevel level, Vec3 origin, Vec3 direction,
                Vec3 side, Vec3 up, double range, double strength, double distance, double phase,
                java.util.Set<UUID> hit) {
            this.owner = owner;
            this.level = level;
            this.origin = origin;
            this.direction = direction;
            this.side = side;
            this.up = up;
            this.range = range;
            this.strength = strength;
            this.distance = distance;
            this.phase = phase;
            this.hit = hit;
        }
    }

    private static void emitWindSlash(WindSlash slash) {
        for (int i = 0; i <= 8; i++) {
            double offset = (i / 8.0 - 0.5) * slash.width;
            Vec3 particle = slash.position.add(slash.axis.scale(offset));
            slash.level.sendParticles(net.minecraft.core.particles.ParticleTypes.GUST,
                particle.x, particle.y, particle.z, 1, 0.03, 0.03, 0.03, 0.015);
        }
    }

    private static final class WindSlash {
        private final UUID owner;
        private final net.minecraft.server.level.ServerLevel level;
        private Vec3 position;
        private final Vec3 direction;
        private final Vec3 axis;
        private final double width;
        private final float damage;
        private double traveled;
        private final double maxDistance;
        private final java.util.Set<UUID> hit = new java.util.HashSet<>();

        private WindSlash(UUID owner, net.minecraft.server.level.ServerLevel level, Vec3 position,
                Vec3 direction, Vec3 axis, double width, float damage, double traveled, double maxDistance) {
            this.owner = owner;
            this.level = level;
            this.position = position;
            this.direction = direction;
            this.axis = axis;
            this.width = width;
            this.damage = damage;
            this.traveled = traveled;
            this.maxDistance = maxDistance;
        }
    }

    private static void toggleAbilities(ServerPlayer player) {
        if (!hasImbuement(player)) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.not_imbued"), true);
            return;
        }
        boolean enabled = !abilitiesEnabled(player);
        player.setData(ABILITIES_ENABLED, enabled);
        player.displayClientMessage(Component.translatable(enabled
            ? "weaverlib.essentia.abilities_enabled" : "weaverlib.essentia.abilities_disabled"), true);
    }

    private static void castAerAction(ServerPlayer player, int action) {
        if (!abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty()) return;
        double strength = powerMultiplier(player);
        if (action == EssentiaAction.AER_JUMP) {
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
        if (action == EssentiaAction.AER_GUST) {
            if (NEXT_POWER.getOrDefault(player.getUUID(), 0L) > player.serverLevel().getGameTime()) return;
            if (!spend(player, AER_ACTION_COST)) return;
            NEXT_POWER.put(player.getUUID(), player.serverLevel().getGameTime() + 10);
            launchGust(player, strength);
            return;
        }
        if (action == EssentiaAction.AER_VACUUM) {
            long now = player.serverLevel().getGameTime();
            if (NEXT_POWER.getOrDefault(player.getUUID(), 0L) > now) return;
            int capacity = maxReserve(player);
            if (!spend(player, AER_ACTION_COST)) return;
            NEXT_POWER.put(player.getUUID(), now + AER_VACUUM_DURATION);
            startVacuum(player, strength, capacity);
            return;
        }
        if (action < EssentiaAction.AER_BLOCK_BURST || action > EssentiaAction.AER_WIND_BLADE
                || NEXT_POWER.getOrDefault(player.getUUID(), 0L) > player.serverLevel().getGameTime()) return;
        if (action == EssentiaAction.AER_BLOCK_BURST) {
            var hit = player.pick(player.blockInteractionRange(), 1.0F, false);
            if (!(hit instanceof net.minecraft.world.phys.BlockHitResult blockHit)
                    || blockHit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return;
        }
        if (!spend(player, AER_ACTION_COST)) return;
        NEXT_POWER.put(player.getUUID(), player.serverLevel().getGameTime() + 10);
        switch (action) {
            case EssentiaAction.AER_BLOCK_BURST -> aerBlockBurst(player);
            case EssentiaAction.AER_AIR_PUSH -> aerAirPush(player);
            case EssentiaAction.AER_WIND_BLADE -> aerWindBlade(player);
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

    private static void jump(LivingEvent.LivingJumpEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isSprinting()
                || !abilitiesEnabled(player) || aspect(player) != EssentiaAspect.AER
                || !player.getMainHandItem().isEmpty()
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

    private static void stopGlideAfterDamage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0) {
            stopAerGlide(player);
        }
    }

    private static void deplete(ServerPlayer player) {
        stopAerGlide(player);
        stopAerShield(player);
        stopAerFlight(player);
        player.setData(RESERVE, 0);
        player.setData(ASPECT, EssentiaAspect.NONE.ordinal());
        player.setData(MAX_RESERVE, STARTING_RESERVE);
        player.setData(NODE_NURTURING, 0);
        player.setData(NATURAL_REGEN_PROGRESS, 0);
        player.setData(ABILITIES_ENABLED, false);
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
        if (aspect == EssentiaAspect.NONE) {
            player.displayClientMessage(Component.translatable("weaverlib.essentia.not_imbued"), true);
            return;
        }
        if (!abilitiesEnabled(player)) return;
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
        AER_WIND_CHARGE_START.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) {
            stopAerGlide(player);
            stopAerShield(player);
            stopAerFlight(player);
        }
    }
}
