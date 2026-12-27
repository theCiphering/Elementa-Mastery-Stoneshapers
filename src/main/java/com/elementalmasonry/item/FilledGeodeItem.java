package com.elementalmasonry.item;

import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.List;

/**
 * One-time use Filled Geode: releases an elemental command when the player has one of their own
 * unattuned Shaman Totems placed nearby, compelling the matching Living Elemental to approach and unite with it.
 */
public class FilledGeodeItem extends Item {
	private static final int SEARCH_RADIUS = 24;

	private final Class<? extends Mob> targetMobClass;
	private final TotemElement resultingElement;
	private final String mobDisplayName;

	public FilledGeodeItem(
			Properties properties,
			Class<? extends Mob> targetMobClass,
			TotemElement resultingElement,
			String mobDisplayName
	) {
		super(properties);
		this.targetMobClass = targetMobClass;
		this.resultingElement = resultingElement;
		this.mobDisplayName = mobDisplayName;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide) {
			return InteractionResultHolder.success(stack);
		}

		BlockPos center = player.blockPosition();
		BlockPos ownedTotemPos = findNearestOwnedEmptyTotem(level, center, player);
		if (ownedTotemPos == null) {
			player.displayClientMessage(
					Component.literal("Place one of your own unattuned Shaman Totems nearby first!")
							.withStyle(ChatFormatting.YELLOW),
					true
			);
			level.playSound(null, center, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5f, 0.6f);
			return InteractionResultHolder.fail(stack);
		}

		AABB box = new AABB(ownedTotemPos).inflate(SEARCH_RADIUS);
		List<? extends Mob> candidates = level.getEntitiesOfClass(this.targetMobClass, box, Mob::isAlive);
		Mob nearest = candidates.stream()
				.min(Comparator.comparingDouble(m -> m.distanceToSqr(ownedTotemPos.getCenter())))
				.orElse(null);

		if (nearest == null || !(nearest instanceof TotemBindable bindable)) {
			player.displayClientMessage(
					Component.literal("No " + this.mobDisplayName + " nearby to heed the geode's call.")
							.withStyle(ChatFormatting.GRAY),
					true
			);
			level.playSound(null, center, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5f, 0.65f);
			return InteractionResultHolder.fail(stack);
		}

		bindable.elementalMasonry$compelToTotem(ownedTotemPos, this.resultingElement);
		if (!player.isCreative()) {
			stack.shrink(1);
		}

		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(
					ParticleTypes.END_ROD,
					player.getX(), player.getY() + 1.1, player.getZ(),
					14, 0.35, 0.35, 0.35, 0.04
			);
			serverLevel.sendParticles(
					ParticleTypes.END_ROD,
					ownedTotemPos.getX() + 0.5, ownedTotemPos.getY() + 0.9, ownedTotemPos.getZ() + 0.5,
					12, 0.25, 0.3, 0.25, 0.03
			);
			serverLevel.playSound(null, center, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0f, 1.25f);
		}

		player.displayClientMessage(
				Component.literal("The " + this.mobDisplayName + " is drawn to your Shaman Totem!")
						.withStyle(this.resultingElement.color()),
				true
		);
		return InteractionResultHolder.consume(stack);
	}

	private static BlockPos findNearestOwnedEmptyTotem(Level level, BlockPos center, Player player) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(
				center.offset(-SEARCH_RADIUS, -8, -SEARCH_RADIUS),
				center.offset(SEARCH_RADIUS, 8, SEARCH_RADIUS))) {
			if (level.getBlockState(pos).getBlock() instanceof ShamanTotemBlock
					&& level.getBlockEntity(pos) instanceof ShamanTotemBlockEntity totemBe
					&& totemBe.isOwnedBy(player)
					&& totemBe.getElement() == TotemElement.NONE) {
				double dist = pos.distSqr(center);
				if (dist < bestDist) {
					bestDist = dist;
					best = pos.immutable();
				}
			}
		}
		return best;
	}
}
