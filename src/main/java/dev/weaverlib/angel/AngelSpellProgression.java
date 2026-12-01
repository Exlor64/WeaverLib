package dev.weaverlib.angel;

import com.mojang.serialization.Codec;
import dev.weaverlib.WeaverLib;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.attachment.AttachmentType;

/** Per-player, per-spell mastery. Later levels require progressively more successful casts. */
public final class AngelSpellProgression {
    public static final int MAX_LEVEL = 5;
    public static final int MAX_POINTS = 100;
    private static final int SPELL_COUNT = AngelSpellRules.RETRIBUTIVE_SMITE + 1;
    private static final int[] THRESHOLDS = {0, 10, 30, 60, 100};
    private static final DeferredRegister<AttachmentType<?>> DATA =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<List<Integer>>> POINTS = DATA.register(
        "angel_spell_progression", () -> AttachmentType.<List<Integer>>builder(() -> List.of())
            .serialize(Codec.intRange(0, MAX_POINTS).listOf()).copyOnDeath()
            .sync((holder, player) -> holder == player,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(SPELL_COUNT)))
            .build());

    private AngelSpellProgression() {}

    static void register(net.neoforged.bus.api.IEventBus bus) {
        DATA.register(bus);
    }

    public static int points(Player player, int spell) {
        if (spell < 0 || spell >= SPELL_COUNT) return 0;
        List<Integer> values = player.getExistingData(POINTS).orElse(List.of());
        return spell < values.size() ? Math.clamp(values.get(spell), 0, MAX_POINTS) : 0;
    }

    public static int level(Player player, int spell) {
        return levelForPoints(points(player, spell));
    }

    public static int levelForPoints(int points) {
        int bounded = Math.clamp(points, 0, MAX_POINTS);
        int level = 1;
        for (int i = 1; i < THRESHOLDS.length; i++) {
            if (bounded < THRESHOLDS[i]) break;
            level = i + 1;
        }
        return level;
    }

    public static double strength(int level) {
        return Math.clamp(level, 1, MAX_LEVEL) / (double) MAX_LEVEL;
    }

    public static double graceCostMultiplier(int level) {
        return 1.0 - (Math.clamp(level, 1, MAX_LEVEL) - 1) * 0.125;
    }

    public static int progressWithinLevel(int points) {
        int bounded = Math.clamp(points, 0, MAX_POINTS);
        int level = levelForPoints(bounded);
        if (level >= MAX_LEVEL) return 0;
        return bounded - THRESHOLDS[level - 1];
    }

    public static int pointsForNextLevel(int level) {
        int bounded = Math.clamp(level, 1, MAX_LEVEL);
        return bounded >= MAX_LEVEL ? 0 : THRESHOLDS[bounded] - THRESHOLDS[bounded - 1];
    }

    /** Called once after the first successful Grace payment in a cast. */
    static void used(ServerPlayer player, int spell) {
        if (spell < 0 || spell >= SPELL_COUNT) return;
        List<Integer> oldValues = player.getExistingData(POINTS).orElse(List.of());
        List<Integer> next = new ArrayList<>(SPELL_COUNT);
        for (int i = 0; i < SPELL_COUNT; i++) {
            next.add(i < oldValues.size() ? Math.clamp(oldValues.get(i), 0, MAX_POINTS) : 0);
        }
        int old = next.get(spell);
        if (old >= MAX_POINTS || !player.getRandom().nextBoolean()) return;
        int updated = Math.min(MAX_POINTS, old + 1);
        next.set(spell, updated);
        player.setData(POINTS, List.copyOf(next));
        if (updated == MAX_POINTS) {
            player.sendSystemMessage(Component.translatable(AngelSpellRules.key(spell))
                .append(Component.literal(" Mastered!")).withStyle(ChatFormatting.GOLD));
        }
    }
}
