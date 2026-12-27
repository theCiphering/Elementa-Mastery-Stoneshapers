package com.elementalmasonry.shaman;

import com.elementalmasonry.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.Optional;

/**
 * Consistent, non-RNG Emerald trade catalog for Shaman Merchants.
 * Higher-tier Hollow Geodes unlock as the player raises their Camp Rank in that camp.
 */
public final class ShamanMerchantOffers {
	private ShamanMerchantOffers() {
	}

	public static MerchantOffers buildOffers(int campRank) {
		MerchantOffers offers = new MerchantOffers();

		// Rank I (always available)
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 1),
				new ItemStack(ModItems.EMPTY_TOTEM, 1),
				64, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 1),
				new ItemStack(ModItems.CRUDE_HOLLOW_GEODE, 1),
				64, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 5),
				new ItemStack(ModItems.RESONANT_BELL, 1),
				16, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.AMETHYST_SHARD, 6),
				new ItemStack(Items.EMERALD, 2),
				64, 0, 0.0f
		));

		// Rank II (unlocked at Camp Rank II+)
		if (campRank >= 2) {
			offers.add(new MerchantOffer(
					new ItemCost(Items.EMERALD, 8),
					Optional.of(new ItemCost(Items.AMETHYST_SHARD, 1)),
					new ItemStack(ModItems.POLISHED_HOLLOW_GEODE, 1),
					64, 0, 0.0f
			));
		}

		// Rank III (unlocked at Camp Rank III)
		if (campRank >= 3) {
			offers.add(new MerchantOffer(
					new ItemCost(Items.EMERALD, 16),
					Optional.of(new ItemCost(ModItems.INFUSED_STONE, 1)),
					new ItemStack(ModItems.GILDED_HOLLOW_GEODE, 1),
					64, 0, 0.0f
			));
		}

		return offers;
	}

	public static MerchantOffers buildGeodeTenderOffers() {
		MerchantOffers offers = new MerchantOffers();
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 2),
				new ItemStack(Items.AMETHYST_SHARD, 4),
				64, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 3),
				new ItemStack(Items.MOSS_CARPET, 6),
				64, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 4),
				new ItemStack(Items.LEAD, 2),
				32, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.EMERALD, 5),
				new ItemStack(Items.NAME_TAG, 1),
				16, 0, 0.0f
		));
		offers.add(new MerchantOffer(
				new ItemCost(Items.CALCITE, 12),
				new ItemStack(Items.EMERALD, 1),
				64, 0, 0.0f
		));
		return offers;
	}
}
