package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.mojang.serialization.Codec;
import dev.weaverlib.rune.FocusComponent;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Journal research reveals its entries; Weaver access also reveals the runes outside the journal. */
public final class ResearchRunes {
    private static final DeferredRegister<AttachmentType<?>> DATA=DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES,WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>,AttachmentType<List<String>>> LEARNED=DATA.register("research_runes",
        ()->AttachmentType.builder(()->List.<String>of()).serialize(Codec.STRING.listOf()).copyOnDeath()
            .sync((holder,player)->holder==player,ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(128))).build());
    private static final Set<UUID> PENDING=new HashSet<>();
    private ResearchRunes() {}

    static void register(IEventBus bus) {
        DATA.register(bus);
        ResearchRuneEvents.register(NeoForge.EVENT_BUS,event->queue(event.player()));
        NeoForge.EVENT_BUS.addListener(ResearchRunes::login);
        NeoForge.EVENT_BUS.addListener(ResearchRunes::respawn);
        NeoForge.EVENT_BUS.addListener(ResearchRunes::dimension);
        NeoForge.EVENT_BUS.addListener(ResearchRunes::datapacks);
        NeoForge.EVENT_BUS.addListener(ResearchRunes::tick);
        NeoForge.EVENT_BUS.addListener(ResearchRunes::stopping);
    }
    public static List<String> learned(Player player){return player.getExistingData(LEARNED).orElse(List.of());}
    static void queue(Player player){if(player instanceof ServerPlayer)PENDING.add(player.getUUID());}
    private static void login(PlayerEvent.PlayerLoggedInEvent event){queue(event.getEntity());}
    private static void respawn(PlayerEvent.PlayerRespawnEvent event){queue(event.getEntity());}
    private static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){queue(event.getEntity());}
    private static void datapacks(OnDatapackSyncEvent event) {
        if(event.getPlayer()!=null)queue(event.getPlayer());
        else event.getPlayerList().getPlayers().forEach(ResearchRunes::queue);
    }
    private static void tick(ServerTickEvent.Post event) {
        if(PENDING.isEmpty())return;
        var changed=Set.copyOf(PENDING);PENDING.clear();
        for(UUID id:changed) {
            var player=event.getServer().getPlayerList().getPlayer(id);
            if(player!=null)refresh(player);
        }
    }
    private static void refresh(ServerPlayer player) {
        var before=learned(player);var unlocked=new LinkedHashSet<>(before);
        boolean weaving=WarpUnlock.check(player,false);
        // A Normal-Warp threshold unlocks these components permanently; only the general
        // weaving lock can temporarily hide them from the learned rune list.
        unlocked.removeIf(id->dev.weaverlib.spell.WarpComponentRules.required(id)>0 && !weaving);
        if(weaving) {
            unlocked.addAll(AccessRules.OUTSIDE_JOURNAL);
            if(WeaverLib.hasGoety())unlocked.add("osseous");
        }
        // Thaumaturge posts cancellable events BEFORE committing progress. Read its actual gates at tick end.
        for(var template:FocusComponent.TEMPLATES) {
            var component=FocusComponent.named(template.id());
            if(unlocked.contains(component.word()))continue;
            Spells.part(player.registryAccess(),component.key()).filter(part->!part.hidden() && part.kind()==component.kind())
                .filter(part->WarpComponents.available(player,component.word()))
                .filter(part->part.research().map(gate->!gate.negate() && ResearchGate.passes(player,gate)).orElse(weaving))
                .ifPresent(part->unlocked.add(component.word()));
        }
        if(!before.equals(List.copyOf(unlocked)))player.setData(LEARNED,List.copyOf(unlocked));
    }
    private static void stopping(ServerStoppingEvent event){PENDING.clear();}
}
