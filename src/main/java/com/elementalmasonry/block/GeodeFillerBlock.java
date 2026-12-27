package com.elementalmasonry.block;

import com.elementalmasonry.block.entity.GeodeFillerBlockEntity;
import com.elementalmasonry.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GeodeFillerBlock extends BaseEntityBlock {
	public static final MapCodec<GeodeFillerBlock> CODEC = simpleCodec(GeodeFillerBlock::new);
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
			Block.box(3.0, 3.0, 3.0, 13.0, 7.0, 13.0),
			Block.box(2.0, 7.0, 6.0, 4.0, 15.0, 10.0),
			Block.box(12.0, 7.0, 6.0, 14.0, 15.0, 10.0)
	);

	public GeodeFillerBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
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
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new GeodeFillerBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.GEODE_FILLER, GeodeFillerBlockEntity::serverTick);
	}

	@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hitResult
	) {
		if (!(level.getBlockEntity(pos) instanceof GeodeFillerBlockEntity filler)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}
		if (stack.isEmpty()) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		// Lower basin accepts Tier 1 Empty Hollow Geode
		if (GeodeFillerBlockEntity.isTier1EmptyGeode(stack)) {
			if (!filler.getBottomGeode().isEmpty()) {
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			}
			if (!level.isClientSide) {
				filler.setBottomGeode(stack.copyWithCount(1));
				if (!player.isCreative()) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.8f, 1.1f);
			}
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}

		// Upper prongs accept Tier 1 Living Elemental Shards
		if (GeodeFillerBlockEntity.isTier1LivingShard(stack)) {
			if (!filler.getTopShard().isEmpty()) {
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			}
			if (!level.isClientSide) {
				filler.setTopShard(stack.copyWithCount(1));
				if (!player.isCreative()) {
					stack.shrink(1);
				}
				level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.BLOCKS, 0.8f, 1.2f);
			}
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}

		if (!level.isClientSide) {
			player.displayClientMessage(
					Component.literal("Place a Crude Hollow Geode on the bottom and a Tier 1 Living Shard on top.")
							.withStyle(ChatFormatting.GRAY),
					true
			);
		}
		return ItemInteractionResult.CONSUME;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof GeodeFillerBlockEntity filler)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide) {
			return (!filler.getTopShard().isEmpty() || !filler.getBottomGeode().isEmpty())
					? InteractionResult.SUCCESS
					: InteractionResult.PASS;
		}

		ItemStack removed = filler.removeTopOrBottom();
		if (removed.isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!player.getInventory().add(removed)) {
			player.drop(removed, false);
		}
		level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 1.0f);
		return InteractionResult.CONSUME;
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock())) {
			if (level.getBlockEntity(pos) instanceof GeodeFillerBlockEntity filler) {
				filler.dropContents(level, pos);
			}
			super.onRemove(state, level, pos, newState, movedByPiston);
		}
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
		builder.add(FACING);
	}
}
