package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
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

	private ModBlockEntities() {
	}

	public static void registerAll() {
	}
}
