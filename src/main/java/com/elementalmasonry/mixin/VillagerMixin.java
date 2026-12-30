package com.elementalmasonry.mixin;

import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.elementalmasonry.shaman.ShamanMerchantOffers;
import com.elementalmasonry.shaman.ShamanProgressionState;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffers;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(Villager.class)
public abstract class VillagerMixin implements ShamanHolder {
	private static final String TAG_SHAMAN_CAMP_ID = "ElementalMasonry_CampId";
	private static final String TAG_CAMP_HOME = "ElementalMasonry_CampHome";
	private static final String TAG_CAMP_SECONDARY = "ElementalMasonry_CampSecondary";
	private static final String TAG_CAMP_CENTER = "ElementalMasonry_CampCenter";

	private static final DustParticleOptions SPIRIT_WISP =
			new DustParticleOptions(new Vector3f(0.36f, 0.90f, 1.0f), 0.85f);
	private static final DustParticleOptions IVORY_MOTE =
			new DustParticleOptions(new Vector3f(0.32f, 0.82f, 0.96f), 0.65f);

	@Unique
	@Nullable
	private UUID elementalMasonry$shamanCampId;

	@Unique
	@Nullable
	private BlockPos elementalMasonry$campHomePos;

	@Unique
	@Nullable
	private BlockPos elementalMasonry$campSecondaryPos;

	@Unique
	@Nullable
	private BlockPos elementalMasonry$campCenterPos;

	@Unique
	private int elementalMasonry$campAiTick = 0;

	@Unique
	private boolean elementalMasonry$visitingSecondary = false;

	@Unique
	private int elementalMasonry$tenderPhaseTicks = 0;

	@Shadow
	public abstract VillagerData getVillagerData();

	@Shadow
	public abstract int getVillagerXp();

	@Shadow
	public abstract void setVillagerXp(int xp);

	@Override
	@Nullable
	public UUID elementalMasonry$getShamanCampId() {
		return this.elementalMasonry$shamanCampId;
	}

	@Override
	public void elementalMasonry$setShamanCampId(@Nullable UUID campId) {
		this.elementalMasonry$shamanCampId = campId;
	}

	@Override
	@Nullable
	public BlockPos elementalMasonry$getCampHomePos() {
		return this.elementalMasonry$campHomePos;
	}

	@Override
	public void elementalMasonry$setCampHomePos(@Nullable BlockPos pos) {
		this.elementalMasonry$campHomePos = pos != null ? pos.immutable() : null;
	}

	@Override
	@Nullable
	public BlockPos elementalMasonry$getCampSecondaryPos() {
		return this.elementalMasonry$campSecondaryPos;
	}

	@Override
	public void elementalMasonry$setCampSecondaryPos(@Nullable BlockPos pos) {
		this.elementalMasonry$campSecondaryPos = pos != null ? pos.immutable() : null;
	}

	@Override
	@Nullable
	public BlockPos elementalMasonry$getCampCenterPos() {
		return this.elementalMasonry$campCenterPos;
	}

	@Override
	public void elementalMasonry$setCampCenterPos(@Nullable BlockPos pos) {
		this.elementalMasonry$campCenterPos = pos != null ? pos.immutable() : null;
	}

	@Unique
	private void elementalMasonry$lockCommunityProfession(VillagerData data) {
		Villager self = (Villager) (Object) this;
		if (!self.level().isClientSide
				&& ModVillagers.isCustomCommunityProfession(data.getProfession())
				&& this.getVillagerXp() < 1) {
			// Locking XP >= 1 prevents vanilla's ResetProfession AI from stripping custom professions
			// to unemployed or letting them switch to another nearby workstation.
			this.setVillagerXp(1);
		}
	}

	@Inject(method = "setVillagerData", at = @At("TAIL"))
	private void elementalMasonry$onSetVillagerData(VillagerData data, CallbackInfo ci) {
		this.elementalMasonry$lockCommunityProfession(data);
	}

