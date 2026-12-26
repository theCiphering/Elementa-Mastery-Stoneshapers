package com.elementalmasonry.world;

import com.elementalmasonry.entity.GranelingEntity;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.registry.ModEntities;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class GraniteVibrationHandler {
	private GraniteVibrationHandler() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (!(world instanceof ServerLevel level)) {
				return;
			}
			if (state.is(Blocks.GRANITE)) {
				GraniteColonyData.get(level).removeColony(pos);
			}
			ItemStack held = player.getMainHandItem();
			if (ModToolEffects.getInfusion(held) == ElementalFusion.GRANITE) {
				level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 0.85f);
				level.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
						5, 0.35, 0.25, 0.35, 0.1);
				triggerVibration(level, pos, 0.40f);
			} else if (state.is(Blocks.GRANITE) || isNearGranite(level, pos, 3)) {
				triggerVibration(level, pos, 0.05f);
			}
		});

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (world instanceof ServerLevel level) {
				BlockPos pos = hitResult.getBlockPos();
				BlockState state = level.getBlockState(pos);
				if (state.is(Blocks.BELL) || state.is(Blocks.NOTE_BLOCK)) {
					triggerVibration(level, pos, 0.15f);
				}
			}
			return InteractionResult.PASS;
		});

		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (world instanceof ServerLevel level && stack.is(Items.GOAT_HORN)) {
				triggerVibration(level, player.blockPosition(), 0.25f);
			}
			return InteractionResultHolder.pass(stack);
		});
	}

	private static boolean isNearGranite(ServerLevel level, BlockPos origin, int r) {
		for (BlockPos p : BlockPos.betweenClosed(origin.offset(-r, -2, -r), origin.offset(r, 2, r))) {
			if (level.getBlockState(p).is(Blocks.GRANITE)) {
				return true;
			}
		}
		return false;
	}

	public static void triggerVibration(ServerLevel level, BlockPos origin, float baseChance) {
		if (level.random.nextFloat() >= baseChance) {
			return;
		}
		List<BlockPos> graniteBlocks = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(origin.offset(-5, -2, -5), origin.offset(5, 3, 5))) {
			if (level.getBlockState(p).is(Blocks.GRANITE) && level.isEmptyBlock(p.above())) {
				graniteBlocks.add(p.immutable());
			}
		}
		if (graniteBlocks.isEmpty()) {
			return;
		}

		Collections.shuffle(graniteBlocks);
		GraniteColonyData colonyData = GraniteColonyData.get(level);

		for (BlockPos granitePos : graniteBlocks) {
			int count = colonyData.tryEmerge(level, granitePos);
			if (count <= 0) {
				continue;
			}
			for (int i = 0; i < count; i++) {
				GranelingEntity livingGranite = ModEntities.GRANELING.create(level);
				if (livingGranite != null) {
					double ox = (level.random.nextDouble() - 0.5) * 0.4;
					double oz = (level.random.nextDouble() - 0.5) * 0.4;
					livingGranite.moveTo(granitePos.getX() + 0.5 + ox, granitePos.getY() + 1.0, granitePos.getZ() + 0.5 + oz,
							level.random.nextFloat() * 360.0f, 0.0f);
					livingGranite.setVariant(level.random.nextInt(3));
					livingGranite.setHomeGranite(granitePos, 320 + level.random.nextInt(200));
					level.sendParticles(
							new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRANITE.defaultBlockState()),
							livingGranite.getX(), livingGranite.getY() + 0.2, livingGranite.getZ(),
							14, 0.25, 0.2, 0.25, 0.05);
					level.playSound(null, granitePos, SoundEvents.STONE_BREAK, SoundSource.NEUTRAL, 0.8f, 1.3f);
					level.addFreshEntity(livingGranite);
				}
			}
			break; // Spawn from one inhabited granite block per vibration
		}
	}
}
