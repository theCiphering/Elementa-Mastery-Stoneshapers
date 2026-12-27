package com.elementalmasonry.mixin;

import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.elementalmasonry.shaman.ShamanMerchantOffers;
import com.elementalmasonry.shaman.ShamanProgressionState;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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

	private static final DustParticleOptions SPIRIT_WISP =
			new DustParticleOptions(new Vector3f(0.36f, 0.90f, 1.0f), 0.85f);
	private static final DustParticleOptions IVORY_MOTE =
			new DustParticleOptions(new Vector3f(0.32f, 0.82f, 0.96f), 0.65f);

	@Unique
	@Nullable
	private UUID elementalMasonry$shamanCampId;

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
	}

	@Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
	private void elementalMasonry$onReadAdditionalSaveData(CompoundTag compound, CallbackInfo ci) {
		this.elementalMasonry$shamanCampId = compound.hasUUID(TAG_SHAMAN_CAMP_ID)
				? compound.getUUID(TAG_SHAMAN_CAMP_ID)
				: null;
		this.elementalMasonry$lockCommunityProfession(this.getVillagerData());
	}

	@Inject(method = "customServerAiStep", at = @At("HEAD"))
	private void elementalMasonry$beforeAiStep(CallbackInfo ci) {
		this.elementalMasonry$lockCommunityProfession(this.getVillagerData());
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

		if (profession == ModVillagers.STONESHAPER_MERCHANT) {
			int campRank = 1;
			if (this.elementalMasonry$shamanCampId != null) {
				campRank = ShamanProgressionState.get(serverPlayer.server)
						.getOrCreate(serverPlayer.getUUID())
						.getCampRank(this.elementalMasonry$shamanCampId);
			}
			MerchantOffers current = ((AbstractVillager) (Object) this).getOffers();
			current.clear();
			current.addAll(ShamanMerchantOffers.buildOffers(campRank));
			return;
		}

		if (profession == ModVillagers.GEODE_TENDER) {
			MerchantOffers current = ((AbstractVillager) (Object) this).getOffers();
			current.clear();
			current.addAll(ShamanMerchantOffers.buildGeodeTenderOffers());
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
