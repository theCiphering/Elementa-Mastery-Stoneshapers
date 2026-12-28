package com.elementalmasonry.infusion;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModEffects;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;

public final class ModToolEffects {
	private ModToolEffects() {
	}

	public static boolean isAnyTool(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		return item instanceof SwordItem || item instanceof DiggerItem;
	}

	public static boolean isInfusableTool(ItemStack stack) {
		if (stack.isEmpty() || stack.isEnchanted() || getInfusion(stack) != ElementalFusion.NONE) {
			return false;
		}
		Item item = stack.getItem();
		if (!(item instanceof SwordItem || item instanceof DiggerItem) || !(item instanceof TieredItem tiered)) {
			return false;
		}
		Tier tier = tiered.getTier();
		if (tier == Tiers.IRON || tier == Tiers.GOLD) {
			return true;
		}
		String path = BuiltInRegistries.ITEM.getKey(item).getPath();
		return path.contains("copper");
	}

	public static ElementalFusion getInfusion(ItemStack stack) {
		ElementalFusion fusion = stack.get(ModDataComponents.ELEMENTAL_INFUSION);
		return fusion != null ? fusion : ElementalFusion.NONE;
	}

	public static ItemStack applyInfusion(ItemStack inputTool, ElementalFusion fusion) {
		if (inputTool.isEmpty() || fusion == ElementalFusion.NONE) {
			return ItemStack.EMPTY;
		}
		ItemStack result = inputTool.copyWithCount(1);
		result.set(ModDataComponents.ELEMENTAL_INFUSION, fusion);
		if (fusion == ElementalFusion.AEROLITH) {
			ItemAttributeModifiers existing = result.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
			ItemAttributeModifiers updated = existing.withModifierAdded(
					Attributes.ATTACK_SPEED,
					new AttributeModifier(
							ElementalMasonry.id("aerolith_swing_speed"),
							0.8,
							AttributeModifier.Operation.ADD_VALUE
					),
					EquipmentSlotGroup.MAINHAND
			);
			result.set(DataComponents.ATTRIBUTE_MODIFIERS, updated);
		}
		if (fusion == ElementalFusion.GRANITE || fusion == ElementalFusion.PHALANX) {
			int baseMax = result.getMaxDamage();
			if (baseMax > 0) {
				int bonus = fusion == ElementalFusion.PHALANX ? Math.max(15, (int) Math.round(baseMax * 0.25)) : Math.max(25, (int) Math.round(baseMax * 0.25));
				result.set(DataComponents.MAX_DAMAGE, baseMax + bonus);
			}
		}
		return result;
	}

	public static void registerCallbacks() {
		com.elementalmasonry.entity.LivingCinderEntity.registerFireSpawning();
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClientSide || !(entity instanceof LivingEntity target)) {
				return InteractionResult.PASS;
			}
			ItemStack held = player.getItemInHand(hand);
			ElementalFusion fusion = getInfusion(held);
			if (fusion == ElementalFusion.NONE) {
				return InteractionResult.PASS;
			}

			ServerLevel serverLevel = (ServerLevel) world;
			switch (fusion) {
				case GRANITE -> {
					target.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0f, 0.85f);
					serverLevel.sendParticles(ParticleTypes.NOTE,
							target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(),
							6, 0.35, 0.25, 0.35, 0.1);
					com.elementalmasonry.world.GraniteVibrationHandler.triggerVibration(
							serverLevel, target.blockPosition(), 0.28f);
				}
				case SAND -> {
					target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0));
					target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 40, 0));
					target.playSound(SoundEvents.SAND_BREAK, 0.8f, 1.1f);
					serverLevel.sendParticles(
							new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							12, 0.25, 0.25, 0.25, 0.04);
				}
				case EMBER -> {
					target.igniteForSeconds(5);
					serverLevel.sendParticles(ParticleTypes.FLAME,
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							10, 0.25, 0.25, 0.25, 0.04);
				}
				case GLACIAL -> {
					target.addEffect(new MobEffectInstance(ModEffects.DEEP_FROST, 100, 1));
					target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 80, target.getTicksFrozen() + 90));
					serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							12, 0.25, 0.25, 0.25, 0.04);
				}
				case FROSTFIRE -> {
					target.igniteForSeconds(4);
					target.addEffect(new MobEffectInstance(ModEffects.DEEP_FROST, 120, 2));
					target.hurt(world.damageSources().magic(), 2.5f);
					target.playSound(SoundEvents.GLASS_BREAK, 0.5f, 1.4f);
					serverLevel.sendParticles(ParticleTypes.FLAME,
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							8, 0.25, 0.25, 0.25, 0.04);
					serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							8, 0.25, 0.25, 0.25, 0.04);
				}
				case DRIPSTONE -> {
					target.hurt(world.damageSources().magic(), 1.5f);
					serverLevel.sendParticles(
							new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.DRIPSTONE_BLOCK.defaultBlockState()),
							target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
							8, 0.2, 0.2, 0.2, 0.04);
				}
				case PHALANX -> {
					double dx = player.getX() - target.getX();
					double dz = player.getZ() - target.getZ();
					target.knockback(0.65, dx, dz);
					target.playSound(SoundEvents.SHIELD_BLOCK, 0.6f, 1.15f);
				}
				default -> {}
			}
			return InteractionResult.PASS;
		});

		net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if (world.isClientSide || player.isCreative()) {
				return;
			}
			ItemStack held = player.getMainHandItem();
			if (getInfusion(held) != ElementalFusion.CINDER) {
				return;
			}
			if (world.random.nextFloat() >= 0.20f) {
				return;
			}
			net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(pos).inflate(1.25);
			java.util.List<net.minecraft.world.entity.item.ItemEntity> drops =
					world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box);
			boolean smeltedAny = false;
			for (net.minecraft.world.entity.item.ItemEntity itemEntity : drops) {
				ItemStack stack = itemEntity.getItem();
				if (stack.isEmpty()) continue;
				var input = new net.minecraft.world.item.crafting.SingleRecipeInput(stack);
				var blasting = world.getRecipeManager().getRecipeFor(
						net.minecraft.world.item.crafting.RecipeType.BLASTING, input, world);
				if (blasting.isPresent()) {
					continue;
				}
				var smelting = world.getRecipeManager().getRecipeFor(
						net.minecraft.world.item.crafting.RecipeType.SMELTING, input, world);
				if (smelting.isPresent()) {
					ItemStack result = smelting.get().value().getResultItem(world.registryAccess()).copy();
					if (!result.isEmpty()) {
						result.setCount(stack.getCount() * result.getCount());
						itemEntity.setItem(result);
						smeltedAny = true;
					}
				}
			}
			if (smeltedAny && world instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.FLAME,
						pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
						6, 0.25, 0.25, 0.25, 0.02);
			}
		});
	}
}
