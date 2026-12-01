package dev.weaverlib.angel;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.weaverlib.WeaverLib;
import dev.weaverlib.compat.SableBindings;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Seven Seraphim invocations. All payments, damage and aura changes are server-owned. */
public final class RadiantSpells {
    private static final DeferredRegister<net.neoforged.neoforge.attachment.AttachmentType<?>> DATA=
        DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES,WeaverLib.ID);
    private static final DeferredHolder<net.neoforged.neoforge.attachment.AttachmentType<?>,net.neoforged.neoforge.attachment.AttachmentType<Float>> HURRICANE_POWER=
        DATA.register("hurricane_power",()->net.neoforged.neoforge.attachment.AttachmentType.builder(()->1F)
            .sync(net.minecraft.network.codec.ByteBufCodecs.FLOAT).build());
    private static final DeferredRegister<MobEffect> EFFECTS=DeferredRegister.create(Registries.MOB_EFFECT,WeaverLib.ID);
    private static final class Status extends MobEffect {Status(int color){super(MobEffectCategory.BENEFICIAL,color);}}
    public static final DeferredHolder<MobEffect,MobEffect> HURRICANE=EFFECTS.register("hurricane_wings",()->new Status(0xE9DFC0));
    public static final DeferredHolder<MobEffect,MobEffect> ARMOR=EFFECTS.register("holy_armor",()->new Status(0xF8D76D));
    public static final DeferredHolder<MobEffect,MobEffect> DIVINE_CURSE=EFFECTS.register("divine_curse",DivineCurse::new);
    public static final DeferredHolder<MobEffect,MobEffect> RETRIBUTIVE_SMITE=EFFECTS.register("retributive_smite",()->new Status(0xFFD780));
    private static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> SMITE_DAMAGE=
        net.minecraft.resources.ResourceKey.create(Registries.DAMAGE_TYPE,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(WeaverLib.ID,"retributive_smite"));
    private static final DeferredRegister<Block> BLOCKS=DeferredRegister.create(Registries.BLOCK,WeaverLib.ID);
    // A scheduled check removes orphaned lights after a crash/restart as well as normal expiry.
    // Fresh properties avoid vanilla Light's callbacks, which require WATERLOGGED and LEVEL states.
    private static final DeferredHolder<Block,Block> LIGHT=BLOCKS.register("holy_light",()->new Block(BlockBehaviour.Properties.of()
            .replaceable().noCollission().noOcclusion().strength(-1F,3600000F).lightLevel(s->15).noLootTable()) {
        @Override public RenderShape getRenderShape(BlockState state){return RenderShape.INVISIBLE;}
        @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){
            if(linkedLight(level,pos,null))level.scheduleTick(pos,this,20);
            else level.removeBlock(pos,false);
        }
    });
    private RadiantSpells() {}
    static void register(IEventBus bus) {
        EFFECTS.register(bus);BLOCKS.register(bus);DATA.register(bus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,RadiantSpells::reflect);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW,RadiantSpells::armor);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,RadiantSpells::projectileImpact);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,RadiantSpells::retributiveHit);
    }
    public static boolean hurricane(Player p){return p.hasEffect(HURRICANE);}
    public static double wingScale(Player p){var effect=p.getEffect(HURRICANE);return hurricane(p) && Angels.transformed(p)?1+(RadiantRules.wingScale(effect.getDuration())-1)*hurricanePower(p):1;}
    public static double hurricanePower(Player p){return p.getExistingData(HURRICANE_POWER).orElse(1F);}
    static void cast(ServerPlayer p,int spell) {
        if(spell==AngelSpellRules.BOON){boon(p);return;}
        if(spell==AngelSpellRules.CURSE){curse(p);return;}
        if(spell==AngelSpellRules.RETRIBUTIVE_SMITE) {
            if(p.hasEffect(RETRIBUTIVE_SMITE) || !AngelicCasting.pay(p,AngelSpellRules.cost(spell)))return;
            AngelicCasting.remember(p,"smite");p.addEffect(new MobEffectInstance(RETRIBUTIVE_SMITE,
                Math.max(1,(int)Math.ceil(RadiantRules.RETRIBUTIVE_TICKS*AngelicCasting.mastery(p,spell))),0,false,false,true));
            p.level().playSound(null,p,net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT,net.minecraft.sounds.SoundSource.PLAYERS,.8F,.75F);
            return;
        }
        if(spell==AngelSpellRules.HURRICANE || spell==AngelSpellRules.ARMOR) {
            var effect=spell==AngelSpellRules.HURRICANE?HURRICANE:ARMOR;
            if(p.hasEffect(effect) || !AngelicCasting.pay(p,AngelSpellRules.cost(spell)))return;
            AngelicCasting.remember(p,spell==AngelSpellRules.HURRICANE?"hurricane":"armor");
            if(spell==AngelSpellRules.HURRICANE)p.setData(HURRICANE_POWER,(float)AngelicCasting.power(p));
            int duration=Math.max(1,(int)Math.ceil((spell==AngelSpellRules.HURRICANE?RadiantRules.HURRICANE_TICKS:RadiantRules.ARMOR_TICKS)
                *AngelicCasting.mastery(p,spell)));
            p.addEffect(new MobEffectInstance(effect,duration,0,false,false));
            if(spell==AngelSpellRules.ARMOR)spawn(p,CelestialEntity.ARMOR,p,p.position(),1,RadiantRules.ARMOR_TICKS);
            return;
        }
        int role,life;Entity target=null;Vec3 at=p.position();
        switch(spell) {
            case AngelSpellRules.REFLECT -> {
                target=CelestialSpells.aim(p,32,e->!(e instanceof CelestialEntity) && !(e instanceof ChainBinding) && !(e instanceof Projectile));
                if(target==null || target==p){CelestialSpells.message(p,"Aim at another entity to shield it.");return;}
                role=CelestialEntity.REFLECT;life=RadiantRules.SHIELD_TICKS;at=target.position();
            }
            case AngelSpellRules.VIS_SINK -> {role=CelestialEntity.VIS_SINK;life=RadiantRules.SINK_TICKS;at=p.getEyePosition().add(p.getLookAngle().scale(3));}
            case AngelSpellRules.BARRICADE -> {
                role=CelestialEntity.BARRICADE;life=RadiantRules.BARRICADE_TICKS;
                var hit=p.level().clip(new ClipContext(p.getEyePosition(),p.getEyePosition().add(p.getLookAngle().scale(4)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
                at=SableBindings.global(p.level(),hit.getLocation());
                at=new Vec3(at.x,p.getY(),at.z);
            }
            case AngelSpellRules.LIGHT -> {role=CelestialEntity.LIGHT;life=RadiantRules.LIGHT_TICKS;at=orbPosition(p);}
            case AngelSpellRules.SOLAR_GATE -> {role=CelestialEntity.SOLAR_GATE;life=RadiantRules.SOLAR_TICKS;at=p.getEyePosition().add(p.getLookAngle().scale(1.5));}
            default -> {return;}
        }
        final int kind=role;final Entity recipient=target;
        if(CelestialSpells.ACTIVE.stream().anyMatch(a->!a.isRemoved() && a.role()==kind
                && (kind==CelestialEntity.REFLECT?a.target()==recipient:a.owner()==p)))return;
        var e=CelestialSpells.makeIn(p.serverLevel(),role,p,target,at,1,life);
        e.setYRot(Math.round(p.getYRot()/90)*90);e.refreshDimensions();
        if(!AngelicCasting.canPay(p,AngelSpellRules.cost(spell))){e.discard();return;}
        if(!p.serverLevel().addFreshEntity(e)){e.discard();return;}
        if(!AngelicCasting.pay(p,AngelSpellRules.cost(spell),e.power())){e.discard();return;}
        CelestialSpells.ACTIVE.add(e);
        p.level().playSound(null,p,net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT,net.minecraft.sounds.SoundSource.PLAYERS,.8F,1.1F);
    }
    private static void spawn(ServerPlayer p,int role,Entity target,Vec3 at,double size,int life){
        var e=CelestialSpells.makeIn(p.serverLevel(),role,p,target,at,size,life);
        if(p.serverLevel().addFreshEntity(e))CelestialSpells.ACTIVE.add(e);else e.discard();
    }
    private static void boon(ServerPlayer p) {
        var recorded=DivineScroll.current(p);
        double reserve=recorded==null?AngelicCasting.availableGrace(p):recorded.reserve();
        boolean transformed=recorded==null?(!GrimoireItem.angelic(p)&&Angels.transformed(p)):recorded.power()>=1;
        double graceCostMultiplier=AngelicCasting.graceCostMultiplier(p,AngelSpellRules.BOON);
        double cost=AngelicCastingRules.boonCost(reserve,transformed,graceCostMultiplier);
        if(cost<0){p.displayClientMessage(net.minecraft.network.chat.Component.translatable("weaverlib.angel.boon_insufficient",
            300*AngelicCasting.basePower(p)*graceCostMultiplier),true);return;}
        Entity aimed=DivineScroll.crouching(p)?p:CelestialSpells.aim(p,32,e->e instanceof LivingEntity);
        if(!(aimed instanceof LivingEntity target) || !target.isAlive() || target.isSpectator()) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("weaverlib.angel.boon_target"),true);return;
        }
        int duration=Math.max(1,(int)Math.ceil(AngelicCastingRules.boonTicks(reserve,transformed,graceCostMultiplier)
            *AngelicCasting.mastery(p,AngelSpellRules.BOON)));
        double mastery=AngelicCasting.mastery(p,AngelSpellRules.BOON);
        var effects=java.util.List.of(new MobEffectInstance(MobEffects.DAMAGE_BOOST,duration,amplifier(2,mastery),false,false,true),
            new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,duration,amplifier(1,mastery),false,false,true),
            new MobEffectInstance(MobEffects.REGENERATION,duration,amplifier(2,mastery),false,false,true),
            new MobEffectInstance(MobEffects.MOVEMENT_SPEED,duration,amplifier(1,mastery),false,false,true),
            new MobEffectInstance(MobEffects.DIG_SPEED,duration,amplifier(1,mastery),false,false,true)).stream().filter(effect->{
                var old=target.getEffect(effect.getEffect());
                return target.canBeAffected(effect) && (old==null || old.getAmplifier()<effect.getAmplifier()
                    || !old.isInfiniteDuration() && old.getDuration()<duration);
            }).toList();
        if(effects.isEmpty()) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("weaverlib.angel.boon_redundant"),true);return;
        }
        // Boon uses personal Grace when cast directly; a scroll has prepaid its sacrifice.
        cost=AngelItems.cost(p,cost);
        if(recorded==null){
            if(!AngelicCasting.ready(p))return;
            if(GrimoireItem.angelic(p)){if(!GrimoireItem.payGrace(p,cost,true))return;}
            else {if(Angels.energy(p)<cost)return;Angels.setEnergy(p,Angels.energy(p)-cost);DivineScroll.paid(p);}
        }
        else {if(!DivineScroll.payment(p,recorded.budget(),true))return;cost=0;}
        AngelicCasting.successfulUse(p);
        for(var effect:effects)target.addEffect(effect,p);
        p.displayClientMessage(net.minecraft.network.chat.Component.translatable("weaverlib.angel.boon_cast",
            String.format(java.util.Locale.ROOT,"%.1f",cost),target.getDisplayName()),true);
        p.level().playSound(null,target,net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,net.minecraft.sounds.SoundSource.PLAYERS,1F,1.2F);
        Vec3 at=SableBindings.global(target.level(),target.position());
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,at.x,at.y,at.z,64,
            new AngelBurst(AngelBurst.styledKind(p,AngelBurst.ANGEL_CLEANSE),at,at,1,target.getId()));
    }
    private static int amplifier(int normal, double mastery) {
        return Math.max(0,(int)Math.ceil((normal+1)*mastery)-1);
    }
    private static void curse(ServerPlayer p) {
        Entity aimed=CelestialSpells.aim(p,32,e->e instanceof LivingEntity living && Angels.canHit(p,living));
        if(!(aimed instanceof LivingEntity target)) {
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("weaverlib.angel.curse_target"),true);return;
        }
        var effect=new MobEffectInstance(DIVINE_CURSE,Math.max(1,(int)Math.ceil(RadiantRules.CURSE_TICKS
            *AngelicCasting.mastery(p,AngelSpellRules.CURSE))),0,false,false,true);
        var old=target.getEffect(DIVINE_CURSE);
        if(!target.canBeAffected(effect) || old!=null && (old.isInfiniteDuration() || old.getDuration()>=effect.getDuration()
                || DivineCurse.strength(target)>AngelicCasting.power(p)))return;
        if(!AngelicCasting.pay(p,AngelSpellRules.cost(AngelSpellRules.CURSE)))return;
        target.getPersistentData().putDouble(DivineCurse.POWER,AngelicCasting.power(p));
        target.addEffect(effect,p);
        DIVINE_CURSE.get().applyEffectTick(target,0);
        p.level().playSound(null,target,net.minecraft.sounds.SoundEvents.EVOKER_CAST_SPELL,net.minecraft.sounds.SoundSource.PLAYERS,.8F,.65F);
    }
    private static void retributiveHit(LivingDamageEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.hasEffect(RETRIBUTIVE_SMITE))return;
        DivineScroll.run(p,DivineScroll.effect(p,"smite"),()->applyRetributiveHit(p,event));
    }
    private static void applyRetributiveHit(ServerPlayer p,LivingDamageEvent.Post event) {
        if(!AngelicCasting.ready(p))return;
        Entity attacker=event.getSource().getEntity();
        if(!RadiantRules.smiteReply(p.hasEffect(RETRIBUTIVE_SMITE),event.getNewDamage(),attacker instanceof LivingEntity,
                attacker==p,event.getSource().is(SMITE_DAMAGE)))return;
        var target=(LivingEntity)attacker;
        if(target.level()!=p.level() || !Angels.canHit(p,target))return;
        Vec3 at=SableBindings.global(target.level(),target.position()),top=at.add(0,24,0);
        var roof=p.level().clip(new ClipContext(at.add(0,.1,0),top,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        top=SableBindings.global(p.level(),roof.getLocation());
        if(target.hurt(new DamageSource(p.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(SMITE_DAMAGE),p),
            (float)(AngelSpellRules.smiteDamage(AngelicCasting.rank(p))*AngelicCasting.remembered(p,"smite"))))target.igniteForSeconds(4);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(p.serverLevel(),null,at.x,at.y,at.z,96,
            new AngelBurst(AngelBurst.styledKind(AngelicCasting.rememberedTome(p,"smite"),AngelBurst.ANGEL_SMITE),top,at,AngelicCasting.rank(p),0));
        p.level().playSound(null,at.x,at.y,at.z,net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_IMPACT,net.minecraft.sounds.SoundSource.PLAYERS,1.2F,1.1F);
    }
    private static void reflect(LivingIncomingDamageEvent event) {
        if(reflectHit(event.getEntity(),event.getSource(),event.getAmount()))event.setCanceled(true);
    }
    static boolean reflectHit(Entity victim,DamageSource damage,float amount) {
        Entity source=damage.getEntity();
        if(victim.level().isClientSide || source==null || source==victim || !source.isAlive() || !Float.isFinite(amount) || amount<=0
                || damage.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        for(var shield:java.util.List.copyOf(CelestialSpells.ACTIVE)) {
            if(shield.isRemoved() || shield.role()!=CelestialEntity.REFLECT || shield.target()!=victim)continue;
            if(victim instanceof Player p && source instanceof Player other && !p.canHarmPlayer(other))return false;
            shield.discard(); // Consume before callback: reflection cannot recursively reuse this shield.
            if(damage.getDirectEntity() instanceof Projectile projectile)projectile.discard();
            source.hurt(new DamageSource(damage.typeHolder(),victim,victim),amount);
            return true;
        }
        return false;
    }
    private static void armor(LivingDamageEvent.Pre event) {
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.hasEffect(ARMOR)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || event.getNewDamage()<=0)return;
        DivineScroll.run(p,DivineScroll.effect(p,"armor"),()->{
            if(!AngelicCasting.ready(p))return;
            double power=AngelicCasting.remembered(p,"armor");
            if(AngelicCasting.payForSpell(p,AngelSpellRules.ARMOR,RadiantRules.armorCost(event.getNewDamage()),power))event.setNewDamage((float)AngelicCastingRules.armoredDamage(event.getNewDamage(),power));else p.removeEffect(ARMOR);
        });
    }
    private static void projectileImpact(ProjectileImpactEvent event) {
        if(event.getProjectile().level().isClientSide)return;
        if(event.getRayTraceResult() instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof CelestialEntity wall && wall.role()==CelestialEntity.BARRICADE) {
            event.setCanceled(true);event.getProjectile().discard();
        }
    }
    public static void hurricaneMelee(ServerPlayer p) {
        Vec3 origin=p.getEyePosition(),forward=p.getLookAngle();double range=RadiantRules.HURRICANE_RANGE;double power=hurricanePower(p);
        for(Entity target:p.level().getEntities(p,p.getBoundingBox().inflate(range),e->e.isAlive() && !e.isSpectator() && !(e instanceof CelestialEntity))) {
            if(!AngelicCasting.ready(p))break;
            Vec3 delta=target.getBoundingBox().getCenter().subtract(origin);
            if(delta.lengthSqr()>range*range || delta.normalize().dot(forward)<.05 || !p.hasLineOfSight(target))continue;
            if(target instanceof LivingEntity living && !Angels.canHit(p,living))continue;
            var damage=p.damageSources().playerAttack(p);
            if(!(target instanceof LivingEntity) && reflectHit(target,damage,(float)(5*power)))continue;
            target.hurt(damage,(float)(5*power));
            Vec3 gust=delta.normalize().scale(2.8*power).add(0,.7*power,0);
            target.setDeltaMovement(target.getDeltaMovement().add(gust));target.hurtMarked=true;
            if(target instanceof ServerPlayer player)player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
        }
        if(AngelicCasting.ready(p))SableBindings.gust(p,range,power);
    }
    static void tick(CelestialEntity e,ServerPlayer p) {
        switch(e.role()) {
            case CelestialEntity.REFLECT -> {if(e.target()==null || !e.target().isAlive() || e.target().isSpectator())e.discard();else e.setPos(e.target().position());}
            case CelestialEntity.ARMOR -> {if(!p.hasEffect(ARMOR))e.discard();else e.setPos(p.position());}
            case CelestialEntity.VIS_SINK -> {if((int)e.age(0)%20==1)pushVis((ServerLevel)e.level(),e.blockPosition(),e.power());}
            case CelestialEntity.LIGHT -> {e.setPos(orbPosition(p));updateLight(e);}
            case CelestialEntity.BARRICADE -> {
                e.refreshDimensions();
                // Swept segments catch fast projectiles even if they crossed the whole thin wall between ticks.
                for(Projectile shot:e.level().getEntitiesOfClass(Projectile.class,e.getBoundingBox().inflate(8))) {
                    Vec3 from=new Vec3(shot.xo,shot.yo,shot.zo),to=shot.position().add(shot.getDeltaMovement());
                    if(e.getBoundingBox().inflate(.15).contains(from) || e.getBoundingBox().inflate(.15).clip(from,to).isPresent())shot.discard();
                }
            }
            case CelestialEntity.SOLAR_GATE -> solar(e,p);
            default -> {}
        }
    }
    private static Vec3 orbPosition(ServerPlayer p) {
        double angle=Math.toRadians(p.getYRot());return p.getEyePosition().add(Math.cos(angle)*.85,.45,Math.sin(angle)*.85);
    }
    private static boolean linkedLight(ServerLevel level,BlockPos pos,CelestialEntity excluded) {
        return CelestialSpells.ACTIVE.stream().anyMatch(a->a!=excluded && !a.isRemoved() && a.level()==level
            && a.role()==CelestialEntity.LIGHT && pos.equals(a.lightPos));
    }
    static void clearLight(CelestialEntity e) {
        if(e.lightPos==null || !(e.level() instanceof ServerLevel level))return;
        if(level.hasChunkAt(e.lightPos) && level.getBlockState(e.lightPos).is(LIGHT.get()) && !linkedLight(level,e.lightPos,e))level.removeBlock(e.lightPos,false);
        e.lightPos=null;
    }
    private static void updateLight(CelestialEntity e) {
        var level=(ServerLevel)e.level();BlockPos pos=e.blockPosition();
        if(pos.equals(e.lightPos))return;
        clearLight(e);
        if(!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos))return;
        if(level.getBlockState(pos).isAir())level.setBlockAndUpdate(pos,LIGHT.get().defaultBlockState());
        if(level.getBlockState(pos).is(LIGHT.get())){e.lightPos=pos;level.scheduleTick(pos,LIGHT.get(),20);}
    }
    static void pushVis(ServerLevel level,BlockPos center,double power) {
        var receivers=new ArrayList<BlockPos>();int cx=center.getX()>>4,cz=center.getZ()>>4;
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)if(Math.max(Math.abs(dx),Math.abs(dz))==2) {
            BlockPos pos=new BlockPos((cx+dx)*16+8,center.getY(),(cz+dz)*16+8);
            if(level.hasChunkAt(pos) && AuraHelper.getVis(level,pos)<32766)receivers.add(pos);
        }
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++) {
            BlockPos source=new BlockPos((cx+dx)*16+8,center.getY(),(cz+dz)*16+8);
            if(!level.hasChunkAt(source))continue;
            // Thaumaturge permits pushed vis above its equilibrium base, up to its real 32766 pool limit.
            double[] room=receivers.stream().mapToDouble(pos->Math.max(0,32766-AuraHelper.getVis(level,pos))).toArray();
            double[] spread=RadiantRules.distribution(AuraHelper.getVis(level,source)*power,room);
            for(int i=0;i<receivers.size();i++) {
                BlockPos dest=receivers.get(i);float amount=(float)spread[i];
                if(amount<=0)continue;
                float drained=AuraHelper.drainVis(level,source,amount,false),before=AuraHelper.getVis(level,dest);
                if(drained<=0)continue;
                AuraHelper.addVis(level,dest,drained);
                float accepted=Math.max(0,AuraHelper.getVis(level,dest)-before);
                if(accepted<drained)AuraHelper.addVis(level,source,drained-accepted);
            }
        }
    }
    private static void solar(CelestialEntity e,ServerPlayer p) {
        Vec3 from=e.position(),forward=p.getLookAngle();
        double range=RadiantRules.SOLAR_RANGE*e.power();
        var hit=p.level().clip(new ClipContext(from,from.add(forward.scale(range)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        Vec3 to=SableBindings.global(p.level(),hit.getLocation());
        e.setYRot(p.getYRot());e.setXRot(p.getXRot());e.beamLength(from.distanceTo(to));
        if((int)e.age(0)%10!=1)return;
        for(LivingEntity target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,to).inflate(1.4),t->Angels.canHit(p,t))) {
            Vec3 middle=target.getBoundingBox().getCenter();double along=middle.subtract(from).dot(forward);
            if(along<0 || along>from.distanceTo(to) || middle.distanceToSqr(from.add(forward.scale(along)))>Math.pow(.8+target.getBbWidth()*.5,2))continue;
            Vec3 obstruction=p.level().clip(new ClipContext(from,middle,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p)).getLocation();
            if(SableBindings.global(p.level(),obstruction).distanceToSqr(middle)>.01)continue;
            if(e.isRemoved() || !AngelicCasting.ready(p))break;
            if(target.hurt(CelestialSpells.damage(p,"celestial_fire"),(float)(6*e.power())))target.igniteForSeconds(4);
        }
    }
    static void endForm(ServerPlayer p){if(DivineScroll.effect(p,"hurricane")==null)p.removeEffect(HURRICANE);if(DivineScroll.effect(p,"armor")==null)p.removeEffect(ARMOR);}
}
