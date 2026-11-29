package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.affinity.ActionContext;
import com.leclowndu93150.thaumaturge.api.spell.affinity.AspectAffinity;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellState;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellStats;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.content.effect.Effects;
import com.leclowndu93150.thaumaturge.content.entity.EntitySpecialItem;
import com.leclowndu93150.thaumaturge.content.spell.action.ErodeAction;
import com.leclowndu93150.thaumaturge.content.spell.casting.CasterHands;
import com.leclowndu93150.thaumaturge.content.spell.effect.AspectBurstEffect;
import com.leclowndu93150.thaumaturge.content.spell.effect.AspectStrikeEffect;
import com.leclowndu93150.thaumaturge.content.spell.effect.BreakEffect;
import com.leclowndu93150.thaumaturge.content.spell.effect.ExchangeEffect;
import com.leclowndu93150.thaumaturge.content.spell.effect.WardEffect;
import com.leclowndu93150.thaumaturge.content.spell.world.SpellTargeting;
import com.leclowndu93150.thaumaturge.content.warding.WardHandler;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Bridges only woven block work. Native focus casts continue through their original handlers. */
public final class WovenBlockEffects {
    private static final Map<ServerLevel,List<Job>> PENDING=new IdentityHashMap<>();
    private WovenBlockEffects() {}
    public static void register() {
        register(NeoForge.EVENT_BUS);
    }
    public static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST,LevelTickEvent.Post.class,WovenBlockEffects::tick);
        bus.addListener(LevelEvent.Unload.class,WovenBlockEffects::unload);
        bus.addListener(ServerStoppingEvent.class,WovenBlockEffects::stopping);
    }
    public static boolean apply(CastContext ctx,SpellTarget recipient,float power,int index) {
        if(!(ctx.caster() instanceof ServerPlayer p) || !BlockCastPayment.owns(ctx.state()))return false;
        var behavior=ctx.part().behavior();
        if(behavior instanceof BreakEffect breaking) {
            if(recipient.block().isEmpty())return true;
            BlockPos pos=recipient.block().get().getBlockPos();
            if(!ctx.level().hasChunkAt(pos))return true;
            BlockState source=ctx.level().getBlockState(pos);
            float strength=Math.max(1,ctx.setting("power"))*power,hardness=source.getDestroySpeed(ctx.level(),pos);
            if(source.isAir() || !BlockWorkRules.valid(hardness,strength))return true;
            boolean silk=ctx.state().has(SpellStats.SILK_TOUCH);int fortune=Math.max(0,Math.round(ctx.state().get(SpellStats.FORTUNE)));
            float durability=BlockWorkRules.durability(hardness);
            if(enqueue(ctx,p,pos,source,null,silk,fortune,strength,durability,BlockWorkRules.delay(durability,strength,index),
                    breaking.visCost()+(silk?breaking.silkVis():0)+fortune*breaking.fortuneVis(),true))
                ctx.fx().impact(ctx.part().fx(),Vec3.atCenterOf(pos),ctx.color());
        }else if(behavior instanceof ExchangeEffect exchange) {
            if(recipient.block().isEmpty())return true;
            ItemStack held=CasterHands.held(p);
            if(!(held.getItem() instanceof FocusCaster caster))return true;
            BlockState target=caster.rememberedBlock(held);
            if(target==null || target.isAir())return true;
            BlockPos pos=recipient.block().get().getBlockPos();
            if(!ctx.level().hasChunkAt(pos))return true;
            boolean silk=ctx.state().has(SpellStats.SILK_TOUCH);int fortune=Math.max(0,Math.round(ctx.state().get(SpellStats.FORTUNE)));
            if(enqueue(ctx,p,pos,ctx.level().getBlockState(pos),target,silk,fortune,1,0,0,
                    exchange.visCost()+(silk?exchange.silkVis():0)+fortune*exchange.fortuneVis(),false))
                ctx.fx().impact(ctx.part().fx(),Vec3.atCenterOf(pos),ctx.color());
        }else if(behavior instanceof WardEffect ward) {
            if(recipient.block().isPresent())ward(ctx,p,recipient.block().get().getBlockPos(),ward.visPerBlock());
        }else if(behavior instanceof AspectStrikeEffect strike && recipient.block().isPresent()) {
            var affinity=affinity(ctx);
            if(affinity==null || affinity.block().stream().noneMatch(a->a instanceof ErodeAction))return false;
            ctx.fx().impact(affinity.fx(),recipient.position(),ctx.color());
            strike(ctx,affinity,recipient,Math.max(1,ctx.setting("power"))*power,duration(ctx,strike.defaultDuration()),ctx.state().get(SpellStats.RADIUS),true);
        }else if(behavior instanceof AspectBurstEffect burst) {
            var affinity=affinity(ctx);
            if(affinity==null || affinity.block().stream().noneMatch(a->a instanceof ErodeAction))return false;
            burst(ctx,affinity,recipient,power,burst);
        }else return false;
        return true;
    }
    private static AspectAffinity affinity(CastContext ctx) {
        return ctx.aspect().flatMap(a->a.unwrapKey()).flatMap(key->Spells.affinity(ctx.registries(),key)).orElse(null);
    }
    private static float duration(CastContext ctx,float fallback) {
        return (ctx.part().setting("duration").isPresent()?ctx.setting("duration"):fallback)*ctx.state().get(SpellStats.DURATION);
    }
    private static void burst(CastContext ctx,AspectAffinity affinity,SpellTarget target,float power,AspectBurstEffect behavior) {
        float radius=Math.min(8,ctx.setting("radius")+ctx.state().get(SpellStats.RADIUS));
        float magnitude=Math.max(1,ctx.setting("power"))*power,duration=duration(ctx,behavior.defaultDuration());Vec3 centre=target.position();
        ctx.fx().impact(affinity.fx(),centre,ctx.color());
        int points=Math.max(4,Math.round(radius*3));
        for(int i=0;i<points;i++) {
            double angle=Math.TAU*i/points;Vec3 at=centre.add(Math.cos(angle)*radius,.25,Math.sin(angle)*radius);
            ctx.fx().burst(affinity.fx(),at,at.subtract(centre).normalize().scale(.1),ctx.color());
        }
        var struck=target.entity().orElse(null);
        if(struck!=null)strike(ctx,affinity,target,magnitude,duration,radius,false);
        for(var near:SpellTargeting.livingWithin(ctx.level(),centre,radius,living->living!=struck && living!=ctx.caster())) {
            if(ctx.budget().claim(near))strike(ctx,affinity,SpellTarget.entity(near,near.getBoundingBox().getCenter().subtract(centre)),
                magnitude*behavior.falloff(),duration*behavior.falloff(),radius,false);
        }
        var ground=target.block().orElseGet(()->new BlockHitResult(centre,Direction.UP,BlockPos.containing(centre).below(),false));
        strike(ctx,affinity,new SpellTarget(ground,centre,target.direction()),magnitude,duration,radius,target.block().isPresent());
    }
    private static void strike(CastContext ctx,AspectAffinity affinity,SpellTarget target,float power,float duration,float radius,boolean admitted) {
        var action=new ActionContext(ctx,target,ctx.aspect().orElseThrow(),power,duration,radius);
        for(var step:target.entity().isPresent()?affinity.entity():affinity.block()) {
            if(step instanceof ErodeAction erode)erode(action,erode,admitted);
            else step.apply(action);
        }
    }
    private static void erode(ActionContext action,ErodeAction behavior,boolean admitted) {
        var ctx=action.cast();
        if(action.target().block().isEmpty() || !(ctx.caster() instanceof ServerPlayer p))return;
        BlockPos center=action.target().block().get().getBlockPos();float radius=Math.min(8,action.radius());int reach=(int)Math.ceil(radius),delay=0;
        float maxHardness=behavior.base()+behavior.perPower()*action.power();
        for(BlockPos pos:BlockPos.betweenClosed(center.offset(-reach,-reach,-reach),center.offset(reach,reach,reach))) {
            if(pos.distToCenterSqr(Vec3.atCenterOf(center))>radius*radius+.5 || !ctx.level().hasChunkAt(pos))continue;
            // The effect event has already admitted the original block; only additional blocks need a budget claim.
            if(!(admitted && pos.equals(center)) && !ctx.budget().claim(pos))continue;
            var source=ctx.level().getBlockState(pos);float hardness=source.getDestroySpeed(ctx.level(),pos);
            if(!source.isAir() && hardness>=0 && hardness<=maxHardness)
                enqueue(ctx,p,pos,source,null,false,0,1,0,delay++,behavior.visCost(),false);
        }
    }
    private static boolean enqueue(CastContext ctx,ServerPlayer player,BlockPos pos,BlockState source,BlockState replacement,
            boolean silk,int fortune,float strength,float durability,int delay,float cost,boolean fx) {
        if(!BlockCastPayment.authorized(player,ctx.level(),ctx.state()) || !player.mayInteract(ctx.level(),pos)
                || source.isAir() || source.getDestroySpeed(ctx.level(),pos)<0)return false;
        if(!BlockCastPayment.pay(player,ctx.state(),cost,false)){noVis(player);return false;}
        PENDING.computeIfAbsent(ctx.level(),unused->new ArrayList<>()).add(new Job(player,ctx.state(),pos.immutable(),source,replacement,
            silk,fortune,strength,durability,delay,cost,fx));return true;
    }
    private static void noVis(ServerPlayer p) {
        p.displayClientMessage(Component.translatable("weaverlib.block_work_no_vis"),true);
    }
    private static final class Job {
        final ServerPlayer player;final SpellState state;final BlockPos pos;final BlockState source,replacement;
        final boolean silk,fx;final int fortune;final float cost;final BlockWorkRules.Progress progress;
        Job(ServerPlayer player,SpellState state,BlockPos pos,BlockState source,BlockState replacement,boolean silk,int fortune,
                float strength,float durability,int delay,float cost,boolean fx) {
            this.player=player;this.state=state;this.pos=pos;this.source=source;this.replacement=replacement;this.silk=silk;
            this.fortune=fortune;this.progress=new BlockWorkRules.Progress(durability,strength,delay);this.cost=cost;this.fx=fx;
        }
        void clear(ServerLevel level){if(fx)level.destroyBlockProgress(pos.hashCode(),pos,-1);}
        boolean step(ServerLevel level) {
            if(!BlockCastPayment.authorized(player,level,state) || !level.hasChunkAt(pos) || level.getBlockState(pos)!=source
                    || !player.mayInteract(level,pos)){clear(level);return false;}
            if(progress.delayed())return true;
            if(!BlockCastPayment.pay(player,state,cost,false)){clear(level);noVis(player);return false;}
            if(fx)level.destroyBlockProgress(pos.hashCode(),pos,progress.cracks());
            if(!progress.advance())return true;
            if(replacement==null)mine(level);else swap(level);
            clear(level);return false;
        }
        private ItemStack tool(ServerLevel level) {
            ItemStack held=player.getMainHandItem(),tool=held.isCorrectToolForDrops(source)?held.copy():new ItemStack(Items.NETHERITE_PICKAXE);
            if(tool.isEmpty())tool=new ItemStack(Items.NETHERITE_PICKAXE);
            var enchantments=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            if(silk)tool.enchant(enchantments.getOrThrow(Enchantments.SILK_TOUCH),1);
            if(fortune>0)tool.enchant(enchantments.getOrThrow(Enchantments.FORTUNE),fortune);
            return tool;
        }
        private void mine(ServerLevel level) {
            if(CommonHooks.fireBlockBreak(level,player.gameMode.getGameModeForPlayer(),player,pos,source).isCanceled()
                    || level.getBlockState(pos)!=source || !BlockCastPayment.authorized(player,level,state))return;
            var entity=level.getBlockEntity(pos);ItemStack tool=tool(level);
            if(!BlockCastPayment.pay(player,state,cost,true)){noVis(player);return;}
            if(!level.removeBlock(pos,false))return;
            level.levelEvent(null,2001,pos,Block.getId(source));
            if(!player.hasInfiniteMaterials())Block.dropResources(source,level,pos,entity,player,tool);
        }
        private void swap(ServerLevel level) {
            if(source.is(replacement.getBlock()))return;
            int slot=material();
            if(!player.hasInfiniteMaterials() && slot<0){player.displayClientMessage(Component.translatable("weaverlib.exchange_no_blocks"),true);return;}
            if(EventHooks.onBlockPlace(player,BlockSnapshot.create(level.dimension(),level,pos),Direction.UP)
                    || level.getBlockState(pos)!=source || !BlockCastPayment.authorized(player,level,state))return;
            slot=material();
            if(!player.hasInfiniteMaterials() && slot<0)return;
            var drops=player.hasInfiniteMaterials()?List.<ItemStack>of():Block.getDrops(source,level,pos,level.getBlockEntity(pos),player,tool(level));
            if(!BlockCastPayment.pay(player,state,cost,true)){noVis(player);return;}
            ItemStack consumed=player.hasInfiniteMaterials()?ItemStack.EMPTY:player.getInventory().removeItem(slot,1);
            if(!player.hasInfiniteMaterials() && consumed.isEmpty())return;
            if(!level.setBlock(pos,replacement,3)) {
                if(!consumed.isEmpty() && !player.getInventory().add(consumed))player.drop(consumed,false);
                return;
            }
            if(!player.hasInfiniteMaterials()) {
                for(ItemStack drop:drops)if(!player.getInventory().add(drop))level.addFreshEntity(new EntitySpecialItem(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,drop));
            }
            Effects.bamf(level,pos).color(122/255F,165/255F,161/255F).withSound().send();
        }
        private int material() {
            for(int slot=0;slot<player.getInventory().items.size();slot++)if(player.getInventory().getItem(slot).is(replacement.getBlock().asItem()))return slot;
            return -1;
        }
    }
    private static void ward(CastContext ctx,ServerPlayer p,BlockPos pos,float perBlock) {
        var level=ctx.level();if(!level.hasChunkAt(pos) || !BlockCastPayment.authorized(p,level,ctx.state()) || !p.mayInteract(level,pos))return;
        var partner=WardHandler.partner(level.getBlockState(pos),pos);
        if(partner!=null && (!level.hasChunkAt(partner) || !p.mayInteract(level,partner)))return;
        if(WardHandler.isWarded(level,pos)) {
            if(!WardHandler.unward(level,pos,p.getUUID()))return;
            if(partner!=null)WardHandler.unward(level,partner,p.getUUID());
        }else {
            if(!WardHandler.canWard(level,pos) || partner!=null && !WardHandler.canWard(level,partner))return;
            float cost=perBlock*(partner==null?1:2);
            if(!BlockCastPayment.pay(p,ctx.state(),cost,false)){noVis(p);return;}
            if(!WardHandler.ward(level,pos,p.getUUID()))return;
            if(partner!=null && !WardHandler.ward(level,partner,p.getUUID())){WardHandler.unward(level,pos,p.getUUID());return;}
            if(!BlockCastPayment.pay(p,ctx.state(),cost,true)) {
                WardHandler.unward(level,pos,p.getUUID());if(partner!=null)WardHandler.unward(level,partner,p.getUUID());noVis(p);return;
            }
        }
        level.playSound(null,pos,TTSounds.ZAP.get(),SoundSource.BLOCKS,.25F,1);
        ctx.fx().impact(ctx.part().fx(),Vec3.atCenterOf(pos),ctx.color());
    }
    private static void tick(LevelTickEvent.Post event) {
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var work=PENDING.remove(level);if(work==null)return;
        for(Job job:work)if(job.step(level))PENDING.computeIfAbsent(level,unused->new ArrayList<>()).add(job);
    }
    private static void unload(LevelEvent.Unload event) {
        if(event.getLevel() instanceof ServerLevel level){var work=PENDING.remove(level);if(work!=null)work.forEach(j->j.clear(level));}
    }
    private static void stopping(ServerStoppingEvent event){PENDING.forEach((level,work)->work.forEach(j->j.clear(level)));PENDING.clear();}
}
