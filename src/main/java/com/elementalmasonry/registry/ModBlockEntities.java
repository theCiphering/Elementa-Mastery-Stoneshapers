package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.entity.BonfireBlockEntity;
import com.elementalmasonry.block.entity.GeodeFillerBlockEntity;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<StoneshapingFurnaceBlockEntity> STONESHAPING_FURNACE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			ElementalMasonry.id("stoneshaping_furnace"),
			BlockEntityType.Builder.of(StoneshapingFurnaceBlockEntity::new, ModBlocks.STONESHAPING_FURNACE_BASE).build(null)
	);

	public static final BlockEntityType<ShamanTotemBlockEntity> SHAMAN_TOTEM = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			ElementalMasonry.id("shaman_totem"),
			BlockEntityType.Builder.of(ShamanTotemBlockEntity::new, ModBlocks.SHAMAN_TOTEM).build(null)
	);

	public static final BlockEntityType<GeodeFillerBlockEntity> GEODE_FILLER = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			ElementalMasonry.id("geode_filler"),
			BlockEntityType.Builder.of(GeodeFillerBlockEntity::new, ModBlocks.GEODE_FILLER).build(null)
	);

	public static final BlockEntityType<BonfireBlockEntity> BONFIRE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			ElementalMasonry.id("bonfire"),
			BlockEntityType.Builder.of(BonfireBlockEntity::new, ModBlocks.BONFIRE).build(null)
	);

	private ModBlockEntities() {
	}

	public static void registerAll() {
	}
}
