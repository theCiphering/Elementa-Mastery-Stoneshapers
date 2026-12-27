package com.elementalmasonry.block;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.shaman.ShamanProgressionState;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class UncarvedTotemBlock extends HorizontalDirectionalBlock {
	public static final MapCodec<UncarvedTotemBlock> CODEC = simpleCodec(UncarvedTotemBlock::new);

	public static final TagKey<Item> COMMON_KNIVES =
			TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/knife"));
	public static final TagKey<Item> FD_KNIVES =
			TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives"));

	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
			Block.box(3.0, 3.0, 3.0, 13.0, 16.0, 13.0)
	);

	public UncarvedTotemBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
		if (!isKnife(stack)) {
			if (!level.isClientSide && stack.isEmpty()) {
				player.displayClientMessage(
						Component.literal("Use a Knife to carve this totem.").withStyle(ChatFormatting.YELLOW),
						true
				);
			}
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		if (level.isClientSide) {
			return ItemInteractionResult.SUCCESS;
		}

		Direction facing = state.getValue(FACING);
		BlockState carvedState = ModBlocks.SHAMAN_TOTEM.defaultBlockState().setValue(ShamanTotemBlock.FACING, facing);
		level.setBlock(pos, carvedState, Block.UPDATE_ALL);

		if (level.getBlockEntity(pos) instanceof ShamanTotemBlockEntity totemBe) {
			totemBe.setOwner(player.getUUID(), player.getName().getString());
		}

		if (!player.isCreative() && stack.isDamageableItem()) {
			EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
			stack.hurtAndBreak(1, player, slot);
		}

		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
					new BlockParticleOption(ParticleTypes.BLOCK, state),
					pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5,
					18, 0.25, 0.35, 0.25, 0.08
			);
			serverLevel.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0f, 1.15f);
			if (player instanceof ServerPlayer serverPlayer) {
				ShamanProgressionState.get(serverLevel.getServer()).recordTotemCarved(serverPlayer.getUUID());
			}
		}

		player.displayClientMessage(
				Component.literal("Carved your Shaman Totem!").withStyle(ChatFormatting.GREEN),
				true
		);
		return ItemInteractionResult.CONSUME;
	}

	public static boolean isKnife(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (stack.is(ModItems.CARVING_KNIFE) || stack.is(COMMON_KNIVES) || stack.is(FD_KNIVES)) {
			return true;
		}
		ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
		return id != null && (id.getPath().endsWith("_knife") || id.getPath().equals("knife"))
				&& !id.getNamespace().equals(ElementalMasonry.MOD_ID);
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
