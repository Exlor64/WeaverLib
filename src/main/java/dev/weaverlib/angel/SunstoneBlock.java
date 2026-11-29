package dev.weaverlib.angel;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

public final class SunstoneBlock extends Block implements EntityBlock {
    public static final IntegerProperty CHARGE=IntegerProperty.create("charge",0,4);
    private static final VoxelShape SHAPE=Block.box(4,0,4,12,5,12);
    SunstoneBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(CHARGE,0));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState>b){b.add(CHARGE);}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return SHAPE;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Charging(p,s);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){return l.isClientSide || type!=AngelItems.CHARGING.get()?null:(level,pos,state,be)->((Charging)be).tick();}
    @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,LivingEntity who,ItemStack stack){super.setPlacedBy(l,p,s,who,stack);if(l.getBlockEntity(p) instanceof Charging be){be.ticks=SunstoneItem.charge(stack);be.update();}}
    @Override protected List<ItemStack> getDrops(BlockState s,LootParams.Builder loot){
        var be=loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        int ticks=be instanceof Charging c?c.ticks:s.getValue(CHARGE)==4?DivineItemRules.SUN_TICKS:0;
        ItemStack result=new ItemStack(ticks>=DivineItemRules.SUN_TICKS?AngelItems.SUNSTONE.get():AngelItems.UNCHARGED.get());
        if(ticks>0 && ticks<DivineItemRules.SUN_TICKS)SunstoneItem.charge(result,ticks);
        return List.of(result);
    }
    @Override public ItemStack getCloneItemStack(LevelReader l,BlockPos p,BlockState s){ItemStack stack=new ItemStack(s.getValue(CHARGE)==4?AngelItems.SUNSTONE.get():AngelItems.UNCHARGED.get());if(s.getValue(CHARGE)<4 && l.getBlockEntity(p) instanceof Charging c)SunstoneItem.charge(stack,c.ticks);return stack;}
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player player,BlockHitResult hit){
        if(!player.getMainHandItem().isEmpty())return InteractionResult.PASS;
        if(player.isSpectator() || !player.mayBuild() || !level.mayInteract(player,pos))return InteractionResult.FAIL;
        if(level.isClientSide)return InteractionResult.SUCCESS;
        // Claim protections can veto recovery in the same way they veto breaking the crystal.
        if(!(player instanceof ServerPlayer) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level,pos,state,player)).isCanceled())return InteractionResult.FAIL;
        if(!level.getBlockState(pos).is(this))return InteractionResult.FAIL;
        ItemStack stack=getCloneItemStack(level,pos,level.getBlockState(pos));
        if(!level.removeBlock(pos,false))return InteractionResult.FAIL;
        if(!player.getInventory().add(stack))Block.popResource(level,pos,stack);
        player.getInventory().setChanged();
        level.playSound(null,pos,net.minecraft.sounds.SoundEvents.ITEM_PICKUP,net.minecraft.sounds.SoundSource.BLOCKS,.3F,1.2F);
        return InteractionResult.CONSUME;
    }
    public static final class Charging extends BlockEntity {
        private int ticks;
        private long lastChargeTick=Long.MIN_VALUE;
        Charging(BlockPos p,BlockState s){super(AngelItems.CHARGING.get(),p,s);}
        void tick(){if(level==null || ticks>=DivineItemRules.SUN_TICKS || level.getGameTime()%20!=0 || lastChargeTick==level.getGameTime())return;lastChargeTick=level.getGameTime();if(SunstoneItem.sunlight(level,worldPosition.above())){ticks=DivineItemRules.charge(ticks,20,true);update();}}
        void update(){setChanged();if(level!=null){var s=getBlockState();int stage=DivineItemRules.stage(ticks);if(s.getValue(CHARGE)!=stage)level.setBlock(worldPosition,s.setValue(CHARGE,stage),3);}}
        @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){super.saveAdditional(t,r);t.putInt("SunTicks",ticks);t.putLong("LastChargeTick",lastChargeTick);}
        @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){super.loadAdditional(t,r);ticks=Math.clamp(t.getInt("SunTicks"),0,DivineItemRules.SUN_TICKS);lastChargeTick=t.contains("LastChargeTick")?t.getLong("LastChargeTick"):Long.MIN_VALUE;}
    }
}
