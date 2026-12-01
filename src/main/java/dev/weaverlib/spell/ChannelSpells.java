package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellSummary;
import com.leclowndu93150.thaumaturge.api.spell.event.SpellNodeEvent;
import com.leclowndu93150.thaumaturge.api.transaction.Transaction;
import dev.weaverlib.WarpUnlock;
import dev.weaverlib.WeaverLib;
import dev.weaverlib.rune.FocusComponent;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A timed casting style: each native pulse starts from the caster's current position and aim. */
public final class ChannelSpells {
    private static final DeferredRegister<AttachmentType<?>> DATA=DeferredRegister.create(
        net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES,WeaverLib.ID);
    private static final DeferredHolder<AttachmentType<?>,AttachmentType<Session>> SESSION=
        DATA.register("timed_channel",()->AttachmentType.builder(Session::new).build());
    public record View(long started,long ends,boolean charged) {
        public static final View NONE=new View(-1,-1,false);
        public boolean active(){return ends>=0;}
    }
    private static final StreamCodec<io.netty.buffer.ByteBuf,View> CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_LONG,View::started,ByteBufCodecs.VAR_LONG,View::ends,ByteBufCodecs.BOOL,View::charged,View::new);
    private static final DeferredHolder<AttachmentType<?>,AttachmentType<View>> VIEW=DATA.register("timed_channel_view",
        ()->AttachmentType.builder(()->View.NONE).sync((holder,player)->holder==player,CODEC).build());
    private ChannelSpells() {}
    static void register(IEventBus bus) {
        DATA.register(bus);
        NeoForge.EVENT_BUS.addListener(ChannelSpells::tick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ChannelSpells::origin);
        NeoForge.EVENT_BUS.addListener(ChannelSpells::logout);
        NeoForge.EVENT_BUS.addListener(ChannelSpells::dimension);
    }
    public static View view(Player p){return p.getExistingData(VIEW).orElse(View.NONE);}
    public static boolean active(ServerPlayer p){return p.hasData(SESSION);}
    public static boolean marked(Spell spell){return spell.nodes().stream().anyMatch(n->n.part().equals(FocusComponent.named("channel").key()));}
    public static boolean start(ServerPlayer p,Spell spell,ItemStack source,SpellSummary summary) {
        var marker=spell.nodes().stream().filter(n->n.part().equals(FocusComponent.named("channel").key())).findFirst();
        if(marker.isEmpty())return false;
        int duration=ChannelRules.ticks(marker.get().settings().getOrDefault("duration",3));
        boolean charged=marker.get().settings().getOrDefault("mode",0)==1;
        var inscription=Inscriptions.get(source);var id=inscription==null?null:inscription.id();
        boolean grimoireFuel=dev.weaverlib.angel.GrimoireItem.weaving(p);
        clear(p);EternalSpells.clear(p);
        long now=p.serverLevel().getGameTime();
        p.setData(SESSION,new Session(p.serverLevel(),spell,summary,id,now,now+duration,charged,grimoireFuel));
        p.setData(VIEW,new View(now,now+duration,charged));
        p.displayClientMessage(Component.translatable(charged?"weaverlib.channel_charging":"weaverlib.channel_started",duration/20),true);
        return true;
    }
    private static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var s=p.getExistingData(SESSION).orElse(null);if(s==null)return;
        if(s.spell==null || !p.isAlive() || p.isSpectator() || p.isSleeping() || p.serverLevel()!=s.level
                || s.source==null && !WarpUnlock.check(p,false)
                || s.grimoireFuel && !dev.weaverlib.angel.GrimoireItem.weaving(p)) {clear(p);return;}
        ItemStack source=s.source==null?ItemStack.EMPTY:Inscriptions.find(p,s.source);
        if(s.source!=null && (source.isEmpty() || Inscriptions.get(source).spell().left().filter(s.spell::equals).isEmpty())) {
            fail(p,"weaverlib.inscription_eternal_no_vis");return;
        }
        long now=s.level.getGameTime();
        if(s.charged) {
            if(now<s.ends)return;
            int elapsed=(int)(s.ends-s.started);
            if(!ChannelRules.chargedReady(elapsed,s.summary.chargeTicks())){fail(p,"weaverlib.channel_undercharged");return;}
            emit(p,s,source,ChannelRules.chargedPower(elapsed,s.summary.chargeTicks()),ChannelRules.chargedCost(elapsed,s.summary.chargeTicks()));
            if(p.getExistingData(SESSION).orElse(null)==s) {
                com.leclowndu93150.thaumaturge.content.casters.CasterManager.setCooldown(p,s.summary.cooldown()/2);
                clear(p);
            }
            return;
        }
        if(now>=s.next && s.next<=s.ends) {
            int interval=ChannelRules.interval(s.summary.pulseInterval());
            if(!emit(p,s,source,ChannelRules.channelPower(interval),ChannelRules.share(interval)))return;
            if(p.getExistingData(SESSION).orElse(null)==s)s.next=now+interval;
        }
        if(now>=s.ends && p.getExistingData(SESSION).orElse(null)==s)clear(p);
    }
    private static boolean emit(ServerPlayer p,Session s,ItemStack source,float power,float share) {
        if(!dev.weaverlib.WarpComponents.check(p,s.spell,s.source!=null,true)){clear(p);return false;}
        Spell spell=s.source==null?s.spell:Inscriptions.get(source).spell().left().orElseThrow();
        var pre=com.leclowndu93150.thaumaturge.content.spell.engine.SpellEngine.firePre(p,source,spell,power,s.summary.vis()*share);
        if(pre.isCanceled() || !Float.isFinite(pre.power()) || pre.power()<=0 || !Float.isFinite(pre.visCost()) || pre.visCost()<0) {
            fail(p,"weaverlib.channel_interrupted");return false;
        }
        if(!pay(p,s,s.source,pre.visCost())) {
            fail(p,s.source==null?"weaverlib.eternal_no_vis":"weaverlib.inscription_eternal_no_vis");return false;
        }
        if(s.source==null && !s.warpAwarded){WarpCasting.addCastingWarp(p,s.summary.complexity());s.warpAwarded=true;}
        s.emitting=true;
        try{WarpCasting.execute(p,source,spell,pre.power());}finally{s.emitting=false;}
        return p.getExistingData(SESSION).orElse(null)==s;
    }
    private static boolean pay(ServerPlayer p,Session s,UUID source,float normalCost) {
        if(source!=null)return Inscriptions.payContinuation(p,source,normalCost);
        float cost=WarpCasting.runeVisCost(normalCost);if(!Float.isFinite(cost))return false;
        if(p.isCreative())return true;
        if(s.grimoireFuel)return dev.weaverlib.angel.GrimoireItem.payVis(p,cost);
        try(Transaction payment=Transaction.openRoot()) {
            if(AuraHelper.drainVis(p.serverLevel(),p.blockPosition(),cost,payment)<cost)return false;
            payment.commit();return true;
        }
    }
    private static void origin(SpellNodeEvent event) {
        if(!event.context().partKey().equals(Spell.ORIGIN) || !(event.context().caster() instanceof ServerPlayer p))return;
        var s=p.getExistingData(SESSION).orElse(null);if(s!=null && s.emitting)s.cast=event.context().castId();
    }
    static boolean stopUnpaidLeap(ServerPlayer p,UUID cast) {
        var s=p.getExistingData(SESSION).orElse(null);if(s==null || !cast.equals(s.cast))return false;
        fail(p,s.source==null?"weaverlib.eternal_no_vis":"weaverlib.inscription_eternal_no_vis");return true;
    }
    public static void clear(ServerPlayer p) {
        p.removeData(SESSION);if(view(p).active())p.setData(VIEW,View.NONE);
    }
    public static void clearWoven(ServerPlayer p) {
        var session=p.getExistingData(SESSION).orElse(null);
        if(session!=null && session.source==null)clear(p);
    }
    public static boolean halt(ServerPlayer p) {
        if(!active(p))return false;clear(p);p.displayClientMessage(Component.translatable("weaverlib.channel_halted"),true);return true;
    }
    private static void fail(ServerPlayer p,String key){clear(p);p.displayClientMessage(Component.translatable(key),true);}
    private static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    private static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p)clear(p);}
    private static final class Session {
        final ServerLevel level;final Spell spell;final SpellSummary summary;final UUID source;final long started,ends;final boolean charged,grimoireFuel;
        long next;UUID cast;boolean emitting,warpAwarded;
        Session(){this(null,null,null,null,0,0,false,false);}
        Session(ServerLevel level,Spell spell,SpellSummary summary,UUID source,long started,long ends,boolean charged,boolean grimoireFuel) {
            this.level=level;this.spell=spell;this.summary=summary;this.source=source;this.started=started;this.ends=ends;this.charged=charged;
            this.grimoireFuel=grimoireFuel;
            this.next=started+(summary==null?4:ChannelRules.interval(summary.pulseInterval()));
        }
    }
}
