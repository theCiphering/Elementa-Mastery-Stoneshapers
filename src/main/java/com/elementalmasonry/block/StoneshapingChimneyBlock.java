package com.elementalmasonry.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class StoneshapingChimneyBlock extends Block {
	public static final DirectionProperty IN = DirectionProperty.create("in", Direction.values());
	public static final DirectionProperty OUT = DirectionProperty.create("out", Direction.values());
	public static final BooleanProperty END = BooleanProperty.create("end");

	private static final VoxelShape SHAPE_CORE = Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0);

	public StoneshapingChimneyBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(IN, Direction.DOWN)
				.setValue(OUT, Direction.UP)
				.setValue(END, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(IN, OUT, END);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.or(SHAPE_CORE,
				armShape(state.getValue(IN)),
				armShape(state.getValue(OUT)));
	}

	private static VoxelShape armShape(Direction dir) {
		return switch (dir) {
			case DOWN -> Block.box(4.0, 0.0, 4.0, 12.0, 12.0, 12.0);
			case UP -> Block.box(4.0, 4.0, 4.0, 12.0, 16.0, 12.0);
			case NORTH -> Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 12.0);
			case SOUTH -> Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 16.0);
			case WEST -> Block.box(0.0, 4.0, 4.0, 12.0, 12.0, 12.0);
			case EAST -> Block.box(4.0, 4.0, 4.0, 16.0, 12.0, 12.0);
		};
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Direction clickedFace = context.getClickedFace();

		// 1. Direct placement on top of the Stoneshaping Furnace
		BlockState belowState = level.getBlockState(pos.below());
		if (belowState.getBlock() instanceof StoneshapingFurnaceBaseBlock) {
			return this.defaultBlockState()
					.setValue(IN, Direction.DOWN)
					.setValue(OUT, Direction.UP)
					.setValue(END, true);
		}

		// 2. Placement extending from the open END of an existing chimney (any of the 6 directions, including DOWN)
		Direction preferredFrom = clickedFace.getOpposite();
		Direction connectFrom = null;
		if (canConnectFrom(level, pos.relative(preferredFrom), preferredFrom.getOpposite())) {
			connectFrom = preferredFrom;
		} else {
			for (Direction dir : Direction.values()) {
				if (canConnectFrom(level, pos.relative(dir), dir.getOpposite())) {
					connectFrom = dir;
					break;
				}
			}
		}

		if (connectFrom == null) {
			return null;
		}

		return this.defaultBlockState()
				.setValue(IN, connectFrom)
				.setValue(OUT, connectFrom.getOpposite())
				.setValue(END, true);
	}

	private static boolean canConnectFrom(LevelReader level, BlockPos parentPos, Direction outFromParent) {
		BlockState parentState = level.getBlockState(parentPos);
		if (!(parentState.getBlock() instanceof StoneshapingChimneyBlock)) {
			return false;
		}
		if (!parentState.getValue(END)) {
			return false; // Already connected: prevents multiple pathways / branching
		}
		return parentState.getValue(IN) != outFromParent;
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (level.isClientSide || oldState.is(this)) {
			return;
		}
		Direction inDir = state.getValue(IN);
		BlockPos parentPos = pos.relative(inDir);
		BlockState parentState = level.getBlockState(parentPos);
		if (parentState.getBlock() instanceof StoneshapingChimneyBlock && parentState.getValue(END)) {
			Direction outFromParent = inDir.getOpposite();
			if (parentState.getValue(IN) != outFromParent) {
				level.setBlock(parentPos,
						parentState.setValue(OUT, outFromParent).setValue(END, false),
						Block.UPDATE_ALL);
			}
		}
	}

	@Override
	protected BlockState updateShape(
			BlockState state,
			Direction direction,
			BlockState neighborState,
			LevelAccessor level,
			BlockPos pos,
			BlockPos neighborPos
	) {
		Direction inDir = state.getValue(IN);
		if (direction == inDir && !canSurvive(state, level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		Direction outDir = state.getValue(OUT);
		if (direction == outDir && !state.getValue(END)) {
			boolean stillConnected = neighborState.getBlock() instanceof StoneshapingChimneyBlock
					&& neighborState.getValue(IN) == outDir.getOpposite();
			if (!stillConnected) {
				// Revert to the original straight continuation of IN and reopen the exhaust END
				return state.setValue(OUT, inDir.getOpposite()).setValue(END, true);
			}
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		Direction inDir = state.getValue(IN);
		BlockPos parentPos = pos.relative(inDir);
		BlockState parentState = level.getBlockState(parentPos);
		if (inDir == Direction.DOWN && parentState.getBlock() instanceof StoneshapingFurnaceBaseBlock) {
			return true;
		}
		if (parentState.getBlock() instanceof StoneshapingChimneyBlock) {
			Direction neededOut = inDir.getOpposite();
			if (parentState.getValue(OUT) == neededOut) {
				return true;
			}
			return parentState.getValue(END) && parentState.getValue(IN) != neededOut;
		}
		return false;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(END)) {
			return;
		}
		Direction out = state.getValue(OUT);
		double x = pos.getX() + 0.5 + out.getStepX() * 0.55 + (random.nextDouble() - 0.5) * 0.16;
		double y = pos.getY() + 0.5 + out.getStepY() * 0.55 + (random.nextDouble() - 0.5) * 0.16;
		double z = pos.getZ() + 0.5 + out.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * 0.16;
		double vx = out.getStepX() * 0.04;
		double vy = out.getStepY() * 0.04 + 0.02;
		double vz = out.getStepZ() * 0.04;
		level.addParticle(ParticleTypes.SMOKE, x, y, z, vx, vy, vz);
		if (random.nextInt(3) == 0) {
			level.addParticle(ParticleTypes.WITCH, x, y, z, vx * 0.5, vy * 0.5, vz * 0.5);
		}
	}

	/**
	 * Traces the single non-branching chimney pathway starting above a Stoneshaping Furnace.
	 * Returns the terminal exhaust block position and exit direction if a valid chimney exists.
	 */
	public static Optional<ChimneyExit> findChimneyExit(LevelReader level, BlockPos furnacePos) {
		BlockPos current = furnacePos.above();
		Direction expectedIn = Direction.DOWN;
		for (int i = 0; i < 64; i++) {
			BlockState state = level.getBlockState(current);
			if (!(state.getBlock() instanceof StoneshapingChimneyBlock)) {
				return Optional.empty();
			}
			if (state.getValue(IN) != expectedIn) {
				return Optional.empty();
			}
			Direction out = state.getValue(OUT);
			if (state.getValue(END)) {
				return Optional.of(new ChimneyExit(current, out));
			}
			expectedIn = out.getOpposite();
			current = current.relative(out);
		}
		return Optional.empty();
	}

	public record ChimneyExit(BlockPos pos, Direction exitDirection) {
	}
}
