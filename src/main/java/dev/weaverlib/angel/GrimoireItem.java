package dev.weaverlib.angel;

import dev.weaverlib.WeaverLib;
import com.leclowndu93150.thaumaturge.api.items.ChargeDisplay;
import com.leclowndu93150.thaumaturge.api.items.ChargeProfile;
import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.EventPriority;

/** The chained sentient book that mediates access to Weaver and angel spell systems. */
public final class GrimoireItem extends Item {
    private static final String ROOT = "weaverlib_grimoire";
    private static final String UNCHAINED = "Unchained";
    private static final String MODE = "Mode";
    private static final String GRACE = "Grace";
    private static final String WANDER_STARTED = "WanderStarted";
    private static final String WANDER_BASE_DURATION = "WanderBaseDuration";
    private static final String WANDER_ID = "WanderId";
    private static final String DEATH_ESCROW = "weaverlib_grimoire_death_escrow";
    public static final double GRACE_CAPACITY=750;
    public static final int VIS_CAPACITY=300;
    private static final ChargeProfile VIS_PROFILE=new ChargeProfile(VIS_CAPACITY,ChargeDisplay.NEVER);
    public static final String WEAVING = "weaving";
    public static final String ANGELIC = "angelic";
    private record BookLocation(List<ItemStack> inventory,int slot,boolean cursor) {}

    public GrimoireItem(Properties properties) {
        super(properties.stacksTo(1)
            .component(TTDataComponents.RECHARGEABLE.get(),VIS_PROFILE)
            .component(TTDataComponents.CHARGE.get(),0));
    }

    public static void register(){
        NeoForge.EVENT_BUS.addListener(GrimoireItem::playerTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,GrimoireItem::playerDeath);
        NeoForge.EVENT_BUS.addListener(GrimoireItem::playerClone);
        GrimoireWander.register();
    }

    public static boolean isGrimoire(ItemStack stack){
        return !stack.isEmpty() && stack.is(AngelItems.GRIMOIRE.get());
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack stack,Player player){
        return false;
    }

    @Override
    @Deprecated
    public boolean canFitInsideContainerItems(){
        return false;
    }

    /** The sentient Grimoire leaves a dying bearer and chooses a new player with room. */
    private static void playerDeath(LivingDeathEvent event){
        if(event.isCanceled() || !(event.getEntity() instanceof ServerPlayer bearer))return;
        BookLocation location=findBook(bearer);
        if(location==null)return;
        ItemStack book=location.cursor()?bearer.containerMenu.getCarried():location.inventory().get(location.slot());
        if(GrimoireSpeech.isWhitelisted(bearer.getUUID())){
            Tag serialized=book.saveOptional(bearer.registryAccess());
            if(serialized instanceof CompoundTag saved)bearer.getPersistentData().put(DEATH_ESCROW,saved.copy());
            clearBearerBook(bearer,location);
            return;
        }
        if(transferToRandomPlayer(bearer,location)!=null)return;

        // Retain the only copy for respawn recovery if no online player has room.
        Tag serialized=book.saveOptional(bearer.registryAccess());
        if(serialized instanceof CompoundTag saved)bearer.getPersistentData().put(DEATH_ESCROW,saved.copy());
        clearBearerBook(bearer,location);
    }

    private static ServerPlayer transferToRandomPlayer(ServerPlayer bearer,BookLocation location){
        ItemStack book=location.cursor()?bearer.containerMenu.getCarried():location.inventory().get(location.slot());
        List<ServerPlayer> candidates=new ArrayList<>(bearer.server.getPlayerList().getPlayers());
        candidates.removeIf(player->player==bearer || !player.isAlive() || player.isSpectator()
            || findBook(player)!=null || GrimoireWander.exceedsAnimaLimit(player.getUUID()));
        Collections.shuffle(candidates);
        for(ServerPlayer recipient:candidates){
            ItemStack offered=book.copy();
            GrimoireWander.startCycle(offered,bearer.server.overworld().getGameTime());
            recipient.getInventory().add(offered);
            if(!offered.isEmpty())continue;
            recipient.getInventory().setChanged();
            recipient.containerMenu.broadcastChanges();
            clearBearerBook(bearer,location);
            return recipient;
        }
        return null;
    }

