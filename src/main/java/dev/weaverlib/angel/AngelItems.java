package dev.weaverlib.angel;

import dev.weaverlib.WeaverLib;
import dev.weaverlib.compat.CurioInscriptions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Angel equipment uses only active Curios slots; duplicate pieces never multiply bonuses. */
public final class AngelItems {
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems(WeaverLib.ID);
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks(WeaverLib.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES=DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE,WeaverLib.ID);
    public static final DeferredHolder<Block,SunstoneBlock> SUNSTONE_BLOCK=BLOCKS.register("sunstone",()->new SunstoneBlock(BlockBehaviour.Properties.of().strength(.4F).sound(SoundType.GLASS).noOcclusion().lightLevel(s->s.getValue(SunstoneBlock.CHARGE)*3)));
    public static final DeferredHolder<BlockEntityType<?>,BlockEntityType<SunstoneBlock.Charging>> CHARGING=BLOCK_ENTITIES.register("sunstone",()->BlockEntityType.Builder.of(SunstoneBlock.Charging::new,SUNSTONE_BLOCK.get()).build(null));
    public static final DeferredHolder<Item,SunstoneItem> SUNSTONE=ITEMS.register("sun_stone",()->new SunstoneItem(true));
    public static final DeferredHolder<Item,SunstoneItem> UNCHARGED=ITEMS.register("uncharged_sunstone",()->new SunstoneItem(false));
    public static final DeferredHolder<Item,DivineScroll> SCROLL=ITEMS.register("divine_scroll",()->new DivineScroll(new Item.Properties().stacksTo(1)));
    public static final DeferredHolder<Item,GrimoireItem> GRIMOIRE=ITEMS.register("grimoire",()->new GrimoireItem(new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredHolder<Item,Item> HALO=ITEMS.register("angels_halo",()->new Jewelry(false));
    public static final DeferredHolder<Item,Item> AMULET=ITEMS.register("sunstone_amulet",()->new Jewelry(true));
    private static final String STORED="weaverlib_amulet_grace", CAPACITY="weaverlib_amulet_capacity";
    private AngelItems() {}
    static void register(IEventBus bus){BLOCKS.register(bus);BLOCK_ENTITIES.register(bus);ITEMS.register(bus);bus.addListener(AngelItems::creative);DivineScroll.register();GrimoireItem.register();GrimoireSpeech.register();}
    private static void creative(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey()==net.minecraft.world.item.CreativeModeTabs.INGREDIENTS){e.accept(UNCHARGED.get());e.accept(SUNSTONE.get());}
        if(e.getTabKey()==net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES){e.accept(SCROLL.get());e.accept(HALO.get());e.accept(AMULET.get());e.accept(GRIMOIRE.get());}
    }
    public static ItemStack equipped(Player p,Item item){return WeaverLib.hasCurios()?CurioInscriptions.find(p,s->s.is(item)):ItemStack.EMPTY;}
    public static boolean halo(Player p){return !equipped(p,HALO.get()).isEmpty();}
    public static double cost(Player p,double base){return DivineItemRules.graceCost(base,halo(p));}
    static ItemStack amulet(ServerPlayer p){return equipped(p,AMULET.get());}
    private static double finite(double n){return Double.isFinite(n)?Math.max(0,n):0;}
    public static double stored(ItemStack stack){var t=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();return Math.min(finite(t.getDouble(STORED)),finite(t.getDouble(CAPACITY)));}
    static void setStored(ItemStack stack,double value,double capacity){var t=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();t.putDouble(CAPACITY,finite(capacity));t.putDouble(STORED,Math.min(finite(value),finite(capacity)));stack.set(DataComponents.CUSTOM_DATA,CustomData.of(t));}
    static void regenerate(ServerPlayer p,boolean transformed,boolean sunlight,double tear){
        if(Angels.rank(p)==0 || !p.isAlive() || p.isSpectator() || dev.weaverlib.PaladinRestrictions.blocked(p))return;
        ItemStack amulet=amulet(p);boolean has=!amulet.isEmpty();
        double capacity=DivineItemRules.amuletCapacity(AngelEnergy.capacity(Angels.rank(p)));
        if(has){var tag=amulet.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();if(tag.getDouble(CAPACITY)!=capacity)setStored(amulet,stored(amulet),capacity);}
        boolean fullSun=transformed && (sunlight || tear>0);
        // Human guise retains its normal lack of solar regeneration. The amulet grants shade regeneration.
        double gain=fullSun?DivineItemRules.regeneration(AngelEnergy.sunlightPerSecond(Angels.rank(p))*(1+tear),halo(p),true,has)/20
            :!sunlight && has?DivineItemRules.regeneration(AngelEnergy.sunlightPerSecond(Angels.rank(p)),halo(p),false,true)/20:0;
        if(gain<=0)return;
        double before=Angels.energy(p),room=AngelEnergy.capacity(Angels.rank(p))-before,personal=Math.min(room,gain);
        if(personal>0)Angels.setEnergy(p,before+personal);
        if(has && gain>personal && stored(amulet)<capacity)setStored(amulet,stored(amulet)+gain-personal,capacity);
    }
    static List<AngelPayment.Store> fuel(ServerPlayer p,double conversion){
        var stores=new ArrayList<AngelPayment.Store>();var amulet=amulet(p);
        if(!amulet.isEmpty() && Angels.rank(p)>0){double capacity=DivineItemRules.amuletCapacity(AngelEnergy.capacity(Angels.rank(p)));double initial=Math.min(stored(amulet),capacity);
            stores.add(new AngelPayment.Store(){double staged;public double available(){return initial*conversion;}public boolean stage(double amount){staged=amount/conversion;return staged<=initial+1e-9;}public void commit(){setStored(amulet,initial-staged,capacity);}});
        }
        return stores;
    }
    private static final class Jewelry extends Item {
        private final boolean amulet;
        Jewelry(boolean amulet){super(new Item.Properties().stacksTo(1));this.amulet=amulet;}
        @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
            if(amulet){var t=s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();lines.add(Component.translatable("weaverlib.angel.amulet_charge",String.format(java.util.Locale.ROOT,"%.1f",stored(s)),String.format(java.util.Locale.ROOT,"%.0f",t.getDouble(CAPACITY))));lines.add(Component.translatable("weaverlib.angel.amulet_hint"));}
            else lines.add(Component.translatable("weaverlib.angel.halo_hint"));
        }
    }
}
