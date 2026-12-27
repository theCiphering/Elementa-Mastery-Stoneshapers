package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.mixin.StructureTemplatePoolAccessor;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.ArrayList;
import java.util.List;

public final class VillagePoolInjector {
	public static final String INIT_SHAMAN_TAG = "elemental_masonry_init_shaman";
	private static final String SHAMAN_HUT_TEMPLATE = ElementalMasonry.MOD_ID + ":village/shaman_hut";
	private static final int RARE_WEIGHT = 1;

	private static final List<ResourceKey<StructureTemplatePool>> VILLAGE_HOUSE_POOLS = List.of(
			poolKey("minecraft:village/plains/houses"),
			poolKey("minecraft:village/taiga/houses"),
			poolKey("minecraft:village/snowy/houses"),
			poolKey("minecraft:village/desert/houses"),
			poolKey("minecraft:village/savanna/houses"));

	private VillagePoolInjector() {
	}

	private static ResourceKey<StructureTemplatePool> poolKey(String id) {
		return ResourceKey.create(Registries.TEMPLATE_POOL, ResourceLocation.parse(id));
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			Registry<StructureTemplatePool> pools = server.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
			StructurePoolElement hutElement = StructurePoolElement.single(SHAMAN_HUT_TEMPLATE)
					.apply(StructureTemplatePool.Projection.RIGID);

			int injectedCount = 0;
			for (ResourceKey<StructureTemplatePool> key : VILLAGE_HOUSE_POOLS) {
				StructureTemplatePool pool = pools.get(key);
				if (pool == null) {
					continue;
				}
				StructureTemplatePoolAccessor accessor = (StructureTemplatePoolAccessor) pool;
				boolean alreadyPresent = accessor.elementalMasonry$getTemplates().stream()
						.anyMatch(e -> e.toString().contains(SHAMAN_HUT_TEMPLATE));
				if (alreadyPresent) {
					continue;
				}

				List<Pair<StructurePoolElement, Integer>> mutableRaw = new ArrayList<>(
						accessor.elementalMasonry$getRawTemplates());
				mutableRaw.add(Pair.of(hutElement, RARE_WEIGHT));
				accessor.elementalMasonry$setRawTemplates(mutableRaw);

				for (int i = 0; i < RARE_WEIGHT; i++) {
					accessor.elementalMasonry$getTemplates().add(hutElement);
				}
				injectedCount++;
			}
			ElementalMasonry.LOGGER.info("Injected rare Shaman Hut into {} vanilla village house pools (weight={})",
					injectedCount, RARE_WEIGHT);
		});

		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof Villager villager
					&& ModVillagers.STONESHAPER_MERCHANT != null
					&& villager.getTags().contains(INIT_SHAMAN_TAG)) {
				villager.removeTag(INIT_SHAMAN_TAG);
				VillagerType biomeType = VillagerType.byBiome(world.getBiome(villager.blockPosition()));
				villager.setVillagerData(villager.getVillagerData()
						.setType(biomeType)
						.setProfession(ModVillagers.STONESHAPER_MERCHANT)
						.setLevel(1));
				villager.setVillagerXp(1);
				if (villager instanceof ShamanHolder holder) {
					holder.elementalMasonry$setShamanCampId(null);
				}
				villager.setPersistenceRequired();
			}
		});
	}
}
