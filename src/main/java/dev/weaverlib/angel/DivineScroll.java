package dev.weaverlib.angel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A recorded invocation carries its original potency, never the recorder's identity or targets. */
public final class DivineScroll extends Item {
    private static final String KEY="weaverlib_divine_spell";
    public record Stored(int spell,int rank,double power,double reserve,double budget) {
        CompoundTag save(){var t=new CompoundTag();t.putInt("Spell",spell);t.putInt("Rank",rank);t.putDouble("Power",power);t.putDouble("Reserve",reserve);t.putDouble("Budget",budget);return t;}
        static Stored read(CompoundTag t){int spell=t.getInt("Spell"),rank=t.getInt("Rank");double power=t.getDouble("Power"),reserve=t.getDouble("Reserve"),budget=t.getDouble("Budget");return DivineItemRules.validScroll(spell,rank,power,reserve,budget)?new Stored(spell,rank,power,reserve,budget):null;}
    }
    private static final class Scope {final ServerPlayer player;final Stored stored;final boolean continuation;boolean paid,repeatInput;Scope(ServerPlayer p,Stored s,boolean c){player=p;stored=s;continuation=c;}}
    private static final ThreadLocal<Scope> CURRENT=new ThreadLocal<>();
    private record Pending(Stored stored,AngelSpells.State state,ServerLevel level) {}
    private static final Map<UUID,java.util.ArrayList<Pending>> PENDING=new HashMap<>();
    private record Offered(Stored stored,long until) {}
    private static final Map<UUID,Offered> OFFERS=new HashMap<>();
    DivineScroll(Properties p){super(p);}
    static void register(){NeoForge.EVENT_BUS.addListener(DivineScroll::tick);NeoForge.EVENT_BUS.addListener(DivineScroll::logout);NeoForge.EVENT_BUS.addListener(DivineScroll::stop);}
    public static Stored get(ItemStack stack){return stack.is(AngelItems.SCROLL.get())?Stored.read(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getCompound(KEY)):null;}
    static Stored current(ServerPlayer p){Scope s=CURRENT.get();return s!=null && s.player==p?s.stored:null;}
    static boolean active(ServerPlayer p){return current(p)!=null;}
    static void paid(ServerPlayer p){Scope s=CURRENT.get();if(s!=null && s.player==p)s.paid=true;}
    static boolean payment(ServerPlayer p,double base,boolean commit){Scope s=CURRENT.get();if(s==null || s.player!=p || s.stored==null)return false;if(!Double.isFinite(base) || base<0 || !s.continuation && base>s.stored.budget()+1e-8)return false;if(commit)s.paid=true;return true;}
    static <T>T with(ServerPlayer p,Stored stored,boolean continuation,Supplier<T> action){Scope old=CURRENT.get();CURRENT.set(new Scope(p,stored,continuation));try{return action.get();}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}}
    static void run(ServerPlayer p,Stored stored,Runnable action){with(p,stored,true,()->{action.run();return null;});}
    static boolean crouching(ServerPlayer p){Scope s=CURRENT.get();return p.isShiftKeyDown() || s!=null && s.player==p && s.repeatInput;}
    static boolean cast(ServerPlayer p,AngelSpells.State state,int spell,long now,boolean repeat){return with(p,null,false,()->{CURRENT.get().repeatInput=repeat;AngelSpells.cast(p,state,spell,now);return CURRENT.get().paid;});}
    public static boolean blankHeld(Player p){for(var hand:InteractionHand.values()){var s=p.getItemInHand(hand);if(s.is(AngelItems.SCROLL.get()) && get(s)==null)return true;}return false;}
    static boolean capture(ServerPlayer p,int code,int spell){
        ItemStack blank=ItemStack.EMPTY;
        for(InteractionHand hand:InteractionHand.values()){ItemStack s=p.getItemInHand(hand);if(s.is(AngelItems.SCROLL.get()) && get(s)==null){blank=s;break;}}
        if(blank.isEmpty())return false;
        double reserve=Angels.energy(p),power=AngelicCasting.power(p),budget=AngelSpellRules.cost(spell);
        // Variable-cost effects record a paid budget. Later targets cannot exceed it.
        budget=CelestialSpells.scrollBudget(p,spell,budget);
        if(spell==AngelSpellRules.FORGE)budget=AngelSpellRules.cost(spell); // One item per stored forge.
        if(spell==AngelSpellRules.BOON){if(reserve<300*power){message(p,"weaverlib.angel.boon_insufficient",300*power);return true;}budget=reserve;}
        Stored stored=new Stored(spell,Angels.rank(p),power,reserve,budget);
        double cost=DivineItemRules.scrollCost(budget*power);
        if(!AngelFuel.pay(p,cost,true)){message(p,"weaverlib.angel.scroll_insufficient",String.format(java.util.Locale.ROOT,"%.1f",AngelItems.cost(p,cost)));return true;}
        var t=blank.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();t.put(KEY,stored.save());blank.set(DataComponents.CUSTOM_DATA,CustomData.of(t));
        p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
        p.level().playSound(null,p,net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE,net.minecraft.sounds.SoundSource.PLAYERS,.8F,1.3F);
        message(p,"weaverlib.angel.scroll_recorded",Component.translatable(AngelSpellRules.key(spell)));return true;
    }
    @Override public InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level,Player player,InteractionHand hand){
        ItemStack stack=player.getItemInHand(hand);Stored stored=get(stack);if(stored==null)return InteractionResultHolder.pass(stack);
        if(player instanceof ServerPlayer p){
            if(!p.isAlive() || p.isSpectator() || p.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
            p.getCooldowns().addCooldown(this,10);
            var state=new AngelSpells.State();
            boolean success=with(p,stored,false,()->{AngelSpells.cast(p,state,stored.spell(),p.serverLevel().getGameTime());return CURRENT.get().paid;});
            if(!success){message(p,"weaverlib.angel.scroll_no_cast");return InteractionResultHolder.fail(stack);}
            // A scroll is a consumable even for creative users: one stored cast is one use.
            stack.shrink(1);p.getInventory().setChanged();p.inventoryMenu.broadcastChanges();
            for(int code=0;code<27;code++)if(AngelSpellRules.spell(code,Angels.rank(p))==stored.spell()){Angels.data(p).putInt("LastInvocation",code+1);break;}
            if(state.healing>=0 || !state.waves.isEmpty())PENDING.computeIfAbsent(p.getUUID(),id->new java.util.ArrayList<>()).add(new Pending(stored,state,p.serverLevel()));
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    static void rememberEffect(ServerPlayer p,String name){Stored stored=current(p);var t=Angels.data(p);if(stored==null)t.remove("Scroll_"+name);else t.put("Scroll_"+name,stored.save());}
    public static boolean hasEffectSource(ServerPlayer p,String name){return effect(p,name)!=null;}
    static Stored effect(ServerPlayer p,String name){return Stored.read(Angels.data(p).getCompound("Scroll_"+name));}
    static void offer(UUID token,ServerPlayer p){Stored s=current(p);if(s!=null){OFFERS.put(token,new Offered(s,p.server.getTickCount()+600));paid(p);}}
    static Stored claimOffer(UUID token){var offered=OFFERS.remove(token);return offered==null?null:offered.stored();}
    private static void tick(ServerTickEvent.Post e){
        OFFERS.values().removeIf(offer->e.getServer().getTickCount()>offer.until());
        for(var entry:List.copyOf(PENDING.entrySet())){
            var p=e.getServer().getPlayerList().getPlayer(entry.getKey());
            for(var pending:List.copyOf(entry.getValue())){
                if(p==null || !p.isAlive() || p.isSpectator() || p.serverLevel()!=pending.level){pending.state.clear();entry.getValue().remove(pending);continue;}
                run(p,pending.stored,()->AngelSpells.tick(p,pending.state,p.serverLevel().getGameTime()));
                if(pending.state.healing<0 && pending.state.waves.isEmpty())entry.getValue().remove(pending);
            }
            if(entry.getValue().isEmpty())PENDING.remove(entry.getKey());
        }
    }
    private static void logout(PlayerEvent.PlayerLoggedOutEvent e){var old=PENDING.remove(e.getEntity().getUUID());if(old!=null)old.forEach(pending->pending.state.clear());}
    private static void stop(ServerStoppingEvent e){PENDING.clear();OFFERS.clear();CURRENT.remove();}
    private static void message(ServerPlayer p,String key,Object...args){p.displayClientMessage(Component.translatable(key,args),true);}
    @Override public boolean isFoil(ItemStack stack){return get(stack)!=null;}
    @Override public void appendHoverText(ItemStack stack,TooltipContext c,List<Component> lines,TooltipFlag f){Stored s=get(stack);if(s==null)lines.add(Component.translatable("weaverlib.angel.scroll_blank"));else{lines.add(Component.translatable(AngelSpellRules.key(s.spell())));lines.add(Component.translatable("weaverlib.angel.scroll_strength",(int)Math.round(s.power()*100)));lines.add(Component.translatable("weaverlib.angel.scroll_filled"));}}
}
