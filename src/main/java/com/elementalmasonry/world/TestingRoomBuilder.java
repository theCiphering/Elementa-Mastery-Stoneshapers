package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.entity.LivingAerolithEntity;
import com.elementalmasonry.entity.LivingDripstoneEntity;
import com.elementalmasonry.entity.SandstoneSentinelEntity;
import com.elementalmasonry.shaman.TotemElement;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.registry.ModVillagers;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BlastFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

import java.nio.file.Files;
import java.nio.file.Path;

public final class TestingRoomBuilder {
	private static final String FLAG_FILE = "build_test_room.flag";
	public static final String PLAYGROUND_SAVE_NAME = "Elemental Playground";
	private static boolean patchLevelDatOnStop = false;

	private TestingRoomBuilder() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("testroom")
					.requires(source -> source.hasPermission(2))
					.executes(ctx -> {
						ServerLevel level = ctx.getSource().getLevel();
						BlockPos origin = BlockPos.containing(ctx.getSource().getPosition()).below();
						buildRoom(level, origin);
						ctx.getSource().sendSuccess(() -> Component.literal("Built Elemental Playground at " + origin.toShortString() + "!"), true);
						return 1;
					}));

			dispatcher.register(Commands.literal("playground")
					.requires(source -> source.hasPermission(2))
					.executes(ctx -> {
						ServerLevel level = ctx.getSource().getLevel();
						BlockPos origin = BlockPos.containing(ctx.getSource().getPosition()).below();
						buildRoom(level, origin);
						ctx.getSource().sendSuccess(() -> Component.literal("Built full Elemental Playground at " + origin.toShortString() + "!"), true);
						return 1;
					}));

			dispatcher.register(Commands.literal("shamanhut")
					.requires(source -> source.hasPermission(2))
					.executes(ctx -> {
						ServerLevel level = ctx.getSource().getLevel();
						BlockPos origin = BlockPos.containing(ctx.getSource().getPosition());
						ShamanHutFeature.placeHut(level, origin, Direction.SOUTH, level.random, true);
						ctx.getSource().sendSuccess(() -> Component.literal("Placed Elemental Shaman Hut with biome Shaman!"), true);
						return 1;
					}));

			dispatcher.register(Commands.literal("shamanencampment")
					.requires(source -> source.hasPermission(2))
					.executes(ctx -> placeEncampmentCmd(ctx.getSource(), 3)));

			dispatcher.register(Commands.literal("spawnshaman")
					.requires(source -> source.hasPermission(2))
					.executes(ctx -> spawnNpcAt(ctx.getSource(), ModVillagers.resolveShamanVariantType(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition())), ModVillagers.SHAMAN, "Shaman"))
					.then(Commands.literal("material")
							.executes(ctx -> spawnNpcAt(ctx.getSource(), VillagerType.PLAINS, ModVillagers.SHAMAN, "Material Shaman")))
					.then(Commands.literal("spirit")
							.executes(ctx -> spawnNpcAt(ctx.getSource(), VillagerType.TAIGA, ModVillagers.SHAMAN, "Spirit Shaman")))
					.then(Commands.literal("merchant")
							.executes(ctx -> spawnNpcAt(ctx.getSource(), VillagerType.byBiome(ctx.getSource().getLevel().getBiome(BlockPos.containing(ctx.getSource().getPosition()))), ModVillagers.STONESHAPER_MERCHANT, "Stoneshaper Merchant")))
					.then(Commands.literal("tender")
							.executes(ctx -> spawnNpcAt(ctx.getSource(), VillagerType.byBiome(ctx.getSource().getLevel().getBiome(BlockPos.containing(ctx.getSource().getPosition()))), ModVillagers.GEODE_TENDER, "Geode Tender"))));
		});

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
					.resolve(PLAYGROUND_SAVE_NAME)
					.resolve("level.dat");
			if (!Files.exists(levelDat)) {
				return;
			}
			try {
				CompoundTag root = NbtIo.readCompressed(levelDat, NbtAccounter.unlimitedHeap());
				CompoundTag data = root.getCompound("Data");
				data.putString("LevelName", PLAYGROUND_SAVE_NAME);
				data.putBoolean("allowCommands", true);
				data.putInt("GameType", GameType.CREATIVE.getId());
				NbtIo.writeCompressed(root, levelDat);
				ElementalMasonry.LOGGER.info("Patched {} for Singleplayer Creative + Cheats", levelDat);
			} catch (Exception e) {
				ElementalMasonry.LOGGER.warn("Could not patch level.dat", e);
			}
		});
	}

	private static int placeEncampmentCmd(net.minecraft.commands.CommandSourceStack source, int hutCount) {
		ServerLevel level = source.getLevel();
		BlockPos origin = BlockPos.containing(source.getPosition());
		ShamanEncampmentFeature.placeEncampment(level, origin, Direction.SOUTH, hutCount, level.random);
		source.sendSuccess(() -> Component.literal("Placed " + hutCount + "-hut Elemental Shaman Encampment with Bonfire & Cobbler Pen!"), true);
		return 1;
	}

	private static int spawnNpcAt(net.minecraft.commands.CommandSourceStack source, VillagerType type, VillagerProfession profession, String label) {
		ServerLevel level = source.getLevel();
		Villager npc = EntityType.VILLAGER.create(level);
		if (npc != null && profession != null) {
			var pos = source.getPosition();
			npc.moveTo(pos.x, pos.y, pos.z, source.getRotation().y, 0.0f);
			npc.setVillagerData(npc.getVillagerData()
					.setType(type)
					.setProfession(profession)
					.setLevel(1));
			npc.setVillagerXp(1);
			npc.refreshBrain(level);
			npc.setPersistenceRequired();
			level.addFreshEntity(npc);
			source.sendSuccess(() -> Component.literal("Spawned " + label + "!"), true);
			return 1;
		}
		return 0;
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

		BlockPos floorCenter = new BlockPos(0, -61, 0);
		buildRoom(overworld, floorCenter);
		// Spawn inside the enclosed Safe Zone facing north over the arena
		overworld.setDefaultSpawnPos(floorCenter.offset(0, 1, 18), 180.0f);
		ElementalMasonry.LOGGER.info("Generated full Elemental Playground save at {}", floorCenter);
	}

	public static void buildRoom(ServerLevel level, BlockPos center) {
		int cx = center.getX();
		int cy = center.getY();
		int cz = center.getZ();
		RandomSource rand = level.random;

		// 1. Main 53 x 45 Open-Air Testing Arena (x = -26..26, z = -22..22)
		int minX = cx - 26;
		int maxX = cx + 26;
		int minZ = cz - 22;
		int maxZ = cz + 22;
		int wallTopY = cy + 6;

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				boolean isBorder = (x == minX || x == maxX || z == minZ || z == maxZ);
				boolean isInnerFrame = (x == minX + 1 || x == maxX - 1 || z == minZ + 1 || z == maxZ - 1);
				boolean isLantern = ((x - cx) % 8 == 0) && ((z - cz) % 8 == 0) && !isBorder;
				BlockState floor;
				if (isBorder) {
					floor = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
				} else if (isLantern) {
					floor = Blocks.LANTERN.defaultBlockState();
				} else if (isInnerFrame) {
					floor = Blocks.COARSE_DIRT.defaultBlockState();
				} else {
					int h = Math.abs((x * 31 + z * 17) % 7);
					floor = h == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
							: (h <= 2 ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
				}
				level.setBlock(new BlockPos(x, cy, z), floor, Block.UPDATE_ALL);

				// Open gateways on North (Shaman Encampment), West (Ruins & Desert Altar), East (Fortress Ruin)
				boolean isNorthGate = (z == minZ) && Math.abs(x - cx) <= 2;
				boolean isWestGate = (x == minX) && Math.abs(z - (cz - 4)) <= 2;
				boolean isEastGate = (x == maxX) && Math.abs(z - (cz - 4)) <= 2;
				boolean isGateway = isNorthGate || isWestGate || isEastGate;

				for (int y = cy + 1; y <= wallTopY; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (isBorder) {
						if (isGateway && y <= cy + 4) {
							level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
						} else {
							boolean isPillar = ((x - cx) % 8 == 0) || ((z - cz) % 8 == 0);
							boolean isWindow = !isPillar && y >= cy + 3 && y <= cy + 4;
							BlockState wall;
							if (y == wallTopY) {
								wall = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
							} else if (isWindow) {
								wall = Blocks.OAK_FENCE.defaultBlockState();
							} else {
								wall = isPillar ? Blocks.SPRUCE_LOG.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState();
							}
							level.setBlock(pos, wall, Block.UPDATE_ALL);
						}
					} else {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
					}
				}
			}
		}

		// Wayfinding signs at the 3 outdoor wing gateways
		placeSign(level, new BlockPos(cx - 3, cy + 1, minZ + 1), 0,
				"NORTH WING ->", "Shaman", "Encampment +", "Cobbler Pen!");
		placeSign(level, new BlockPos(minX + 1, cy + 1, cz - 7), 4,
				"WEST WING ->", "Burnt Forge", "Ruin &", "Desert Altar!");
		placeSign(level, new BlockPos(maxX - 1, cy + 1, cz - 7), 12,
				"EAST WING ->", "Fortress Ruin", "(Raging Wall", "& Gargoyles)");

		// 2. Interactive Ecology & Combat Test Pads inside the Arena
		// West Pad: Stone (Cobbler) + Snow/Ice (Snobbler) Camouflage & Conversion Pad
		for (int x = cx - 22; x <= cx - 12; x++) {
			for (int z = cz - 2; z <= cz + 6; z++) {
				Block b;
				if (z >= cz + 3) {
					b = ((x + z) % 3 == 0) ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK;
				} else {
					b = ((x * 3 + z) % 4 == 0) ? Blocks.COBBLESTONE : Blocks.STONE;
				}
				level.setBlock(new BlockPos(x, cy, z), b.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		placeSign(level, new BlockPos(cx - 17, cy + 1, cz - 3), 0,
				"COBBLER PAD", "Stone + Snow", "Tame w/ Amethyst", "Camo & Convert!");

		// East Pad: Granite Colony Patch w/ Bell & Note Block for Living Granite testing
		for (int x = cx + 12; x <= cx + 22; x++) {
			for (int z = cz - 2; z <= cz + 6; z++) {
				level.setBlock(new BlockPos(x, cy, z), Blocks.GRANITE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		level.setBlock(new BlockPos(cx + 16, cy + 1, cz + 2), Blocks.NOTE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 18, cy + 1, cz + 2), Blocks.BELL.defaultBlockState(), Block.UPDATE_ALL);
		placeSign(level, new BlockPos(cx + 17, cy + 1, cz - 3), 0,
				"GRANITE PATCH", "Ring Bell, Note", "Block, or Mine", "for Granelings!");

		// North-West Pad: Living Cinder Fire & Magma Fusion Pad (Living Cinder -> Raging Magma)
		for (int x = cx - 22; x <= cx - 12; x++) {
			for (int z = cz - 18; z <= cz - 10; z++) {
				boolean isMagma = (x == cx - 15 || x == cx - 19) && z == cz - 14;
				boolean isFireBase = (x == cx - 17) && (z == cz - 16 || z == cz - 12);
				Block b = isMagma ? Blocks.MAGMA_BLOCK : (isFireBase ? Blocks.NETHERRACK : Blocks.BASALT);
				level.setBlock(new BlockPos(x, cy, z), b.defaultBlockState(), Block.UPDATE_ALL);
				if (isFireBase) {
					level.setBlock(new BlockPos(x, cy + 1, z), Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
		placeSign(level, new BlockPos(cx - 17, cy + 1, cz - 9), 8,
				"CINDER PAD", "Spawn Cinders", "near Magma ->", "Raging Magma!");

		// North-East Pad: Elemental Stone & Totem Carving Showcase
		buildShowcaseStation(level, cx + 14, cy, cz - 15,
				ModBlocks.EMBERSTONE, ModBlocks.EMBERCOBBLESTONE,
				"Emberstone", "Blast -> Ember", "Shard (Lava", "Heat > 250)");
		buildShowcaseStation(level, cx + 20, cy, cz - 15,
				ModBlocks.TAIGASTONE, ModBlocks.TAIGACOBBLESTONE,
				"Taigastone", "Blast -> Glacial", "Shard (Deep", "Frost Melee)");
		level.setBlock(new BlockPos(cx + 17, cy + 1, cz - 11),
				ModBlocks.UNCARVED_TOTEM.defaultBlockState(), Block.UPDATE_ALL);
		placeSign(level, new BlockPos(cx + 17, cy + 1, cz - 10), 0,
				"TOTEM CARVING", "Use Carving Knife", "on Uncarved", "Totem -> Yours!");
		level.setBlock(new BlockPos(cx + 14, cy + 1, cz - 11),
				ModBlocks.GEODE_FILLER.defaultBlockState(), Block.UPDATE_ALL);
		placeSign(level, new BlockPos(cx + 14, cy + 1, cz - 10), 0,
				"GEODE FILLER", "Bottom: Crude", "Top: T1 Shard", "(60s Ritual!)");

		// 3. Enclosed Glass-Walled Safe Zone & Supply Hub on South Side (x = -10..10, z = 13..22)
		buildSafeZone(level, cx, cy, cz);

		// 4. Outdoor Structure Showcase Wings (Walk right out the North/West/East gateways!)
		buildOutdoorWings(level, cx, cy, cz, rand);
	}

	private static void buildSafeZone(ServerLevel level, int cx, int cy, int cz) {
		int sxMin = cx - 10;
		int sxMax = cx + 10;
		int szMin = cz + 13;
		int szMax = cz + 21;
		int roofY = cy + 6;

		for (int x = sxMin; x <= sxMax; x++) {
			for (int z = szMin; z <= szMax; z++) {
				boolean isEdge = (x == sxMin || x == sxMax || z == szMin || z == szMax);
				boolean isCorner = (x == sxMin || x == sxMax) && (z == szMin || z == szMax);
				boolean isNorthDoor = (z == szMin) && (x >= cx - 1 && x <= cx + 1);
				boolean isLantern = (x == cx - 6 || x == cx + 6 || x == cx) && z == cz + 17;

				BlockState floor;
				if (isLantern) {
					floor = Blocks.SEA_LANTERN.defaultBlockState();
				} else if (isEdge) {
					floor = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
				} else {
					floor = Blocks.SPRUCE_PLANKS.defaultBlockState();
				}
				level.setBlock(new BlockPos(x, cy, z), floor, Block.UPDATE_ALL);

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
						} else if (isCorner || (y == cy + 1 && !isNorthDoor)) {
							level.setBlock(pos, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), Block.UPDATE_ALL);
						} else {
							level.setBlock(pos, Blocks.GLASS.defaultBlockState(), Block.UPDATE_ALL);
						}
					} else {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
					}
				}

				BlockState roof = isEdge
						? Blocks.POLISHED_DEEPSLATE.defaultBlockState()
						: Blocks.GLASS.defaultBlockState();
				level.setBlock(new BlockPos(x, roofY, z), roof, Block.UPDATE_ALL);
			}
		}

		// 3 Organized Double Supply Chests along the south wall (z = cz + 20)
		// Chest 1: Spawn Eggs & Villager/Totem Kit (x = -8..-7)
		placeDoubleChest(level, cx - 8, cy + 1, cz + 20, Direction.NORTH);
		fillSpawnEggChests(level, new BlockPos(cx - 8, cy + 1, cz + 20), new BlockPos(cx - 7, cy + 1, cz + 20));
		placeSign(level, new BlockPos(cx - 8, cy + 2, cz + 20), 8,
				"CHEST 1:", "All Mod Spawn", "Eggs + Shaman", "Totem & Villager");

		// Chest 2: Stoneshaping, Shards, Blocks & Fuel (x = -4..-3)
		placeDoubleChest(level, cx - 4, cy + 1, cz + 20, Direction.NORTH);
		fillStoneshapingChests(level, new BlockPos(cx - 4, cy + 1, cz + 20), new BlockPos(cx - 3, cy + 1, cz + 20));
		placeSign(level, new BlockPos(cx - 4, cy + 2, cz + 20), 8,
				"CHEST 2:", "Shards, Stones,", "Lava, Coal &", "Stoneshapers");

		// Chest 3: Tools to Infuse & Combat Gear (x = 0..1)
		placeDoubleChest(level, cx, cy + 1, cz + 20, Direction.NORTH);
		fillGearChests(level, new BlockPos(cx, cy + 1, cz + 20), new BlockPos(cx + 1, cy + 1, cz + 20));
		placeSign(level, new BlockPos(cx, cy + 2, cz + 20), 8,
				"CHEST 3:", "Iron/Gold Tools", "to Infuse &", "Combat Gear");

		// Pre-built Working Stoneshaper Lab on the east side of the Safe Zone (x = +4..+9)
		// 1. Vented Stoneshaper (chimney routed straight up through roof so Lava heat vents safely outside!)
		BlockPos ventedPos = new BlockPos(cx + 4, cy + 1, cz + 20);
		level.setBlock(ventedPos, ModBlocks.STONESHAPING_FURNACE_BASE.defaultBlockState()
				.setValue(StoneshapingFurnaceBaseBlock.FACING, Direction.NORTH)
				.setValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE, false), Block.UPDATE_ALL);
		for (int dy = 1; dy <= 5; dy++) {
			level.setBlock(ventedPos.above(dy), ModBlocks.STONESHAPING_CHIMNEY.defaultBlockState()
					.setValue(StoneshapingChimneyBlock.IN, Direction.DOWN)
					.setValue(StoneshapingChimneyBlock.OUT, Direction.UP)
					.setValue(StoneshapingChimneyBlock.END, dy == 5), Block.UPDATE_ALL);
		}
		placeSign(level, new BlockPos(cx + 4, cy + 1, cz + 19), 8,
				"VENTED", "STONESHAPER", "Safe for Lava", "(Tier 2 Heat!)");

		// 2. Unvented Stoneshaper + Vanilla Workstations
		level.setBlock(new BlockPos(cx + 6, cy + 1, cz + 20), ModBlocks.STONESHAPING_FURNACE_BASE.defaultBlockState()
				.setValue(StoneshapingFurnaceBaseBlock.FACING, Direction.NORTH)
				.setValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE, false), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 7, cy + 1, cz + 20),
				Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlastFurnaceBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 8, cy + 1, cz + 20),
				Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 9, cy + 1, cz + 20), Blocks.CRAFTING_TABLE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 9, cy + 1, cz + 19),
				Blocks.ANVIL.defaultBlockState().setValue(AnvilBlock.FACING, Direction.WEST), Block.UPDATE_ALL);
		level.setBlock(new BlockPos(cx + 9, cy + 1, cz + 18), Blocks.ENCHANTING_TABLE.defaultBlockState(), Block.UPDATE_ALL);

		// Welcome / Commands Sign by the exit gates
		placeSign(level, new BlockPos(cx - 3, cy + 1, cz + 14), 8,
				"SAFE ZONE", "/playground", "/shamanencampment", "/spawnshaman");
		placeSign(level, new BlockPos(cx + 3, cy + 1, cz + 14), 8,
				"OUTDOOR WINGS", "N: Shamans", "W: Forge & Altar", "E: Fortress");
	}

	private static void buildOutdoorWings(ServerLevel level, int cx, int cy, int cz, RandomSource rand) {
		// Connect smooth walkways out the North, West, and East gateways
		for (int z = cz - 23; z >= cz - 31; z--) {
			for (int dx = -1; dx <= 1; dx++) {
				level.setBlock(new BlockPos(cx + dx, cy, z), Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		for (int x = cx - 27; x >= cx - 39; x--) {
			for (int dz = -1; dz <= 1; dz++) {
				level.setBlock(new BlockPos(x, cy, cz - 4 + dz), Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		for (int x = cx + 27; x <= cx + 38; x++) {
			for (int dz = -1; dz <= 1; dz++) {
				level.setBlock(new BlockPos(x, cy, cz - 4 + dz), Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
			}
		}

		// NORTH WING (0, -38): Full 3-Hut Shaman Encampment + Bonfire + Cobbler Pen (exact 3 villagers)
		BlockPos encampmentCenter = new BlockPos(cx, cy + 1, cz - 38);
		ShamanEncampmentFeature.placeEncampment(level, encampmentCenter, Direction.SOUTH, 3, rand);

		// WEST WING: Burnt Forge Ruin (x=-44, z=-4) & Desert Altar on a Sand Pad (x=-44, z=-18)
		buildBurntForgeDemo(level, new BlockPos(cx - 44, cy + 1, cz - 4), rand);
		buildDesertAltarDemo(level, new BlockPos(cx - 44, cy + 1, cz - 20), rand);

		// EAST WING: Fortress Ruin (x=+48, z=-4) with Raging Walls & Perched Gargoyles!
		buildFortressDemo(level, new BlockPos(cx + 48, cy + 1, cz - 4), rand);
		// SOUTH-WEST GROTTO: Dripstone Cave ceiling with hanging Living Dripstones!
		buildDripstoneCaveDemo(level, new BlockPos(cx - 24, cy + 1, cz + 22), rand);
		// Disguised Living Phalanx pillars near the grotto
		CavePhalanxPillarFeature.placePillar(level, new BlockPos(cx - 14, cy + 1, cz + 18), rand);
		CavePhalanxPillarFeature.placePillar(level, new BlockPos(cx - 10, cy + 1, cz + 18), rand);
		// Central Archaic Totem Shrine Ring (all 6 attuned totems + Geode Filler)
		buildTotemShrineRing(level, new BlockPos(cx, cy + 1, cz));
		// South-East Sky Spire: Calcite peak with soaring Living Aeroliths
		buildAerolithSpireDemo(level, new BlockPos(cx + 20, cy + 1, cz + 20), rand);
	}

	private static void buildBurntForgeDemo(ServerLevel level, BlockPos origin, RandomSource rand) {
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockState floor = (dx >= 1 && dz >= -1 && dz <= 1)
						? Blocks.BASALT.defaultBlockState()
						: Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
				level.setBlock(origin.offset(dx, -1, dz), floor, Block.UPDATE_ALL);
			}
		}
		for (int dx = -2; dx <= 2; dx++) {
			level.setBlock(origin.offset(dx, 0, -2), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
			level.setBlock(origin.offset(dx, 1, -2), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Block.UPDATE_ALL);
		}
		level.setBlock(origin.offset(-2, 0, 0), Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(origin.offset(-2, 1, 0), Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(origin.offset(2, 0, 1), Blocks.COAL_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(origin.offset(2, 1, 1), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);

		level.setBlock(origin, ModBlocks.STONESHAPING_FURNACE_BASE.defaultBlockState()
				.setValue(StoneshapingFurnaceBaseBlock.FACING, Direction.SOUTH)
				.setValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE, false), Block.UPDATE_ALL);
		level.setBlock(origin.above(1), ModBlocks.STONESHAPING_CHIMNEY.defaultBlockState()
				.setValue(StoneshapingChimneyBlock.IN, Direction.DOWN)
				.setValue(StoneshapingChimneyBlock.OUT, Direction.UP)
				.setValue(StoneshapingChimneyBlock.END, false), Block.UPDATE_ALL);
		level.setBlock(origin.above(2), ModBlocks.STONESHAPING_CHIMNEY.defaultBlockState()
				.setValue(StoneshapingChimneyBlock.IN, Direction.DOWN)
				.setValue(StoneshapingChimneyBlock.OUT, Direction.EAST)
				.setValue(StoneshapingChimneyBlock.END, true), Block.UPDATE_ALL);

		BlockPos barrelPos = origin.offset(-1, 0, -1);
		level.setBlock(barrelPos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
		if (level.getBlockEntity(barrelPos) instanceof BarrelBlockEntity barrel) {
			barrel.setLootTable(net.minecraft.resources.ResourceKey.create(Registries.LOOT_TABLE, ElementalMasonry.id("chests/burnt_forge_ruin")), rand.nextLong());
		}
		placeSign(level, origin.offset(0, 0, 3), 0, "BURNT FORGE", "RUIN", "Starter Loot &", "Chimney Demo");
	}

	private static void buildDesertAltarDemo(ServerLevel level, BlockPos origin, RandomSource rand) {
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				level.setBlock(origin.offset(dx, -1, dz), Blocks.SAND.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				level.setBlock(origin.offset(dx, -1, dz), Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
				boolean isOuter = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				boolean isDoor = dx == 0 && dz >= 1;
				if (isOuter && !isDoor) {
					level.setBlock(origin.offset(dx, 0, dz), Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				boolean isInnerWall = Math.abs(dx) == 1 || Math.abs(dz) == 1;
				boolean isDoorTop = dx == 0 && dz == 1;
				if (isInnerWall && !isDoorTop) {
					level.setBlock(origin.offset(dx, 1, dz), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
		level.setBlock(origin.offset(0, 2, 0), Blocks.CHISELED_SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(origin.offset(0, 3, 0), Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(origin, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), Block.UPDATE_ALL);
		if (level.getBlockEntity(origin) instanceof ChestBlockEntity chest) {
			chest.setLootTable(BuiltInLootTables.DESERT_PYRAMID, rand.nextLong());
		}
		SandstoneSentinelEntity sentinel = ModEntities.SANDSTONE_SENTINEL.create(level);
		if (sentinel != null) {
			sentinel.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 180.0f, 0.0f);
			sentinel.setGuardOrigin(origin);
			sentinel.setPersistenceRequired();
			level.addFreshEntity(sentinel);
		}
	}

	private static void buildTotemShrineRing(ServerLevel level, BlockPos center) {
		level.setBlock(center, Blocks.CAMPFIRE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(center.offset(0, 0, -2), ModBlocks.GEODE_FILLER.defaultBlockState(), Block.UPDATE_ALL);
		TotemElement[] elements = {
				TotemElement.MELODIES, TotemElement.IGNITION, TotemElement.EXHAUSTION,
				TotemElement.LEVITY, TotemElement.TREMORS, TotemElement.BULWARK
		};
		// Spread each totem into its own dedicated section (~32 blocks apart) so effects & boundaries never overlap
		int[][] offsets = {
				{-36, -34}, {-20, 40}, {36, -34},
				{-36, 36},  {20, 40},  {36, 36}
		};
		java.util.UUID devOwner = java.util.UUID.nameUUIDFromBytes("Player".getBytes(java.nio.charset.StandardCharsets.UTF_8));
		for (int i = 0; i < elements.length; i++) {
			BlockPos ped = center.offset(offsets[i][0], 0, offsets[i][1]);
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					level.setBlock(ped.offset(dx, -1, dz), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
			level.setBlock(ped, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
			BlockPos totemPos = ped.above();
			level.setBlock(totemPos, ModBlocks.SHAMAN_TOTEM.defaultBlockState(), Block.UPDATE_ALL);
			if (level.getBlockEntity(totemPos) instanceof ShamanTotemBlockEntity totem) {
				totem.setOwner(devOwner, "Player");
				totem.attuneTo(elements[i]);
			}
		}
	}

	private static void buildAerolithSpireDemo(ServerLevel level, BlockPos origin, RandomSource rand) {
		for (int dy = 0; dy <= 7; dy++) {
			int r = dy <= 2 ? 2 : (dy <= 5 ? 1 : 0);
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					Block b = (dy >= 4) ? Blocks.CALCITE : Blocks.STONE;
					level.setBlock(origin.offset(dx, dy, dz), b.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}
		for (int i = 0; i < 3; i++) {
			LivingAerolithEntity bird = ModEntities.LIVING_AEROLITH.create(level);
			if (bird != null) {
				bird.moveTo(origin.getX() + (i - 1) * 3.0, origin.getY() + 14.0 + i * 2.0, origin.getZ(), rand.nextFloat() * 360.0f, 0.0f);
				bird.setPersistenceRequired();
				level.addFreshEntity(bird);
			}
		}
	}

	private static void buildDripstoneCaveDemo(ServerLevel level, BlockPos origin, RandomSource rand) {
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				level.setBlock(origin.offset(dx, -1, dz), Blocks.DRIPSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(origin.offset(dx, 6, dz), Blocks.DRIPSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
				boolean isCorner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
				if (isCorner) {
					for (int dy = 0; dy <= 5; dy++) {
						level.setBlock(origin.offset(dx, dy, dz), Blocks.DRIPSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
					}
				}
			}
		}
		int[][] hangingOffsets = {{-1, -1}, {2, 0}, {0, 2}};
		for (int[] off : hangingOffsets) {
			LivingDripstoneEntity drip = ModEntities.LIVING_DRIPSTONE.create(level);
			if (drip != null) {
				drip.moveTo(origin.getX() + off[0] + 0.5, origin.getY() + 5, origin.getZ() + off[1] + 0.5, rand.nextFloat() * 360.0f, 0.0f);
				drip.setHanging(true);
				drip.setPersistenceRequired();
				level.addFreshEntity(drip);
			}
		}
	}

	private static void buildFortressDemo(ServerLevel level, BlockPos origin, RandomSource rand) {
		var feature = new FortressRuinFeature(net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.CODEC);
		feature.place(new net.minecraft.world.level.levelgen.feature.FeaturePlaceContext<>(
				java.util.Optional.empty(),
				level,
				level.getChunkSource().getGenerator(),
				rand,
				origin,
				net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE
		));
	}

	private static void placeDoubleChest(ServerLevel level, int leftX, int y, int z, Direction facing) {
		// ChestType.LEFT connects clockwise (EAST / +X for NORTH-facing); RIGHT connects counter-clockwise (WEST / -X).
		level.setBlock(new BlockPos(leftX, y, z),
				Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing).setValue(ChestBlock.TYPE, ChestType.LEFT),
				Block.UPDATE_ALL);
		level.setBlock(new BlockPos(leftX + 1, y, z),
				Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing).setValue(ChestBlock.TYPE, ChestType.RIGHT),
				Block.UPDATE_ALL);
	}

	private static void fillSpawnEggChests(ServerLevel level, BlockPos pos1, BlockPos pos2) {
		if (level.getBlockEntity(pos1) instanceof ChestBlockEntity c1) {
			int s = 0;
			c1.setItem(s++, new ItemStack(ModItems.COBBLER_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.SNOBBLER_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.GRANELING_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.SANDSTONE_SENTINEL_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.LIVING_CINDER_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.LIVING_AEROLITH_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.LIVING_DRIPSTONE_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.LIVING_PHALANX_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.EMBERSTONE_ELEMENTAL_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.TAIGASTONE_ELEMENTAL_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.RAGING_MAGMA_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.RAGING_GARGOYLE_SPAWN_EGG, 16));
			c1.setItem(s++, new ItemStack(ModItems.RAGING_WALL_SPAWN_EGG, 16));
			c1.setChanged();
		}
		if (level.getBlockEntity(pos2) instanceof ChestBlockEntity c2) {
			int s = 0;
			c2.setItem(s++, new ItemStack(ModBlocks.SHAMAN_TOTEM, 8));
			c2.setItem(s++, new ItemStack(ModBlocks.UNCARVED_TOTEM, 8));
			c2.setItem(s++, new ItemStack(ModBlocks.GEODE_FILLER, 4));
			c2.setItem(s++, new ItemStack(ModItems.EMPTY_TOTEM, 16));
			c2.setItem(s++, new ItemStack(ModItems.CARVING_KNIFE, 2));
			c2.setItem(s++, new ItemStack(ModItems.CRUDE_HOLLOW_GEODE, 8));
			c2.setItem(s++, new ItemStack(ModItems.POLISHED_HOLLOW_GEODE, 8));
			c2.setItem(s++, new ItemStack(ModItems.GILDED_HOLLOW_GEODE, 8));
			c2.setItem(s++, new ItemStack(ModItems.GRANITE_GEODE, 4));
			c2.setItem(s++, new ItemStack(ModItems.SAND_GEODE, 4));
			c2.setItem(s++, new ItemStack(ModItems.CINDER_GEODE, 4));
			c2.setItem(s++, new ItemStack(ModItems.AEROLITH_GEODE, 4));
			c2.setItem(s++, new ItemStack(ModItems.DRIPSTONE_GEODE, 4));
			c2.setItem(s++, new ItemStack(ModItems.PHALANX_GEODE, 4));
			c2.setItem(s++, new ItemStack(Items.COPPER_INGOT, 64));
			c2.setItem(s++, new ItemStack(Items.OAK_LOG, 64));
			c2.setItem(s++, new ItemStack(Items.EMERALD, 64));
			c2.setItem(s++, new ItemStack(Items.VILLAGER_SPAWN_EGG, 16));
			c2.setItem(s++, new ItemStack(Items.ZOMBIE_VILLAGER_SPAWN_EGG, 8));
			c2.setItem(s++, new ItemStack(Items.AMETHYST_SHARD, 64));
			c2.setItem(s++, new ItemStack(Items.NAME_TAG, 16));
			c2.setChanged();
		}
	}

	private static void fillStoneshapingChests(ServerLevel level, BlockPos pos1, BlockPos pos2) {
		if (level.getBlockEntity(pos1) instanceof ChestBlockEntity c1) {
			int s = 0;
			c1.setItem(s++, new ItemStack(ModBlocks.STONESHAPING_FURNACE_BASE, 4));
			c1.setItem(s++, new ItemStack(ModBlocks.STONESHAPING_CHIMNEY, 32));
			c1.setItem(s++, new ItemStack(ModItems.INFUSED_STONE, 64));
			c1.setItem(s++, new ItemStack(ModItems.GRANITE_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.SAND_ROD, 64));
			c1.setItem(s++, new ItemStack(ModItems.CINDER_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.AEROLITH_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.DRIPSTONE_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.PHALANX_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.EMBER_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.GLACIAL_SHARD, 64));
			c1.setItem(s++, new ItemStack(ModItems.RESONANT_BELL, 4));
			c1.setItem(s++, new ItemStack(ModBlocks.EMBERSTONE, 32));
			c1.setItem(s++, new ItemStack(ModBlocks.EMBERCOBBLESTONE, 32));
			c1.setItem(s++, new ItemStack(ModBlocks.TAIGASTONE, 32));
			c1.setItem(s++, new ItemStack(ModBlocks.TAIGACOBBLESTONE, 32));
			c1.setChanged();
		}
		if (level.getBlockEntity(pos2) instanceof ChestBlockEntity c2) {
			int s = 0;
			c2.setItem(s++, new ItemStack(Items.COAL, 64));
			c2.setItem(s++, new ItemStack(Items.LAVA_BUCKET));
			c2.setItem(s++, new ItemStack(Items.LAVA_BUCKET));
			c2.setItem(s++, new ItemStack(Items.LAVA_BUCKET));
			c2.setItem(s++, new ItemStack(Items.LAVA_BUCKET));
			c2.setItem(s++, new ItemStack(Items.FLINT_AND_STEEL));
			c2.setItem(s++, new ItemStack(Items.MAGMA_BLOCK, 16));
			c2.setItem(s++, new ItemStack(Items.GRANITE, 64));
			c2.setItem(s++, new ItemStack(Items.BELL, 4));
			c2.setItem(s++, new ItemStack(Items.NOTE_BLOCK, 4));
			c2.setItem(s++, new ItemStack(Items.GOAT_HORN));
			c2.setChanged();
		}
	}

	private static void fillGearChests(ServerLevel level, BlockPos pos1, BlockPos pos2) {
		if (level.getBlockEntity(pos1) instanceof ChestBlockEntity c1) {
			int s = 0;
			c1.setItem(s++, new ItemStack(Items.IRON_SWORD));
			c1.setItem(s++, new ItemStack(Items.IRON_PICKAXE));
			c1.setItem(s++, new ItemStack(Items.IRON_AXE));
			c1.setItem(s++, new ItemStack(Items.IRON_SHOVEL));
			c1.setItem(s++, new ItemStack(Items.IRON_HOE));
			c1.setItem(s++, new ItemStack(Items.GOLDEN_SWORD));
			c1.setItem(s++, new ItemStack(Items.GOLDEN_PICKAXE));
			c1.setItem(s++, new ItemStack(Items.GOLDEN_AXE));
			c1.setItem(s++, new ItemStack(Items.GOLDEN_SHOVEL));
			c1.setItem(s++, new ItemStack(Items.GOLDEN_HOE));
			c1.setItem(s++, new ItemStack(Items.IRON_SWORD));
			c1.setItem(s++, new ItemStack(Items.IRON_PICKAXE));
			c1.setItem(s++, new ItemStack(Items.IRON_SWORD));
			c1.setItem(s++, new ItemStack(Items.IRON_PICKAXE));
			c1.setChanged();
		}
		if (level.getBlockEntity(pos2) instanceof ChestBlockEntity c2) {
			int s = 0;
			c2.setItem(s++, new ItemStack(Items.DIAMOND_SWORD));
			c2.setItem(s++, new ItemStack(Items.DIAMOND_PICKAXE));
			ItemStack silkPick = new ItemStack(Items.DIAMOND_PICKAXE);
			Holder<Enchantment> silkTouch = level.registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT)
					.getOrThrow(Enchantments.SILK_TOUCH);
			silkPick.enchant(silkTouch, 1);
			c2.setItem(s++, silkPick);
			c2.setItem(s++, new ItemStack(Items.SHIELD));
			c2.setItem(s++, new ItemStack(Items.BOW));
			c2.setItem(s++, new ItemStack(Items.ARROW, 64));
			c2.setItem(s++, new ItemStack(Items.IRON_HELMET));
			c2.setItem(s++, new ItemStack(Items.IRON_CHESTPLATE));
			c2.setItem(s++, new ItemStack(Items.IRON_LEGGINGS));
			c2.setItem(s++, new ItemStack(Items.IRON_BOOTS));
			c2.setItem(s++, new ItemStack(Items.COOKED_BEEF, 64));
			c2.setItem(s++, new ItemStack(Items.GOLDEN_APPLE, 16));
			c2.setChanged();
		}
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
}
