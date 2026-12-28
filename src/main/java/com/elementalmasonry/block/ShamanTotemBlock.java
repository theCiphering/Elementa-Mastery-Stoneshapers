package com.elementalmasonry.block;

import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.shaman.TotemElement;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public class ShamanTotemBlock extends BaseEntityBlock {
	public static final MapCodec<ShamanTotemBlock> CODEC = simpleCodec(ShamanTotemBlock::new);
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<TotemElement> ELEMENT = EnumProperty.create("element", TotemElement.class);

	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
			Block.box(3.0, 3.0, 3.0, 13.0, 16.0, 13.0)
	);

	public ShamanTotemBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(ELEMENT, TotemElement.NONE));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ShamanTotemBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.SHAMAN_TOTEM, ShamanTotemBlockEntity::serverTick);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected ItemInteractionResult useItemOn(
			ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
		if (!player.isCreative()) {
			return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
		}
		TotemElement target = creativeElementFor(stack);
		if (target == TotemElement.NONE) {
			return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
		}
		if (!level.isClientSide && level.getBlockEntity(pos) instanceof ShamanTotemBlockEntity totem) {
			if (!totem.hasOwner()) {
				totem.setOwner(player.getUUID(), player.getScoreboardName());
			}
			totem.attuneTo(target);
			if (level instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(
						ParticleTypes.END_ROD,
						pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
						18, 0.25, 0.35, 0.25, 0.04
				);
				serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.15f);
			}
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}

	private static TotemElement creativeElementFor(ItemStack stack) {
		if (stack.is(ModItems.GRANITE_SHARD) || stack.is(ModItems.GRANITE_GEODE)) {
			return TotemElement.MELODIES;
		}
		if (stack.is(ModItems.CINDER_SHARD) || stack.is(ModItems.CINDER_GEODE)) {
			return TotemElement.IGNITION;
		}
		if (stack.is(ModItems.SAND_ROD) || stack.is(ModItems.SAND_GEODE)) {
			return TotemElement.EXHAUSTION;
		}
		if (stack.is(ModItems.AEROLITH_SHARD) || stack.is(ModItems.AEROLITH_GEODE)) {
			return TotemElement.LEVITY;
		}
		if (stack.is(ModItems.DRIPSTONE_SHARD) || stack.is(ModItems.DRIPSTONE_GEODE)) {
			return TotemElement.TREMORS;
		}
		if (stack.is(ModItems.PHALANX_SHARD) || stack.is(ModItems.PHALANX_GEODE)) {
			return TotemElement.BULWARK;
		}
		return TotemElement.NONE;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		ItemStack stack = context.getItemInHand();
		TotemElement elem = stack.getOrDefault(ModDataComponents.TOTEM_ELEMENT, TotemElement.NONE);
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(ELEMENT, elem);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (!level.isClientSide && level.getBlockEntity(pos) instanceof ShamanTotemBlockEntity totemBe) {
			if (placer instanceof Player player) {
				totemBe.setOwner(player.getUUID(), player.getName().getString());
			}
			TotemElement elem = stack.getOrDefault(ModDataComponents.TOTEM_ELEMENT, TotemElement.NONE);
			int ticks = stack.getOrDefault(ModDataComponents.TOTEM_TICKS,
					elem == TotemElement.NONE ? 0 : TotemElement.MAX_DURATION_TICKS);
			totemBe.setAttunement(elem, ticks);
		}
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide && !player.isCreative()) {
			BlockEntity be = level.getBlockEntity(pos);
			boolean owned = be instanceof ShamanTotemBlockEntity totemBe && totemBe.isOwnedBy(player);
			if (!owned) {
				boolean hasOtherOwner = be instanceof ShamanTotemBlockEntity totemBe && totemBe.hasOwner();
				if (level instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(
							ParticleTypes.END_ROD,
							pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
							12, 0.25, 0.35, 0.25, 0.04
					);
					serverLevel.sendParticles(
							ParticleTypes.SOUL,
							pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
							6, 0.2, 0.25, 0.2, 0.02
					);
					serverLevel.playSound(
							null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.9f, 0.85f
					);
				}
				Component msg = hasOtherOwner
						? Component.literal("This Shaman Totem belongs to another — it shatters instead of dropping.")
								.withStyle(ChatFormatting.GOLD)
						: Component.literal("Wild Shaman Totems cannot be reclaimed — craft and place your own to keep it.")
								.withStyle(ChatFormatting.AQUA);
				player.displayClientMessage(msg, true);
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
		Entity breaker = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
		if (be instanceof ShamanTotemBlockEntity totemBe
				&& breaker instanceof Player player
				&& totemBe.isOwnedBy(player)) {
			ItemStack drop = new ItemStack(this);
			if (totemBe.getElement() != TotemElement.NONE && totemBe.getRemainingTicks() > 0) {
				drop.set(ModDataComponents.TOTEM_ELEMENT, totemBe.getElement());
				drop.set(ModDataComponents.TOTEM_TICKS, totemBe.getRemainingTicks());
			}
			return List.of(drop);
		}
		return Collections.emptyList();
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
		builder.add(FACING, ELEMENT);
	}
}