    private static BookLocation findBook(ServerPlayer player){
        for(List<ItemStack> slots:List.of(player.getInventory().items,player.getInventory().armor,
                player.getInventory().offhand)){
            for(int i=0;i<slots.size();i++)if(isGrimoire(slots.get(i)))return new BookLocation(slots,i,false);
        }
        return isGrimoire(player.containerMenu.getCarried())
            ?new BookLocation(List.of(),-1,true):null;
    }

    private static void clearBearerBook(ServerPlayer bearer,BookLocation location){
        if(location.cursor())bearer.containerMenu.setCarried(ItemStack.EMPTY);
        else location.inventory().set(location.slot(),ItemStack.EMPTY);
        bearer.getInventory().setChanged();
    }

    private static void playerClone(PlayerEvent.Clone event){
        if(!event.isWasDeath() || !(event.getOriginal() instanceof ServerPlayer original)
                || !(event.getEntity() instanceof ServerPlayer replacement))return;
        CompoundTag saved=original.getPersistentData();
        if(saved.contains(DEATH_ESCROW,CompoundTag.TAG_COMPOUND)){
            replacement.getPersistentData().put(DEATH_ESCROW,saved.getCompound(DEATH_ESCROW).copy());
            saved.remove(DEATH_ESCROW);
        }
    }

    private static void recoverDeathEscrow(ServerPlayer player){
        CompoundTag saved=player.getPersistentData();
        if(!saved.contains(DEATH_ESCROW,CompoundTag.TAG_COMPOUND))return;
        if(findBook(player)!=null){
            saved.remove(DEATH_ESCROW);
            return;
        }
        ItemStack escrow=ItemStack.parseOptional(player.registryAccess(),saved.getCompound(DEATH_ESCROW));
        if(escrow.isEmpty()){
            saved.remove(DEATH_ESCROW);
            return;
        }
        ItemStack offered=escrow.copy();
        player.getInventory().add(offered);
        if(offered.isEmpty()){
            saved.remove(DEATH_ESCROW);
            player.getInventory().setChanged();
            player.containerMenu.broadcastChanges();
        }
    }

    public static boolean isUnchained(ItemStack stack) {
        return data(stack).copyTag().getCompound(ROOT).getBoolean(UNCHAINED);
    }

