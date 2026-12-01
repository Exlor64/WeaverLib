package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellState;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import dev.weaverlib.WarpComponents;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Targeted, prepaid acceleration. Extra server work is shared, bounded and never recursively stacked. */
public final class Chronurgy {
    private static final int MAX_BLOCKS_PER_PLAYER=8,MAX_BLOCKS_PER_LEVEL=128,EXTRA_TICK_BUDGET=64;
    private static final long NANOS_BUDGET=2_000_000;
    private static final Map<ServerLevel,State> STATES=new IdentityHashMap<>();
    private static final Map<UUID,Integer> NOTICES=new java.util.HashMap<>();
    private static boolean ticking;
    private static final class State {final Map<BlockPos,Job> jobs=new LinkedHashMap<>();long tick=Long.MIN_VALUE;int cursor;}
    private static final class Job {
        final BlockPos pos;final Block block;final BlockEntity entity;final UUID owner,source;final SpellState state;
        final WarpComponentRules.Credit credit=new WarpComponentRules.Credit();long ends;double extra;
        Job(BlockPos pos,BlockState block,BlockEntity entity,ServerPlayer owner,SpellState state,long ends,double extra) {
            this.pos=pos;this.block=block.getBlock();this.entity=entity;this.owner=owner.getUUID();this.state=state;
            this.source=Inscriptions.sourceId(state);this.ends=ends;this.extra=extra;
        }
    }
    private Chronurgy() {}
    static void register(){register(NeoForge.EVENT_BUS);}
    public static void register(IEventBus bus) {
        bus.addListener(LevelTickEvent.Post.class,Chronurgy::tick);
        bus.addListener(LevelEvent.Unload.class,Chronurgy::unload);
        bus.addListener(ServerStoppingEvent.class,Chronurgy::stopping);
        bus.addListener(LivingDeathEvent.class,Chronurgy::death);
        bus.addListener(PlayerEvent.PlayerLoggedOutEvent.class,Chronurgy::logout);
        bus.addListener(PlayerEvent.PlayerChangedDimensionEvent.class,Chronurgy::dimension);
    }
    static void apply(CastContext ctx,SpellTarget target,float power) {
        if(ticking || !(ctx.caster() instanceof ServerPlayer p))return;
        if(target.block().isEmpty()){message(p,"chronurgy_target");return;}
        var level=ctx.level();BlockPos pos=target.block().get().getBlockPos().immutable();
        if(!loaded(level,pos) || !BlockCastPayment.authorized(p,level,ctx.state()) || !p.mayInteract(level,pos))return;
        var block=level.getBlockState(pos);var entity=level.getBlockEntity(pos);
        if(ticker(level,block,entity)==null && !block.isRandomlyTicking()){message(p,"chronurgy_unsupported");return;}
        int duration=WarpComponentRules.duration(ctx.setting("duration"),ctx.state().get(SpellStats.DURATION));
        double extra=WarpComponentRules.extraRate(ctx.setting("rate"),power);if(duration==0 || extra<=0)return;
        var state=STATES.computeIfAbsent(level,key->new State());var existing=state.jobs.get(pos);
        if(existing!=null && !existing.owner.equals(p.getUUID())){message(p,"chronurgy_occupied");return;}
        long ends=level.getGameTime()+duration;
        if(existing!=null && existing.block==block.getBlock() && existing.entity==entity && Objects.equals(existing.source,Inscriptions.sourceId(ctx.state()))) {
            if(extra>existing.extra){existing.extra=extra;existing.ends=ends;}
            else if(extra==existing.extra)existing.ends=Math.max(ends,existing.ends);
        }else {
            long owned=state.jobs.values().stream().filter(j->j.owner.equals(p.getUUID())).count();
            if(existing==null && (state.jobs.size()>=MAX_BLOCKS_PER_LEVEL || owned>=MAX_BLOCKS_PER_PLAYER)){message(p,"chronurgy_limit");return;}
            state.jobs.put(pos,new Job(pos,block,entity,p,ctx.state(),ends,extra));
        }
        ctx.fx().impact(ctx.part().fx(),target.position(),ctx.color());
    }
    private static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel level) || ticking)return;
        var state=STATES.get(level);if(state==null || state.jobs.isEmpty() || state.tick==level.getGameTime())return;
        state.tick=level.getGameTime();var jobs=new ArrayList<>(state.jobs.values());int size=jobs.size();
        int budget=EXTRA_TICK_BUDGET,visited=0,start=Math.floorMod(state.cursor,size);long began=System.nanoTime();
        ticking=true;
        try {
            for(;visited<size;visited++) {
                var job=jobs.get((start+visited)%size);if(state.jobs.get(job.pos)!=job)continue;
                var owner=level.getServer().getPlayerList().getPlayer(job.owner);
                if(!valid(level,job,owner)){state.jobs.remove(job.pos,job);continue;}
                if(budget==0 || System.nanoTime()-began>=NANOS_BUDGET)continue;
                if(!level.shouldTickBlocksAt(job.pos))continue;
                try {
                    var block=level.getBlockState(job.pos);var ticker=ticker(level,block,job.entity);
                    int machineTicks=ticker==null?0:job.credit.step(job.extra,budget);
                    for(int i=0;i<machineTicks && budget>0;i++) {
                        if(System.nanoTime()-began>=NANOS_BUDGET || state.jobs.get(job.pos)!=job || !unchanged(level,job))break;
                        ticker.tick(level,job.pos,level.getBlockState(job.pos),job.entity);budget--;
                    }
                    if(budget>0 && System.nanoTime()-began<NANOS_BUDGET && unchanged(level,job)) {
                        block=level.getBlockState(job.pos);
                        if(block.isRandomlyTicking()) {
                            double expected=WarpComponentRules.randomExtras(job.extra,level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING));
                            int count=(int)expected+(level.random.nextDouble()<expected-(int)expected?1:0);
                            int randomBudget=Math.min(count,budget);
                            for(int i=0;i<randomBudget;i++) {
                                if(System.nanoTime()-began>=NANOS_BUDGET || state.jobs.get(job.pos)!=job || !unchanged(level,job))break;
                                var current=level.getBlockState(job.pos);if(!current.isRandomlyTicking())break;
                                current.randomTick(level,job.pos,level.random);budget--;
                            }
                        }else if(ticker==null)state.jobs.remove(job.pos,job);
                    }
                }catch(RuntimeException error) {
                    state.jobs.remove(job.pos,job);message(owner,"chronurgy_interrupted");
                    System.getLogger(Chronurgy.class.getName()).log(System.Logger.Level.WARNING,"Chronurgia stopped at "+job.pos,error);
                }
            }
        }finally{ticking=false;state.cursor=(start+1)%size;}
        if(state.jobs.isEmpty())STATES.remove(level);
    }
    private static boolean valid(ServerLevel level,Job j,ServerPlayer p) {
        return p!=null && level.getGameTime()<j.ends && loaded(level,j.pos) && unchanged(level,j)
            && BlockCastPayment.authorized(p,level,j.state) && p.mayInteract(level,j.pos)
            && (j.source==null?WarpComponents.available(p,"accelerate"):!Inscriptions.find(p,j.source).isEmpty());
    }
    private static boolean loaded(ServerLevel level,BlockPos pos){return level.getChunkSource().hasChunk(pos.getX()>>4,pos.getZ()>>4);}
    private static boolean unchanged(ServerLevel level,Job j) {
        return loaded(level,j.pos) && level.getBlockState(j.pos).is(j.block) && level.getBlockEntity(j.pos)==j.entity && (j.entity==null || !j.entity.isRemoved());
    }
    @SuppressWarnings({"unchecked","rawtypes"})
    private static BlockEntityTicker<BlockEntity> ticker(ServerLevel level,BlockState block,BlockEntity entity) {
        return entity==null?null:(BlockEntityTicker)block.getTicker(level,entity.getType());
    }
    private static void message(ServerPlayer p,String key) {
        int now=p.server.getTickCount();Integer before=NOTICES.get(p.getUUID());
        if(before!=null && now-before<10)return;
        if(NOTICES.size()>1024)NOTICES.clear();NOTICES.put(p.getUUID(),now);
        p.displayClientMessage(Component.translatable("weaverlib."+key),true);
    }
    private static void unload(LevelEvent.Unload event){if(event.getLevel() instanceof ServerLevel level)STATES.remove(level);}
    private static void removeOwner(UUID owner) {
        for(var state:STATES.values())state.jobs.values().removeIf(job->job.owner.equals(owner));
        STATES.values().removeIf(state->state.jobs.isEmpty());NOTICES.remove(owner);
    }
    private static void death(LivingDeathEvent event){if(event.getEntity() instanceof ServerPlayer p)removeOwner(p.getUUID());}
    private static void logout(PlayerEvent.PlayerLoggedOutEvent event){removeOwner(event.getEntity().getUUID());}
    private static void dimension(PlayerEvent.PlayerChangedDimensionEvent event){removeOwner(event.getEntity().getUUID());}
    private static void stopping(ServerStoppingEvent event){STATES.clear();NOTICES.clear();ticking=false;}
}
