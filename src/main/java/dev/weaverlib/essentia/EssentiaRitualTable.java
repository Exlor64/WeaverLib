package dev.weaverlib.essentia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.BlockHitResult;

public final class EssentiaRitualTable extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape TABLE_SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    public EssentiaRitualTable(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return TABLE_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return TABLE_SHAPE;
    }

    @Override
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity sleeper) {
        // Minecraft periodically wakes sleepers whose block does not identify itself as a bed.
        return true;
    }

    @Override
    public void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper,
            boolean occupied) {
        // This single-block ritual surface has no occupied property to toggle.
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            var sleeper = EssentiaInfusion.sleeperAt(level, pos);
            if (sleeper == null) {
                if (EssentiaInfusion.hasImbuement(serverPlayer)) {
                    serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        "weaverlib.essentia.already_imbued"), true);
                    return InteractionResult.CONSUME;
                }
                Direction facing = state.getValue(FACING);
                serverPlayer.setYRot(facing.toYRot());
                serverPlayer.startSleeping(pos);
                serverPlayer.setPos(pos.getX() + 0.5, pos.getY() + 0.8125, pos.getZ() + 0.5);
                serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                    "weaverlib.essentia.lie_on_table"), true);
                return InteractionResult.CONSUME;
            }
            if (sleeper == serverPlayer) return InteractionResult.CONSUME;
            EssentiaInfusion.performRitual(serverPlayer, sleeper, pos);
        }
        return InteractionResult.CONSUME;
    }
}
