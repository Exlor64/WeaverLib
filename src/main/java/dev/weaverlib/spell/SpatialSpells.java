package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.content.world.space.LevelSpaces;
import dev.weaverlib.WeaverLib;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

/** Each caster owns one persistent world-space mark, also used when they activate an inscription. */
final class SpatialSpells {
    private static final String KEY=WeaverLib.ID+":vestigium";
    private SpatialSpells() {}
    private static CompoundTag persisted(ServerPlayer p) {
        var root=p.getPersistentData();
        if(!root.contains(Player.PERSISTED_NBT_TAG,10))root.put(Player.PERSISTED_NBT_TAG,new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }
    static void mark(CastContext ctx,SpellTarget target,int index) {
        if(index>0 || !(ctx.caster() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator())return;
        var entity=target.entity().orElse(null);
        Vec3 point=entity==null?target.position():entity.position();
        if(target.block().isPresent()) {
            var hit=target.block().get();
            point=hit.getDirection()==Direction.UP?hit.getLocation().add(0,.01,0):Vec3.atBottomCenterOf(hit.getBlockPos().relative(hit.getDirection()));
        }
        point=LevelSpaces.toWorld(ctx.level(),point);
        float yaw=entity==null?p.getYRot():entity.getYRot(),pitch=entity==null?p.getXRot():entity.getXRot();
        if(!WarpComponentRules.validMark(point.x,point.y,point.z,yaw,pitch) || !Level.isInSpawnableBounds(BlockPos.containing(point))
                || !ctx.level().getWorldBorder().isWithinBounds(BlockPos.containing(point))){message(p,"mark_invalid");return;}
        var mark=new CompoundTag();mark.putString("Dimension",ctx.level().dimension().location().toString());
        mark.putDouble("X",point.x);mark.putDouble("Y",point.y);mark.putDouble("Z",point.z);mark.putFloat("Yaw",yaw);mark.putFloat("Pitch",pitch);
        persisted(p).put(KEY,mark);
        p.displayClientMessage(Component.translatable("weaverlib.mark_set",BlockPos.containing(point).toShortString()),true);
        ctx.fx().impact(ctx.part().fx(),point,ctx.color());
    }
    static void recall(CastContext ctx,SpellTarget target) {
        if(!(ctx.caster() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator())return;
        if(!(target.entity().orElse(null) instanceof LivingEntity entity) || !entity.isAlive() || entity.isSpectator()
                || entity.level()!=ctx.level() || entity.isPassenger() || entity.isVehicle() || entity instanceof Player player && player.isSleeping()) {
            message(p,"recall_target");return;
        }
        var saved=persisted(p);if(!saved.contains(KEY,10)){message(p,"recall_unmarked");return;}
        var mark=saved.getCompound(KEY);var id=ResourceLocation.tryParse(mark.getString("Dimension"));
        if(!mark.contains("X",6) || !mark.contains("Y",6) || !mark.contains("Z",6)
                || !mark.contains("Yaw",5) || !mark.contains("Pitch",5)){message(p,"recall_unmarked");return;}
        double x=mark.getDouble("X"),y=mark.getDouble("Y"),z=mark.getDouble("Z");float yaw=mark.getFloat("Yaw"),pitch=mark.getFloat("Pitch");
        if(id==null || !WarpComponentRules.validMark(x,y,z,yaw,pitch)){message(p,"recall_unmarked");return;}
        var destination=p.server.getLevel(ResourceKey.create(Registries.DIMENSION,id));
        if(destination==null || !p.server.isLevelEnabled(destination)
                || destination!=ctx.level() && !entity.canChangeDimensions(ctx.level(),destination)){message(p,"recall_unavailable");return;}
        Vec3 landing=findLanding(destination,entity,new Vec3(x,y,z));
        if(landing==null){message(p,"recall_blocked");return;}
        var event=new EntityTeleportEvent(entity,landing.x,landing.y,landing.z);
        if(NeoForge.EVENT_BUS.post(event).isCanceled()){message(p,"recall_blocked");return;}
        landing=event.getTarget();
        if(!safe(destination,entity,landing)){message(p,"recall_blocked");return;}
        Vec3 from=entity.position();
        var moved=entity.changeDimension(new DimensionTransition(destination,landing,Vec3.ZERO,yaw,pitch,DimensionTransition.DO_NOTHING));
        if(moved==null){message(p,"recall_blocked");return;}
        moved.setDeltaMovement(Vec3.ZERO);moved.resetFallDistance();
        ctx.fx().impact(ctx.part().fx(),from,ctx.color());
        ctx.level().playSound(null,from.x,from.y,from.z,SoundEvents.ENDERMAN_TELEPORT,SoundSource.PLAYERS,.6F,1.1F);
        destination.playSound(null,landing.x,landing.y,landing.z,SoundEvents.ENDERMAN_TELEPORT,SoundSource.PLAYERS,.6F,1.1F);
    }
    private static Vec3 findLanding(ServerLevel level,LivingEntity entity,Vec3 target) {
        for(int lift=0;lift<=3;lift++) {
            Vec3 point=target.add(0,lift,0);if(safe(level,entity,point))return point;
        }
        return null;
    }
    private static boolean safe(ServerLevel level,LivingEntity entity,Vec3 at) {
        if(!WarpComponentRules.validMark(at.x,at.y,at.z,0,0))return false;
        BlockPos pos=BlockPos.containing(at);AABB box=entity.getDimensions(entity.getPose()).makeBoundingBox(at);
        if(!Level.isInSpawnableBounds(pos) || !level.getWorldBorder().isWithinBounds(box))return false;
        level.getChunk(pos);
        return level.noCollision(entity,box);
    }
    private static void message(ServerPlayer p,String key){p.displayClientMessage(Component.translatable("weaverlib."+key),true);}
}
