package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellNodeEvent;
import com.leclowndu93150.thaumaturge.api.warp.WarpHelper;
import com.leclowndu93150.thaumaturge.api.warp.WarpType;
import com.mojang.serialization.Codec;
import dev.weaverlib.spell.ChannelSpells;
import dev.weaverlib.spell.EternalSpells;
import dev.weaverlib.spell.Inscriptions;
import dev.weaverlib.spell.WarpComponentRules;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;

/** Normal Warp thresholds unlock these components once; casts use the saved unlocks. */
public final class WarpComponents {
    private static final List<String> GATED = List.of("mark", "recall", "accelerate");
    private static final DeferredRegister<AttachmentType<?>> DATA =
        DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<List<String>>> UNLOCKED = DATA.register(
        "warp_component_unlocks", () -> AttachmentType.builder(() -> List.<String>of())
            .serialize(Codec.STRING.listOf()).copyOnDeath()
            .sync((holder, player) -> holder == player,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(GATED.size())))
            .build());

    private WarpComponents() {}

    static void register(IEventBus modBus) {
        DATA.register(modBus);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, WarpComponents::node);
        NeoForge.EVENT_BUS.addListener(WarpComponents::tick);
        NeoForge.EVENT_BUS.addListener(WarpComponents::login);
    }

    public static int normal(ServerPlayer player) {
        return Math.max(0, WarpHelper.getWarp(player).get(WarpType.NORMAL));
    }

    public static List<String> unlocked(ServerPlayer player) {
        return player.getExistingData(UNLOCKED).orElse(List.of());
    }

    public static boolean available(ServerPlayer player, String part) {
        unlockReached(player);
        return WarpComponentRules.available(part, unlocked(player), false);
    }

    public static boolean check(ServerPlayer player, Spell spell, boolean inscribed, boolean inform) {
        return checkNodes(player, List.of(spell.root()), inscribed, inform);
    }

    public static boolean checkNodes(ServerPlayer player, List<SpellNode> nodes, boolean inscribed, boolean inform) {
        if (inscribed) return true;
        int[] required = {0};
        for (var root : nodes) root.forEach(node -> {
            if (!node.part().location().getNamespace().equals(WeaverLib.ID)) return;
            String part = node.part().location().getPath();
            if (!available(player, part)) required[0] = Math.max(required[0], WarpComponentRules.required(part));
        });
        if (required[0] == 0) return true;
        if (inform) {
            player.displayClientMessage(Component.translatable("weaverlib.component_warp_unlock_required",
                required[0], normal(player)), true);
        }
        return false;
    }

    private static void node(SpellNodeEvent event) {
        var context = event.context();
        if (!(context.caster() instanceof ServerPlayer player)
                || !context.partKey().location().getNamespace().equals(WeaverLib.ID)
                || WarpComponentRules.required(context.partKey().location().getPath()) == 0
                || Inscriptions.sourceId(context.state()) != null) return;
        if (!WarpUnlock.check(player, false) || !available(player, context.partKey().location().getPath())) {
            if (!available(player, context.partKey().location().getPath())) {
                player.displayClientMessage(Component.translatable("weaverlib.component_warp_unlock_required",
                    WarpComponentRules.required(context.partKey().location().getPath()), normal(player)), true);
            }
            event.setCanceled(true);
            EternalSpells.clearWoven(player);
            ChannelSpells.clearWoven(player);
        }
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        unlockReached(player);
    }

    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) unlockReached(player);
    }

    private static void unlockReached(ServerPlayer player) {
        int current = normal(player);
        List<String> previous = unlocked(player);
        Set<String> next = new LinkedHashSet<>(previous);
        for (String part : GATED) {
            if (WarpComponentRules.qualifiesForUnlock(part, current)) next.add(part);
        }
        if (next.size() == previous.size()) return;

        List<String> saved = List.copyOf(next);
        player.setData(UNLOCKED, saved);
        List<String> newlyUnlocked = new ArrayList<>(saved);
        newlyUnlocked.removeAll(previous);
        for (String part : newlyUnlocked) {
            player.displayClientMessage(Component.translatable("weaverlib.component_warp_unlocked",
                Component.translatable("spell.weaverlib." + part + ".name")), false);
        }
        ResearchRunes.queue(player);
    }

}
