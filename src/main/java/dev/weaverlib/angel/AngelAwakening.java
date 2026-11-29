package dev.weaverlib.angel;

import dev.weaverlib.PaladinRestrictions;
import dev.weaverlib.WeaverLib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Capture conditions at death, then award only after a confirmed death clone and respawn. */
final class AngelAwakening {
    private static final String CANDIDATE="GoldAwakeningCandidate",READY="GoldAwakeningReady";
    private static final TagKey<Fluid> GOLD=TagKey.create(Registries.FLUID,
        ResourceLocation.fromNamespaceAndPath(WeaverLib.ID,"angel_awakening_gold"));
    private AngelAwakening() {}
    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AngelAwakening::death);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AngelAwakening::onClone);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AngelAwakening::respawn);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AngelAwakening::login);
    }
    private static void death(LivingDeathEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer player))return;
        var saved=Angels.data(player);saved.remove(CANDIDATE);saved.remove(READY);
        boolean slow=player.hasEffect(MobEffects.SLOW_FALLING),paladin=PaladinRestrictions.blocked(player);
        if(paladin || Angels.rank(player)>0 || !slow || !touchingGold(player))return;
        if(AngelRitualRules.eligible(AngelProgress.points(player),paladin,false,slow,true))saved.putBoolean(CANDIDATE,true);
    }
    private static boolean touchingGold(ServerPlayer player) {
        var bounds=player.getBoundingBox().deflate(.001);var level=player.serverLevel();
        for(BlockPos pos:BlockPos.betweenClosed(BlockPos.containing(bounds.minX,bounds.minY,bounds.minZ),
                BlockPos.containing(bounds.maxX,bounds.maxY,bounds.maxZ))) {
            var fluid=level.getFluidState(pos);
            if(fluid.is(GOLD) && AngelRitualRules.touchesSurface(bounds.minY,bounds.maxY,pos.getY(),fluid.getHeight(level,pos)))return true;
        }
        return false;
    }
    private static void onClone(PlayerEvent.Clone event) {
        if(!(event.getEntity() instanceof ServerPlayer player) || !(event.getOriginal() instanceof ServerPlayer original))return;
        boolean ready=AngelRitualRules.confirmed(event.isWasDeath(),Angels.data(original).getBoolean(CANDIDATE),
            !original.isAlive(),PaladinRestrictions.blocked(original),PaladinRestrictions.blocked(player));
        Angels.data(original).remove(CANDIDATE);
        var saved=Angels.data(player);saved.remove(CANDIDATE);saved.remove(READY);
        if(ready)saved.putBoolean(READY,true);
    }
    private static void finish(ServerPlayer player) {
        var saved=Angels.data(player);
        if(!player.isAlive() || !saved.getBoolean(READY))return;
        saved.remove(READY);
        if(!PaladinRestrictions.blocked(player) && Angels.rank(player)==0 && Angels.awaken(player))
            player.sendSystemMessage(Component.translatable("weaverlib.angel.gold_awakening"));
    }
    private static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if(event.getEntity() instanceof ServerPlayer player)finish(player);
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if(event.getEntity() instanceof ServerPlayer player && player.isAlive()) {
            Angels.data(player).remove(CANDIDATE);finish(player);
        }
    }
}