    /** Creative inventory copy for the book after the unchaining ritual. */
    public static ItemStack creativeUnchainedStack() {
        ItemStack stack = new ItemStack(AngelItems.GRIMOIRE.get());
        var tag = data(stack).copyTag();
        var state = tag.getCompound(ROOT);
        state.putBoolean(UNCHAINED, true);
        tag.put(ROOT, state);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable("item.weaverlib.grimoire_unchained"));
        return stack;
    }

    public static String mode(ItemStack stack) {
        String mode=data(stack).copyTag().getCompound(ROOT).getString(MODE);
        return ANGELIC.equals(mode)?ANGELIC:WEAVING;
    }

    public static boolean weaving(Player player) {
        ItemStack stack=held(player);
        return !stack.isEmpty() && isUnchained(stack) && WEAVING.equals(mode(stack));
    }

    public static boolean angelic(Player player) {
        ItemStack stack=held(player);
        return !stack.isEmpty() && isUnchained(stack) && ANGELIC.equals(mode(stack));
    }

    public static boolean holding(Player player) {
        return !held(player).isEmpty();
    }

    /** True when a player carries the Grimoire in their inventory or menu cursor. */
    public static boolean hasGrimoire(ServerPlayer player) {
        return findBook(player)!=null;
    }

    static ItemStack inventoryBook(ServerPlayer player) {
        BookLocation location=findBook(player);
        return location==null?ItemStack.EMPTY
            :location.cursor()?player.containerMenu.getCarried():location.inventory().get(location.slot());
    }

    static void removeInventoryBook(ServerPlayer player) {
        BookLocation location=findBook(player);
        if(location!=null){
            clearBearerBook(player,location);
            player.containerMenu.broadcastChanges();
        }
    }

    static void removeInventoryBook(ServerPlayer player,String identity) {
        for(List<ItemStack> slots:List.of(player.getInventory().items,player.getInventory().armor,
                player.getInventory().offhand)){
            for(int i=0;i<slots.size();i++){
                if(isGrimoire(slots.get(i)) && identity.equals(wanderIdentity(slots.get(i)))){
                    slots.set(i,ItemStack.EMPTY);
                    player.getInventory().setChanged();
                    player.containerMenu.broadcastChanges();
                    return;
                }
            }
        }
        ItemStack carried=player.containerMenu.getCarried();
        if(isGrimoire(carried) && identity.equals(wanderIdentity(carried))){
            player.containerMenu.setCarried(ItemStack.EMPTY);
            player.containerMenu.broadcastChanges();
        }
    }

    static long wanderStarted(ItemStack stack) {
        return data(stack).copyTag().getCompound(ROOT).getLong(WANDER_STARTED);
    }

    static long wanderBaseDuration(ItemStack stack) {
        return data(stack).copyTag().getCompound(ROOT).getLong(WANDER_BASE_DURATION);
    }

    static void setWanderCycle(ItemStack stack,long started,long baseDuration) {
        var tag=data(stack).copyTag();
        var state=tag.getCompound(ROOT);
        state.putLong(WANDER_STARTED,started);
        state.putLong(WANDER_BASE_DURATION,baseDuration);
        if(!state.hasUUID(WANDER_ID))state.putUUID(WANDER_ID,java.util.UUID.randomUUID());
        tag.put(ROOT,state);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }

    static String wanderIdentity(ItemStack stack) {
        var state=data(stack).copyTag().getCompound(ROOT);
        return state.hasUUID(WANDER_ID)?state.getUUID(WANDER_ID).toString():"";
    }

    /** Transfers the carried Grimoire to a random eligible online player. */
    public static ServerPlayer transferToRandomPlayer(ServerPlayer bearer) {
        BookLocation location=findBook(bearer);
        return location==null?null:transferToRandomPlayer(bearer,location);
    }

    /** Transfers the single carried Grimoire to a named online player without dropping it into the world. */
    public static boolean transferToPlayer(ServerPlayer bearer, ServerPlayer recipient) {
        if (bearer == recipient || !recipient.isAlive() || recipient.isSpectator() || findBook(recipient) != null) return false;
        BookLocation location = findBook(bearer);
        if (location == null) return false;
        ItemStack book = location.cursor() ? bearer.containerMenu.getCarried() : location.inventory().get(location.slot());
        ItemStack offered = book.copy();
        GrimoireWander.startCycle(offered,bearer.server.overworld().getGameTime());
        recipient.getInventory().add(offered);
        if (!offered.isEmpty()) return false;

        recipient.getInventory().setChanged();
        recipient.containerMenu.broadcastChanges();
        clearBearerBook(bearer, location);
        bearer.containerMenu.broadcastChanges();
        return true;
    }

    public static double grace(ItemStack stack){
        return Math.clamp(data(stack).copyTag().getCompound(ROOT).getDouble(GRACE),0,GRACE_CAPACITY);
    }

    public static void setGrace(ItemStack stack,double value){
        var tag=data(stack).copyTag();
        var state=tag.getCompound(ROOT);
        state.putDouble(GRACE,Math.clamp(Double.isFinite(value)?value:0,0,GRACE_CAPACITY));
        tag.put(ROOT,state);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
    }

    public static boolean canPayGrace(Player player,double cost){
        ItemStack stack=held(player);
        return !stack.isEmpty() && isUnchained(stack) && ANGELIC.equals(mode(stack))
            && Double.isFinite(cost) && cost>=0 && grace(stack)+1.0e-9>=cost;
    }

    public static boolean payGrace(ServerPlayer player,double cost,boolean commit){
        ItemStack stack=held(player);
        if(!canPayGrace(player,cost)){
            player.displayClientMessage(Component.translatable("weaverlib.grimoire.insufficient_grace",
                String.format(java.util.Locale.ROOT,"%.1f",cost),String.format(java.util.Locale.ROOT,"%.1f",grace(stack))),true);
            return false;
        }
        if(commit){setGrace(stack,grace(stack)-cost);player.getInventory().setChanged();player.inventoryMenu.broadcastChanges();}
        return true;
    }

    /** Books use Thaumaturge's native rechargeable-item component, so pedestals and vis amulets work. */
    public static boolean payVis(Player player,float cost){
        ItemStack stack=held(player);
        if(stack.isEmpty() || !isUnchained(stack) || !WEAVING.equals(mode(stack))
                || !Float.isFinite(cost) || cost<0 || RechargeAccess.storedVis(stack)<cost){
            if(player instanceof ServerPlayer server && !stack.isEmpty())server.displayClientMessage(
                Component.translatable("weaverlib.grimoire.insufficient_vis",
                    String.format(java.util.Locale.ROOT,"%.1f",cost),String.format(java.util.Locale.ROOT,"%.1f",RechargeAccess.storedVis(stack))),true);
            return false;
        }
        return cost<=0 || RechargeAccess.spendVis(stack,(int)Math.ceil(cost));
    }

    private static void playerTick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer player) || player.tickCount%20!=0)return;
        recoverDeathEscrow(player);
        ItemStack stack=held(player);
        if(stack.isEmpty() || !isUnchained(stack) || !SunstoneItem.sunlight(player.level(),player.blockPosition().above()))return;
        setGrace(stack,grace(stack)+AngelEnergy.sunlightPerSecond(3));
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack,ItemEntity entity){
        if(entity.level().isClientSide || entity.tickCount%20!=0 || !isUnchained(stack)
                || !SunstoneItem.sunlight(entity.level(),entity.blockPosition().above()))return false;
        setGrace(stack,grace(stack)+AngelEnergy.sunlightPerSecond(3));
        return false;
    }

    private static ItemStack held(Player player) {
        ItemStack main=player.getMainHandItem();
        if(main.is(AngelItems.GRIMOIRE.get()))return main;
        ItemStack off=player.getOffhandItem();
        return off.is(AngelItems.GRIMOIRE.get())?off:ItemStack.EMPTY;
    }

    static ItemStack heldStack(Player player){return held(player);}

    private static CustomData data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY);
    }

    private InteractionResultHolder<ItemStack> use(Level level, Player player, ItemStack stack, InteractionHand hand) {
        if(!isUnchained(stack)) {
            if(!level.isClientSide)player.displayClientMessage(Component.translatable("weaverlib.grimoire.chained"),true);
            return InteractionResultHolder.fail(stack);
        }
        if(player.isShiftKeyDown()) {
            if(!level.isClientSide)cycleMode(player,stack);
            return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
        }
        if(level.isClientSide)dev.weaverlib.client.WeaverClient.openGrimoire(mode(stack));
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return use(level,player,player.getItemInHand(hand),hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player=context.getPlayer();
        if(player==null)return InteractionResult.PASS;
        var result=use(context.getLevel(),player,context.getItemInHand(),context.getHand());
        return result.getResult();
    }

    private void cycleMode(Player player,ItemStack stack) {
        var tag=data(stack).copyTag();
        var state=tag.getCompound(ROOT);
        String next=ANGELIC.equals(state.getString(MODE))?WEAVING:ANGELIC;
        state.putString(MODE,next);
        tag.put(ROOT,state);
        stack.set(DataComponents.CUSTOM_DATA,CustomData.of(tag));
        player.displayClientMessage(Component.translatable("weaverlib.grimoire.mode."+next),true);
        player.getInventory().setChanged();
        if(player instanceof ServerPlayer server)server.inventoryMenu.broadcastChanges();
    }

    @Override
    public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag) {
        lines.add(Component.translatable(isUnchained(stack)?"weaverlib.grimoire.mode."+mode(stack):"weaverlib.grimoire.chained_hint"));
        if(isUnchained(stack)){
            lines.add(Component.translatable("weaverlib.grimoire.mode_hint"));
            lines.add(Component.translatable("weaverlib.grimoire.grace",String.format(java.util.Locale.ROOT,"%.1f",grace(stack)),(int)GRACE_CAPACITY));
            lines.add(Component.translatable("weaverlib.grimoire.vis",RechargeAccess.storedVis(stack),VIS_CAPACITY));
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private dev.weaverlib.client.GrimoireRenderer renderer;
            @Override public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if(renderer==null) {
                    var minecraft=net.minecraft.client.Minecraft.getInstance();
                    renderer=new dev.weaverlib.client.GrimoireRenderer(
                        minecraft.getBlockEntityRenderDispatcher(),minecraft.getEntityModels());
                }
                return renderer;
            }
        });
    }
}