	@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
	private void elementalMasonry$onAddAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
		if (this.elementalMasonry$shamanCampId != null) {
			compound.putUUID(TAG_SHAMAN_CAMP_ID, this.elementalMasonry$shamanCampId);
		}
		if (this.elementalMasonry$campHomePos != null) {
			compound.putLong(TAG_CAMP_HOME, this.elementalMasonry$campHomePos.asLong());
		}
		if (this.elementalMasonry$campSecondaryPos != null) {
			compound.putLong(TAG_CAMP_SECONDARY, this.elementalMasonry$campSecondaryPos.asLong());
		}
		if (this.elementalMasonry$campCenterPos != null) {
			compound.putLong(TAG_CAMP_CENTER, this.elementalMasonry$campCenterPos.asLong());
		}
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void elementalMasonry$onReadAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
		this.elementalMasonry$shamanCampId = compound.hasUUID(TAG_SHAMAN_CAMP_ID)
				? compound.getUUID(TAG_SHAMAN_CAMP_ID)
				: null;
		this.elementalMasonry$campHomePos = compound.contains(TAG_CAMP_HOME)
				? BlockPos.of(compound.getLong(TAG_CAMP_HOME))
				: null;
		this.elementalMasonry$campSecondaryPos = compound.contains(TAG_CAMP_SECONDARY)
				? BlockPos.of(compound.getLong(TAG_CAMP_SECONDARY))
				: null;
		this.elementalMasonry$campCenterPos = compound.contains(TAG_CAMP_CENTER)
				? BlockPos.of(compound.getLong(TAG_CAMP_CENTER))
				: null;
		this.elementalMasonry$lockCommunityProfession(this.getVillagerData());
	}

	@Inject(method = "customServerAiStep", at = @At("HEAD"))
	private void elementalMasonry$beforeAiStep(CallbackInfo ci) {
		this.elementalMasonry$lockCommunityProfession(this.getVillagerData());
		this.elementalMasonry$tickCampBehavior();
	}

	@Inject(method = "canBreed", at = @At("HEAD"), cancellable = true)
	private void elementalMasonry$preventCampBreeding(CallbackInfoReturnable<Boolean> cir) {
		if (ModVillagers.isCustomCommunityProfession(this.getVillagerData().getProfession())) {
			cir.setReturnValue(false);
		}
	}

	@Unique
	private void elementalMasonry$tickCampBehavior() {
		Villager self = (Villager) (Object) this;
		if (self.level().isClientSide || self.isBaby() || this.elementalMasonry$campHomePos == null) {
			return;
		}
		VillagerProfession profession = this.getVillagerData().getProfession();
		if (!ModVillagers.isCustomCommunityProfession(profession)) {
			return;
		}

		this.elementalMasonry$campAiTick++;

		if (profession == ModVillagers.SHAMAN) {
			// Elder Shaman stays inside the big tent, occasionally walks to the bonfire side for ~15s, then returns inside
			if (this.elementalMasonry$campSecondaryPos != null) {
				if (!this.elementalMasonry$visitingSecondary && this.elementalMasonry$campAiTick >= 1400) {
					this.elementalMasonry$visitingSecondary = true;
					this.elementalMasonry$campAiTick = 0;
				} else if (this.elementalMasonry$visitingSecondary && this.elementalMasonry$campAiTick >= 300) {
					this.elementalMasonry$visitingSecondary = false;
					this.elementalMasonry$campAiTick = 0;
				}
			}
			BlockPos target = (this.elementalMasonry$visitingSecondary && this.elementalMasonry$campSecondaryPos != null)
					? this.elementalMasonry$campSecondaryPos
					: this.elementalMasonry$campHomePos;
			if (self.tickCount % 20 == 0 && self.blockPosition().distSqr(target) > 6.0) {
				self.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				self.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.52);
			}
		} else if (profession == ModVillagers.STONESHAPER_MERCHANT) {
			// Merchant stays behind his shop counter, barely ever leaves except for a brief quick stroll
			if (this.elementalMasonry$campSecondaryPos != null) {
				if (!this.elementalMasonry$visitingSecondary && this.elementalMasonry$campAiTick >= 2400) {
					this.elementalMasonry$visitingSecondary = true;
					this.elementalMasonry$campAiTick = 0;
				} else if (this.elementalMasonry$visitingSecondary && this.elementalMasonry$campAiTick >= 220) {
					this.elementalMasonry$visitingSecondary = false;
					this.elementalMasonry$campAiTick = 0;
				}
			}
			BlockPos target = (this.elementalMasonry$visitingSecondary && this.elementalMasonry$campSecondaryPos != null)
					? this.elementalMasonry$campSecondaryPos
					: this.elementalMasonry$campHomePos;
			if (self.tickCount % 15 == 0 && self.blockPosition().distSqr(target) > 2.5) {
				self.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				self.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 0.50);
			}
		} else if (profession == ModVillagers.GEODE_TENDER) {
			// Geode Caretaker never leaves the camp, moving between his house, the geode pen by the gate, and the bonfire
			BlockPos center = this.elementalMasonry$campCenterPos != null
					? this.elementalMasonry$campCenterPos
					: this.elementalMasonry$campHomePos;
			if (self.tickCount % 20 == 0 && self.blockPosition().distSqr(center) > 20.0 * 20.0) {
				self.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				self.getNavigation().moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 0.55);
				return;
			}
			this.elementalMasonry$tenderPhaseTicks++;
			if (this.elementalMasonry$tenderPhaseTicks >= 360) {
				this.elementalMasonry$tenderPhaseTicks = 0;
				int roll = self.getRandom().nextInt(3);
				BlockPos dest;
				if (roll == 0) {
					dest = this.elementalMasonry$campHomePos;
				} else if (roll == 1) {
					dest = this.elementalMasonry$campSecondaryPos != null ? this.elementalMasonry$campSecondaryPos : center;
				} else {
					// Keep stroll points in a safe ring (>= 3 blocks away from the 3x3 central bonfire)
					int dx = 0;
					int dz = 0;
					for (int attempt = 0; attempt < 12; attempt++) {
						dx = self.getRandom().nextInt(9) - 4;
						dz = self.getRandom().nextInt(9) - 4;
						if (Math.abs(dx) >= 3 || Math.abs(dz) >= 3) {
							break;
						}
					}
					if (Math.abs(dx) < 3 && Math.abs(dz) < 3) {
						dx = 3;
						dz = 3;
					}
					dest = center.offset(dx, 0, dz);
				}
				self.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				self.getNavigation().moveTo(dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5, 0.50);
			}
		}
	}

	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
	private void elementalMasonry$onCommunityInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
		Villager self = (Villager) (Object) this;
		VillagerProfession profession = this.getVillagerData().getProfession();
		if (!ModVillagers.isCustomCommunityProfession(profession) || self.isBaby()) {
			return;
		}
		if (self.level().isClientSide) {
			cir.setReturnValue(InteractionResult.SUCCESS);
			return;
		}
		if (!(player instanceof ServerPlayer serverPlayer)) {
			return;
		}

		if (profession == ModVillagers.SHAMAN) {
			ModNetworking.sendShamanTrials(serverPlayer, this.elementalMasonry$shamanCampId);
			cir.setReturnValue(InteractionResult.CONSUME);
			return;
		}

		if (profession == ModVillagers.GEODE_TENDER) {
			cir.setReturnValue(InteractionResult.CONSUME);
			return;
		}

		if (profession == ModVillagers.STONESHAPER_MERCHANT) {
			ShamanProgressionState progression = ShamanProgressionState.get(serverPlayer.server);
			if (!progression.hasCompletedIntro(serverPlayer.getUUID())) {
				serverPlayer.displayClientMessage(
						Component.literal("We can only sell to official Shamans. Speak with the Shaman Elder to complete your initiation!")
								.withStyle(ChatFormatting.YELLOW),
						true
				);
				cir.setReturnValue(InteractionResult.CONSUME);
				return;
			}
			int campRank = 1;
			if (this.elementalMasonry$shamanCampId != null) {
				campRank = progression
						.getOrCreate(serverPlayer.getUUID())
						.getCampRank(this.elementalMasonry$shamanCampId);
			}
			MerchantOffers current = ((AbstractVillager) (Object) this).getOffers();
			current.clear();
			current.addAll(ShamanMerchantOffers.buildOffers(campRank));
			return;
		}
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void elementalMasonry$shamanAmbientParticles(CallbackInfo ci) {
		Villager self = (Villager) (Object) this;
		if (!self.level().isClientSide || self.isBaby() || self.isInvisible() || ModVillagers.SHAMAN == null) {
			return;
		}
		VillagerData data = this.getVillagerData();
		if (data.getProfession() != ModVillagers.SHAMAN) {
			return;
		}

		boolean spirit = ModVillagers.isSpiritVariant(data.getType());
		if (spirit) {
			// Swirling cyan spirit wisps like Ref 2
			if (self.tickCount % 4 == 0) {
				double angle = self.tickCount * 0.16;
				double radius = 0.55 + (self.getRandom().nextDouble() - 0.5) * 0.18;
				double px = self.getX() + Math.cos(angle) * radius;
				double py = self.getY() + 0.35 + ((self.tickCount % 40) / 40.0) * 1.25;
				double pz = self.getZ() + Math.sin(angle) * radius;
				self.level().addParticle(SPIRIT_WISP, px, py, pz, 0.0, 0.015, 0.0);
			}
			if (self.getRandom().nextInt(26) == 0) {
				self.level().addParticle(
						ParticleTypes.END_ROD,
						self.getX() + (self.getRandom().nextDouble() - 0.5) * 0.8,
						self.getY() + 0.6 + self.getRandom().nextDouble() * 1.1,
						self.getZ() + (self.getRandom().nextDouble() - 0.5) * 0.8,
						0.0, 0.01, 0.0
				);
			}
		} else {
			// Subtle mystic blue motes around the Ivory Shaman's ram-skull staff (Ref 1)
			if (self.tickCount % 10 == 0) {
				double px = self.getX() + (self.getRandom().nextDouble() - 0.5) * 0.9;
				double py = self.getY() + 0.8 + self.getRandom().nextDouble() * 1.1;
				double pz = self.getZ() + (self.getRandom().nextDouble() - 0.5) * 0.9;
				self.level().addParticle(IVORY_MOTE, px, py, pz, 0.0, 0.012, 0.0);
			}
		}
	}
}
