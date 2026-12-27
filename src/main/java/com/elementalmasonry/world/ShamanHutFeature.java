package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ShamanHutFeature extends Feature<NoneFeatureConfiguration> {
	public static final ResourceKey<LootTable> LOOT_TABLE =
			ResourceKey.create(Registries.LOOT_TABLE, ElementalMasonry.id("chests/shaman_hut"));

	public ShamanHutFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();
		RandomSource rand = context.random();

		if (!isValidGround(level.getBlockState(origin.below()))) {
			return false;
		}
		if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above(5))) {
			return false;
		}

		placeHut(level, origin, Direction.SOUTH, rand, true);
		return true;
	}

	public static boolean isValidGround(BlockState below) {
		return below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.STONE)
				|| below.is(Blocks.GRAVEL) || below.is(Blocks.PODZOL) || below.is(Blocks.COARSE_DIRT)
				|| below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.SAND) || below.is(Blocks.SANDSTONE)
				|| below.is(Blocks.TERRACOTTA) || below.is(Blocks.RED_SAND) || below.is(Blocks.MUD);
	}

	public static void placeHut(WorldGenLevel level, BlockPos origin, RandomSource rand, boolean spawnShaman) {
		placeHut(level, origin, Direction.SOUTH, rand, spawnShaman);
	}

	public static void placeHut(WorldGenLevel level, BlockPos origin, Direction facing, RandomSource rand, boolean spawnShaman) {
		placeHut(level, origin, facing, rand, spawnShaman, ModVillagers.SHAMAN, null);
	}

	/**
	 * Places the 9x8x9 Bone-Dome Shaman Hut rotated so its entrance & totems face {@code facing}.
	 * Local coordinates assume the default SOUTH-facing orientation (+Z = doorway front).
	 */
	public static void placeHut(
			WorldGenLevel level,
			BlockPos origin,
			Direction facing,
			RandomSource rand,
			boolean spawnShaman,
			VillagerProfession profession,
			@Nullable UUID campId
	) {
		Rotation rot = rotationFromSouth(facing);
		VillagerType biomeType = profession == ModVillagers.SHAMAN
				? ModVillagers.resolveShamanVariantType(level, origin)
				: VillagerType.byBiome(level.getBiome(origin));
		boolean spirit = ModVillagers.isSpiritVariant(biomeType);

		// 1. Clear rounded interior & lay dark cobbled deepslate base + slope foundation fill
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				int r2 = dx * dx + dz * dz;
				if (r2 > 20) continue;

				for (int dy = 0; dy <= 7; dy++) {
					level.setBlock(transformPos(origin, dx, dy, dz, rot), Blocks.AIR.defaultBlockState(), 2);
				}

				if (r2 <= 18) {
					BlockState floor = rand.nextInt(4) == 0
							? Blocks.DEEPSLATE_TILES.defaultBlockState()
							: (rand.nextInt(3) == 0 ? Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState() : Blocks.COBBLED_DEEPSLATE.defaultBlockState());
					level.setBlock(transformPos(origin, dx, -1, dz, rot), floor, 2);

					// Extend foundation down up to 6 blocks on slopes so the hut never floats
					for (int dy = -2; dy >= -7; dy--) {
						BlockPos p = transformPos(origin, dx, dy, dz, rot);
						BlockState existing = level.getBlockState(p);
						if (!existing.isAir() && !existing.canBeReplaced()) {
							break;
						}
						level.setBlock(p, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 2);
					}
				}
			}
		}

		// 2. Dark timber palisade walls (rounded ring at 10 <= r^2 <= 16, y = 0..2)
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				int r2 = dx * dx + dz * dz;
				boolean isWall = r2 >= 10 && r2 <= 16;
				if (!isWall) continue;

				// Leave doorway open on local +Z face (dx = -1..1, dz >= 3)
				if (dz >= 3 && Math.abs(dx) <= 1) {
					continue;
				}

				BlockState logState = ((dx + dz) & 1) == 0
						? Blocks.DARK_OAK_LOG.defaultBlockState()
						: Blocks.SPRUCE_LOG.defaultBlockState();
				for (int dy = 0; dy <= 2; dy++) {
					level.setBlock(transformPos(origin, dx, dy, dz, rot), logState, 2);
				}
			}
		}

		// Upward dripstone "tusks" around the dark stone plinth
		BlockState tusk = Blocks.POINTED_DRIPSTONE.defaultBlockState()
				.setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.UP)
				.setValue(PointedDripstoneBlock.THICKNESS, DripstoneThickness.TIP);
		int[][] tuskOffsets = {{-4, -2}, {-4, 2}, {4, -2}, {4, 2}, {-2, -4}, {2, -4}, {-3, 3}, {3, 3}};
		for (int[] t : tuskOffsets) {
			BlockPos tuskPos = transformPos(origin, t[0], 0, t[1], rot);
			if (level.isEmptyBlock(tuskPos)) {
				level.setBlock(tuskPos, tusk, 2);
			}
		}

		// 3. Entrance Totem Pillars (2-tall Shaman Totems flanking doorway)
		BlockState totem = ModBlocks.SHAMAN_TOTEM.defaultBlockState()
				.setValue(ShamanTotemBlock.FACING, Direction.SOUTH)
				.rotate(rot);
		level.setBlock(transformPos(origin, -2, 0, 4, rot), totem, 2);
		level.setBlock(transformPos(origin, -2, 1, 4, rot), totem, 2);
		level.setBlock(transformPos(origin, 2, 0, 4, rot), totem, 2);
		level.setBlock(transformPos(origin, 2, 1, 4, rot), totem, 2);

		// Archway lintel & horned skull crest above the entrance
		BlockState boneX = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X).rotate(rot);
		BlockState boneY = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		BlockState boneZ = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z).rotate(rot);
		level.setBlock(transformPos(origin, -1, 2, 3, rot), boneY, 2);
		level.setBlock(transformPos(origin, 1, 2, 3, rot), boneY, 2);
		level.setBlock(transformPos(origin, -1, 3, 3, rot), boneX, 2);
		level.setBlock(transformPos(origin, 0, 3, 3, rot), boneX, 2);
		level.setBlock(transformPos(origin, 1, 3, 3, rot), boneX, 2);
		// Horned bone keystone crest over entrance (no rare skeleton skulls!)
		level.setBlock(transformPos(origin, 0, 3, 4, rot), boneY, 2);
		level.setBlock(transformPos(origin, -1, 3, 4, rot), tusk, 2);
		level.setBlock(transformPos(origin, 1, 3, 4, rot), tusk, 2);

		// 4. Ribbed Bone-and-Ivory Domed Roof (y = 3..6)
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				int r2 = dx * dx + dz * dz;
				if (r2 < 10 || r2 > 17) continue;
				if (dz >= 3 && Math.abs(dx) <= 1) continue;
				level.setBlock(transformPos(origin, dx, 3, dz, rot), pickBoneRoofRib(dx, dz, boneX, boneZ, boneY, rand), 2);
			}
		}
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				int r2 = dx * dx + dz * dz;
				if (r2 < 5 || r2 > 11) continue;
				level.setBlock(transformPos(origin, dx, 4, dz, rot), pickBoneRoofRib(dx, dz, boneX, boneZ, boneY, rand), 2);
			}
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				int r2 = dx * dx + dz * dz;
				if (r2 > 5) continue;
				BlockState roofBlock = (dx == 0 || dz == 0)
						? (Math.abs(dx) > Math.abs(dz) ? boneX : boneZ)
						: Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
				level.setBlock(transformPos(origin, dx, 5, dz, rot), roofBlock, 2);
			}
		}
		level.setBlock(transformPos(origin, 0, 6, 0, rot), boneY, 2);
		level.setBlock(transformPos(origin, 1, 6, 0, rot), Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, -1, 6, 0, rot), Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, 0, 6, 1, rot), Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, 0, 6, -1, rot), Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), 2);

		// 5. Mystic Interior Furnishings
		BlockState hearth = (spirit ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE)
				.defaultBlockState()
				.setValue(CampfireBlock.LIT, true);
		level.setBlock(transformPos(origin, 0, 0, -1, rot), hearth, 2);

		level.setBlock(transformPos(origin, 0, 4, 0, rot),
				(spirit ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(LanternBlock.HANGING, true), 2);

		BlockPos chestPos = transformPos(origin, -2, 0, -1, rot);
		level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST).rotate(rot), 2);
		BlockEntity be = level.getBlockEntity(chestPos);
		if (be instanceof ChestBlockEntity chest) {
			chest.setLootTable(LOOT_TABLE, rand.nextLong());
		}
		level.setBlock(transformPos(origin, 2, 0, -1, rot), Blocks.AMETHYST_BLOCK.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, 2, 1, -1, rot), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, 2, 0, 1, rot), Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 2);
		level.setBlock(transformPos(origin, 2, 1, 1, rot), Blocks.CANDLE.defaultBlockState(), 2);

		BlockState bedFoot = (spirit ? Blocks.CYAN_BED : Blocks.YELLOW_BED).defaultBlockState()
				.setValue(BedBlock.FACING, Direction.EAST)
				.setValue(BedBlock.PART, BedPart.FOOT)
				.rotate(rot);
		BlockState bedHead = (spirit ? Blocks.CYAN_BED : Blocks.YELLOW_BED).defaultBlockState()
				.setValue(BedBlock.FACING, Direction.EAST)
				.setValue(BedBlock.PART, BedPart.HEAD)
				.rotate(rot);
		level.setBlock(transformPos(origin, -1, 0, -2, rot), bedFoot, 2);
		level.setBlock(transformPos(origin, 0, 0, -2, rot), bedHead, 2);

		// 6. Spawn persistent biome-matched Shaman / Stoneshaper Merchant / Geode Tender inside the hut
		if (spawnShaman && profession != null) {
			Villager npc = EntityType.VILLAGER.create(level.getLevel());
			if (npc != null) {
				BlockPos spawnPos = transformPos(origin, 0, 0, 1, rot);
				npc.moveTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.05, spawnPos.getZ() + 0.5, facing.toYRot(), 0.0f);
				npc.setVillagerData(npc.getVillagerData()
						.setType(biomeType)
						.setProfession(profession)
						.setLevel(1));
				npc.setVillagerXp(1);
				if (npc instanceof ShamanHolder holder) {
					holder.elementalMasonry$setShamanCampId(campId);
				}
				npc.setPersistenceRequired();
				level.addFreshEntity(npc);
			}
		}
	}

	public static Rotation rotationFromSouth(Direction facing) {
		return switch (facing) {
			case WEST -> Rotation.CLOCKWISE_90;
			case NORTH -> Rotation.CLOCKWISE_180;
			case EAST -> Rotation.COUNTERCLOCKWISE_90;
			default -> Rotation.NONE;
		};
	}

	public static BlockPos transformPos(BlockPos origin, int dx, int dy, int dz, Rotation rot) {
		return switch (rot) {
			case NONE -> origin.offset(dx, dy, dz);
			case CLOCKWISE_90 -> origin.offset(-dz, dy, dx);
			case CLOCKWISE_180 -> origin.offset(-dx, dy, -dz);
			case COUNTERCLOCKWISE_90 -> origin.offset(dz, dy, -dx);
		};
	}

	private static BlockState pickBoneRoofRib(
			int dx,
			int dz,
			BlockState boneX,
			BlockState boneZ,
			BlockState boneY,
			RandomSource rand
	) {
		if (dx == 0) return boneZ;
		if (dz == 0) return boneX;
		if (Math.abs(dx) == Math.abs(dz)) {
			return Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		}
		if (rand.nextInt(4) == 0) {
			return Blocks.SMOOTH_SANDSTONE.defaultBlockState();
		}
		return Math.abs(dx) > Math.abs(dz) ? boneX : (rand.nextBoolean() ? boneZ : boneY);
	}
}
