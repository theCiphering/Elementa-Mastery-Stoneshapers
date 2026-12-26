package com.elementalmasonry.block;

import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.elementalmasonry.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class StoneshapingFurnaceBaseBlock extends BaseEntityBlock {
	public static final MapCodec<StoneshapingFurnaceBaseBlock> CODEC = simpleCodec(StoneshapingFurnaceBaseBlock::new);
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty HEAT_ACTIVE = BlockStateProperties.LIT;

	public StoneshapingFurnaceBaseBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(HEAT_ACTIVE, false));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(HEAT_ACTIVE, false);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HEAT_ACTIVE);
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new StoneshapingFurnaceBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.STONESHAPING_FURNACE, StoneshapingFurnaceBlockEntity::serverTick);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(HEAT_ACTIVE)) {
			return;
		}
		// Rising flames & purple sparks inside the open firebox chamber above the ember bed
		double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.34;
		double cy = pos.getY() + 0.25 + random.nextDouble() * 0.14;
		double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.34;
		level.addParticle(ParticleTypes.FLAME, cx, cy, cz, 0.0, 0.025, 0.0);
		level.addParticle(StoneshapingFurnaceBlockEntity.PURPLE_FLAME_DUST, cx, cy + 0.05, cz, 0.0, 0.04, 0.0);
		if (random.nextInt(2) == 0) {
			level.addParticle(ParticleTypes.WITCH, cx, cy + 0.08, cz, 0.0, 0.035, 0.0);
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof StoneshapingFurnaceBlockEntity furnace) {
			player.openMenu(furnace);
		}
		return InteractionResult.CONSUME;
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock())) {
			if (level.getBlockEntity(pos) instanceof StoneshapingFurnaceBlockEntity furnace) {
				Containers.dropContents(level, pos, furnace.getItems());
			}
			super.onRemove(state, level, pos, newState, movedByPiston);
		}
	}
}
