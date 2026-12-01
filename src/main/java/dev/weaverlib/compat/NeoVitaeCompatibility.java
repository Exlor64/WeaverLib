package dev.weaverlib.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import com.mojang.logging.LogUtils;

import java.util.UUID;
import org.slf4j.Logger;

/** Optional Neo Vitae restrictions for woven spell complexity. */
public final class NeoVitaeCompatibility {
    private static final String MOD_ID = "neovitae";
    private static final String POST_SYPHON_EVENT = "com.breakinblocks.neovitae.api.event.AnimaEvent$PostSyphon";
    private static final int PENALTY_BASE_COMPLEXITY = 75;
    private static final int COMPLEXITY_PER_ITEM = 10;
    private static final int INSCRIBED_BASE_COMPLEXITY = 65;
    private static final long ANIMA_PENALTY_TICKS = 15L * 60 * 20;
    private static final String SPENT_REMAINDER = "weaverlib.neovitae_spent_remainder";
    private static final String ANIMA_PENALTY = "weaverlib.neovitae_complexity_penalty";
    private static final String ANIMA_EXPIRY = "weaverlib.neovitae_complexity_expiry";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EquipmentSlot[] COUNTED_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
        EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
    };

    private NeoVitaeCompatibility() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(NeoVitaeCompatibility::copyOnClone);
        if (!ModList.get().isLoaded(MOD_ID)) {
            return;
        }
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            if (loader == null) {
                loader = NeoVitaeCompatibility.class.getClassLoader();
            }
            Class<?> eventClass = Class.forName(POST_SYPHON_EVENT, false,
                loader);
            if (Event.class.isAssignableFrom(eventClass)) {
                registerPostSyphon((Class<? extends Event>) eventClass);
            }
        } catch (ClassNotFoundException | LinkageError exception) {
            LOGGER.warn("Neo Vitae is loaded, but its Anima spend event could not be registered", exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Event> void registerPostSyphon(Class<? extends Event> eventClass) {
        NeoForge.EVENT_BUS.addListener((Class<T>) eventClass, NeoVitaeCompatibility::onPostSyphon);
    }

    public static int maximumComplexity(ServerPlayer player, boolean inscribed) {
        int ordinaryLimit = inscribed ? INSCRIBED_BASE_COMPLEXITY : Integer.MAX_VALUE;
        if (!ModList.get().isLoaded(MOD_ID)) {
            return ordinaryLimit;
        }

        int equippedItems = countEquippedItems(player);
        int animaPenalty = currentAnimaPenalty(player);
        if (equippedItems == 0 && animaPenalty == 0) {
            return ordinaryLimit;
        }

        int vitaeLimit = Math.max(0, PENALTY_BASE_COMPLEXITY
            - COMPLEXITY_PER_ITEM * equippedItems - animaPenalty);
        return Math.min(ordinaryLimit, vitaeLimit);
    }

    private static void onPostSyphon(Event event) {
        int actualAmount;
        UUID ownerId;
        try {
            actualAmount = (int) event.getClass().getMethod("getActualAmount").invoke(event);
            ownerId = (UUID) event.getClass().getMethod("getOwnerId").invoke(event);
        } catch (ReflectiveOperationException | ClassCastException exception) {
            LOGGER.warn("Could not read Neo Vitae's Anima spend event", exception);
            return;
        }
        if (actualAmount <= 0) {
            return;
        }

        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(ownerId);
        if (player == null) {
            return;
        }

        var data = player.getPersistentData();
        long totalSpent = (long) data.getInt(SPENT_REMAINDER) + actualAmount;
        int addedPenalty = (int) Math.min(75, totalSpent / 100);
        data.putInt(SPENT_REMAINDER, (int) (totalSpent % 100));
        if (addedPenalty == 0) {
            return;
        }

        long now = server.overworld().getGameTime();
        int currentPenalty = activeAnimaPenalty(player, now);
        data.putInt(ANIMA_PENALTY, Math.min(75, currentPenalty + addedPenalty));
        data.putLong(ANIMA_EXPIRY, now + ANIMA_PENALTY_TICKS);
    }

    private static int currentAnimaPenalty(ServerPlayer player) {
        var server = player.getServer();
        return server == null ? 0 : activeAnimaPenalty(player, server.overworld().getGameTime());
    }

    private static int activeAnimaPenalty(ServerPlayer player, long now) {
        var data = player.getPersistentData();
        int penalty = data.getInt(ANIMA_PENALTY);
        if (penalty <= 0) {
            return 0;
        }
        if (now >= data.getLong(ANIMA_EXPIRY)) {
            data.remove(ANIMA_PENALTY);
            data.remove(ANIMA_EXPIRY);
            return 0;
        }
        return penalty;
    }

    private static void copyOnClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player replacement = event.getEntity();
        var source = original.getPersistentData();
        var target = replacement.getPersistentData();
        if (source.contains(SPENT_REMAINDER)) target.putInt(SPENT_REMAINDER, source.getInt(SPENT_REMAINDER));
        if (source.contains(ANIMA_PENALTY)) target.putInt(ANIMA_PENALTY, source.getInt(ANIMA_PENALTY));
        if (source.contains(ANIMA_EXPIRY)) target.putLong(ANIMA_EXPIRY, source.getLong(ANIMA_EXPIRY));
    }

    private static int countEquippedItems(ServerPlayer player) {
        int count = 0;
        for (EquipmentSlot slot : COUNTED_SLOTS) {
            if (isNeoVitae(player.getItemBySlot(slot))) {
                count++;
            }
        }
        return count;
    }

    private static boolean isNeoVitae(ItemStack stack) {
        return !stack.isEmpty() && MOD_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }
}
