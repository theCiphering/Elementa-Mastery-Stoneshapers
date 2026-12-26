package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModItems;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;

import java.nio.file.Files;
import java.nio.file.Path;

public final class TestingRoomBuilder {
	private static final String FLAG_FILE = "build_test_room.flag";
	private static boolean patchLevelDatOnStop = false;

	private TestingRoomBuilder() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(Commands.literal("testroom")
						.requires(source -> source.hasPermission(2))
						.executes(ctx -> {
							ServerLevel level = ctx.getSource().getLevel();
							BlockPos origin = BlockPos.containing(ctx.getSource().getPosition()).below();
							buildRoom(level, origin);
							ctx.getSource().sendSuccess(() -> Component.literal("Built expanded Elemental Testing Arena with Safe Zone!"), true);
							return 1;
						}))
		);

		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			Path flag = server.getServerDirectory().resolve(FLAG_FILE);
			if (!Files.exists(flag)) {
				return;
			}
			try {
				Files.deleteIfExists(flag);
			} catch (Exception e) {
				ElementalMasonry.LOGGER.warn("Could not delete {}", FLAG_FILE, e);
			}
			buildDefaultSave(server);
			patchLevelDatOnStop = true;
			server.halt(false);
		});

		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			if (!patchLevelDatOnStop) {
				return;
			}
			patchLevelDatOnStop = false;
			Path levelDat = server.getServerDirectory()
					.resolve("saves")
					.resolve("Elemental Testing Room")
					.resolve("level.dat");
			if (!Files.exists(levelDat)) {
				return;
			}
			try {
				CompoundTag root = NbtIo.readCompressed(levelDat, NbtAccounter.unlimitedHeap());
				CompoundTag data = root.getCompound("Data");
				data.putString("LevelName", "Elemental Testing Room");
				data.putBoolean("allowCommands", true);
				data.putInt("GameType", GameType.CREATIVE.getId());
				NbtIo.writeCompressed(root, levelDat);
				ElementalMasonry.LOGGER.info("Patched {} for Singleplayer Creative + Cheats", levelDat);
			} catch (Exception e) {
				ElementalMasonry.LOGGER.warn("Could not patch level.dat", e);
			}
		});
	}

	private static void buildDefaultSave(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		GameRules rules = server.getGameRules();
		rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
		rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
		rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
		rules.getRule(GameRules.RULE_KEEPINVENTORY).set(true, server);

		overworld.setDayTime(6000L);
		overworld.setWeatherParameters(1000000, 0, false, false);
		server.setDefaultGameType(GameType.CREATIVE);

		BlockPos floorCenter = new BlockPos(0, -60, 0);
		buildRoom(overworld, floorCenter);
		// Spawn inside the enclosed Safe Zone facing north out over the arena
		overworld.setDefaultSpawnPos(floorCenter.offset(0, 1, 15), 180.0f);
		ElementalMasonry.LOGGER.info("Generated expanded Elemental Testing Room save at {}", floorCenter);
	}

	public static void buildRoom(ServerLevel level, BlockPos center) {
		int cx = center.getX();
		int cy = center.getY();
		int cz = center.getZ();

		// Large 49 x 41 open-air testing arena
		int minX = cx - 24;
		int maxX = cx + 24;
		int minZ = cz - 20;
		int maxZ = cz + 20;
		int wallTopY = cy + 10;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				boolean isBorder = (x == minX || x == maxX || z == minZ || z == maxZ);
				boolean isInnerFrame = (x == minX + 1 || x == maxX - 1 || z == minZ + 1 || z == maxZ - 1);
				boolean isLantern = ((x - cx) % 8 == 0) && ((z - cz) % 8 == 0) && !isBorder;
				BlockState floor;
				if (isBorder) {
					floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
				} else if (isLantern) {
					floor = Blocks.SEA_LANTERN.defaultBlockState();
				} else if (isInnerFrame) {
					floor = Blocks.STONE_BRICKS.defaultBlockState();
				} else {
					floor = ((x + z) & 1) == 0
							? Blocks.SMOOTH_STONE.defaultBlockState()
							: Blocks.POLISHED_ANDESITE.defaultBlockState();
				}
				level.setBlock(new BlockPos(x, cy, z), floor, Block.UPDATE_ALL);

				for (int y = cy + 1; y <= wallTopY; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (isBorder) {
						boolean isPillar = ((x - cx) % 8 == 0) || ((z - cz) % 8 == 0);
						boolean isWindow = !isPillar && y >= cy + 3 && y <= cy + 7;
						BlockState wall;
						if (y == wallTopY) {
							wall = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
						} else if (isWindow) {
							wall = Blocks.GLASS.defaultBlockState();
						} else {
							wall = isPillar ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState();
						}
						level.setBlock(pos, wall, Block.UPDATE_ALL);
					} else {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
					}
				}
			}
		}

		// Natural stony outcrop pad on the west side for testing Cobbler camouflage!
		for (int x = cx - 20; x <= cx - 12; x++) {
			for (int z = cz - 4; z <= cz + 4; z++) {
				Block stoneBlock = ((x * 3 + z) % 4 == 0) ? Blocks.COBBLESTONE : Blocks.STONE;
				level.setBlock(new BlockPos(x, cy, z), stoneBlock.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		placeSign(level, new BlockPos(cx - 16, cy + 1, cz - 5), 0,
				"STONE PATCH", "Test Cobbler", "Camouflage &", "Shell Recoil!");

		// Granite Patch on the east side for testing Living Granite & Resonant Bell
		for (int x = cx + 12; x <= cx + 20; x++) {
			for (int z = cz - 4; z <= cz + 4; z++) {
				level.setBlock(new BlockPos(x, cy, z), Blocks.GRANITE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		placeSign(level, new BlockPos(cx + 16, cy + 1, cz - 5), 0,
				"GRANITE PATCH", "Ring Bell or", "Mine w/ Granite", "Tool Nearby!");

		// 3 Showcase Plinths along the north end of the arena (no mobs spawned!)
		buildShowcaseStation(level, cx - 12, cy, cz - 14,
				ModBlocks.EMBERSTONE, ModBlocks.EMBERCOBBLESTONE,
				"Emberstone", "Ranged Rocks", "Drops 3-4 Cobble", "Blast -> Shard");

		buildShowcaseStation(level, cx, cy, cz - 14,
				Blocks.STONE, Blocks.COBBLESTONE,
				"Cobbler", "Shy Stone Critter", "Drops Cobble &", "Infused Stone");

		buildShowcaseStation(level, cx + 12, cy, cz - 14,
				ModBlocks.TAIGASTONE, ModBlocks.TAIGACOBBLESTONE,
				"Taigastone", "Deep Frost Melee", "Drops 3-4 Cobble", "Blast -> Shard");

		// Enclosed Glass-Walled Safe Zone Sanctuary on the south side (x = -7..7, z = 11..19)
		buildSafeZone(level, cx, cy, cz);
	}

	private static void buildSafeZone(ServerLevel level, int cx, int cy, int cz) {
		int sxMin = cx - 7;
		int sxMax = cx + 7;
		int szMin = cz + 11;
		int szMax = cz + 19;
		int roofY = cy + 5;

		for (int x = sxMin; x <= sxMax; x++) {
			for (int z = szMin; z <= szMax; z++) {
				boolean isEdge = (x == sxMin || x == sxMax || z == szMin || z == szMax);
				boolean isCorner = (x == sxMin || x == sxMax) && (z == szMin || z == szMax);
				boolean isNorthDoor = (z == szMin) && (x >= cx - 1 && x <= cx + 1);
				boolean isLantern = (x == cx - 4 || x == cx + 4) && z == cz + 15;

				// Distinct warm wood + lantern Safe Zone floor
				BlockState floor;
				if (isLantern) {
					floor = Blocks.SEA_LANTERN.defaultBlockState();
				} else if (isEdge) {
					floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
				} else {
					floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
				}
				level.setBlock(new BlockPos(x, cy, z), floor, Block.UPDATE_ALL);

				// Safe Zone walls & panoramic glass windows
				for (int y = cy + 1; y < roofY; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (isEdge) {
						if (isNorthDoor && (y == cy + 1 || y == cy + 2)) {
							if (y == cy + 1) {
								level.setBlock(pos, Blocks.OAK_FENCE_GATE.defaultBlockState()
										.setValue(FenceGateBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
							} else {
								level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
							}
						} else if (isCorner || y == cy + 1 && !isNorthDoor) {
							level.setBlock(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), Block.UPDATE_ALL);
						} else {
							level.setBlock(pos, Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
						}
					} else {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
					}
				}

				// Solid glass + deepslate framed roof (blocks thrown boulders & mobs!)
				BlockState roof = isEdge
						? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
						: Blocks.GLASS.defaultBlockState();
				level.setBlock(new BlockPos(x, roofY, z), roof, Block.UPDATE_ALL);
			}
		}

		// Safe Zone interior workstations & supply chest along the south wall (z = cz + 18)
		BlockPos chestPos = new BlockPos(cx - 2, cy + 1, cz + 18);
		level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		fillSupplyChest(level, chestPos);

		level.setBlock(new BlockPos(cx + 1, cy + 1, cz + 18),
				Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 2, cy + 1, cz + 18),
				Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 3, cy + 1, cz + 18), Blocks.CRAFTING_TABLE.defaultBlockState(), Block.UPDATE_ALL);

		placeSign(level, new BlockPos(cx, cy + 1, cz + 18), 8,
				"SAFE ZONE", "Mobs Can't Enter", "Furnace = Stone", "Blast = Shards");
		placeSign(level, new BlockPos(cx - 3, cy + 1, cz + 12), 8,
				"ARENA EXIT ->", "Close gates to", "stay safe while", "testing Survival!");
	}

	private static void buildShowcaseStation(
			ServerLevel level,
			int x,
			int floorY,
			int z,
			Block stone,
			Block cobble,
			String line1,
			String line2,
			String line3,
			String line4
	) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				Block padBlock = (dx == 0 && dz == 0) ? stone : cobble;
				level.setBlock(new BlockPos(x + dx, floorY, z + dz), padBlock.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		level.setBlock(new BlockPos(x - 1, floorY + 1, z - 1), stone.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(x - 1, floorY + 2, z - 1), stone.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(x + 1, floorY + 1, z - 1), cobble.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(x + 1, floorY + 2, z - 1), cobble.defaultBlockState(), Block.UPDATE_ALL);

		placeSign(level, new BlockPos(x, floorY + 1, z - 1), 0, line1, line2, line3, line4);
	}

	private static void placeSign(ServerLevel level, BlockPos pos, int rotation, String l1, String l2, String l3, String l4) {
		level.setBlock(pos, Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rotation), Block.UPDATE_ALL);
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof SignBlockEntity sign) {
			SignText text = new SignText()
					.setColor(DyeColor.BLACK)
					.setMessage(0, Component.literal(l1))
					.setMessage(1, Component.literal(l2))
					.setMessage(2, Component.literal(l3))
					.setMessage(3, Component.literal(l4));
			sign.setText(text, true);
			sign.setChanged();
		}
	}

	private static void fillSupplyChest(ServerLevel level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof ChestBlockEntity chest)) {
			return;
		}
		int slot = 0;
		chest.setItem(slot++, new ItemStack(ModItems.COBBLER_SPAWN_EGG, 16));
		chest.setItem(slot++, new ItemStack(ModItems.SNOBBLER_SPAWN_EGG, 16));
		chest.setItem(slot++, new ItemStack(ModItems.GRANELING_SPAWN_EGG, 16));
		chest.setItem(slot++, new ItemStack(ModItems.SANDSTONE_SENTINEL_SPAWN_EGG, 16));
		chest.setItem(slot++, new ItemStack(ModItems.EMBERSTONE_ELEMENTAL_SPAWN_EGG, 16));
		chest.setItem(slot++, new ItemStack(ModItems.TAIGASTONE_ELEMENTAL_SPAWN_EGG, 16));

		chest.setItem(slot++, new ItemStack(ModBlocks.STONESHAPING_FURNACE_BASE, 4));
		chest.setItem(slot++, new ItemStack(ModBlocks.STONESHAPING_CHIMNEY, 16));
		chest.setItem(slot++, new ItemStack(ModItems.RESONANT_BELL, 4));
		chest.setItem(slot++, new ItemStack(ModItems.INFUSED_STONE, 32));
		chest.setItem(slot++, new ItemStack(ModItems.GRANITE_SHARD, 32));
		chest.setItem(slot++, new ItemStack(ModItems.EMBER_SHARD, 16));
		chest.setItem(slot++, new ItemStack(ModItems.GLACIAL_SHARD, 16));
		chest.setItem(slot++, new ItemStack(Items.AMETHYST_SHARD, 32));
		chest.setItem(slot++, new ItemStack(Items.LAVA_BUCKET));
		chest.setItem(slot++, new ItemStack(Items.IRON_PICKAXE));
		chest.setItem(slot++, new ItemStack(Items.GOLDEN_SWORD));

		chest.setItem(slot++, new ItemStack(Items.DIAMOND_PICKAXE));
		ItemStack silkPick = new ItemStack(Items.DIAMOND_PICKAXE);
		Holder<Enchantment> silkTouch = level.registryAccess()
				.lookupOrThrow(Registries.ENCHANTMENT)
				.getOrThrow(Enchantments.SILK_TOUCH);
		silkPick.enchant(silkTouch, 1);
		chest.setItem(slot++, silkPick);

		chest.setItem(slot++, new ItemStack(Items.COAL, 64));
		chest.setItem(slot++, new ItemStack(Items.DIAMOND_SWORD));
		chest.setItem(slot++, new ItemStack(Items.SHIELD));
		chest.setItem(slot++, new ItemStack(Items.IRON_HELMET));
		chest.setItem(slot++, new ItemStack(Items.IRON_CHESTPLATE));
		chest.setItem(slot++, new ItemStack(Items.IRON_LEGGINGS));
		chest.setItem(slot++, new ItemStack(Items.IRON_BOOTS));
		chest.setItem(slot++, new ItemStack(Items.COOKED_BEEF, 64));
		chest.setChanged();
	}
}
