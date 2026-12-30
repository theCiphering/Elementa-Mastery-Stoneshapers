package com.elementalmasonry.block;

import com.elementalmasonry.block.entity.BonfireBlockEntity;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModVillagers;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Optional;

public class BonfirePartBlock extends Block {
	public static final MapCodec<BonfirePartBlock> CODEC = simpleCodec(BonfirePartBlock::new);
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0);

	public BonfirePartBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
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
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) {
					continue;
				}
				BlockPos centerPos = pos.offset(dx, 0, dz);
				if (level.getBlockEntity(centerPos) instanceof BonfireBlockEntity bonfire) {
					Optional<RecipeHolder<CampfireCookingRecipe>> optional = bonfire.getCookableRecipe(stack);
					if (optional.isPresent()) {
						if (!level.isClientSide && bonfire.placeFood(player.hasInfiniteMaterials() ? stack.copy() : stack, optional.get().value().getCookingTime(), hitResult.getLocation())) {
							player.awardStat(Stats.INTERACT_WITH_CAMPFIRE);
							return ItemInteractionResult.SUCCESS;
						}
						return ItemInteractionResult.CONSUME;
					}
					break;
				}
			}
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		if (!state.is(newState.getBlock()) && !level.isClientSide) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (dx == 0 && dz == 0) {
						continue;
					}
					BlockPos centerPos = pos.offset(dx, 0, dz);
					if (level.getBlockState(centerPos).is(ModBlocks.BONFIRE)) {
						level.destroyBlock(centerPos, true);
						break;
					}
				}
			}
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (entity instanceof Villager villager
				&& ModVillagers.isCustomCommunityProfession(villager.getVillagerData().getProfession())) {
			super.entityInside(state, level, pos, entity);
			return;
		}
		if (!entity.fireImmune() && entity instanceof LivingEntity) {
			entity.igniteForSeconds(4.0f);
			entity.hurt(level.damageSources().inFire(), 2.0f);
		}
		super.entityInside(state, level, pos, entity);
	}
}
