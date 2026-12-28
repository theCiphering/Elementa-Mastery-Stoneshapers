package com.elementalmasonry.block.entity;

import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.menu.StoneshapingFurnaceMenu;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModItems;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Optional;

public class StoneshapingFurnaceBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer {
	public static final int SLOT_SHARD_0 = 0;
	public static final int SLOT_SHARD_3 = 3;
	public static final int SLOT_TOOL_IN = 4;
	public static final int SLOT_TOOL_OUT = 5;
	public static final int SLOT_FUEL = 6;
	public static final int SLOT_INFUSED_STONE = 7;
	public static final int SLOT_GEODE = 8;
	public static final int SLOT_COUNT = 9;

	// 1000 = 1 full Lava Bucket; 250 = 2 Coals (25% dashed line); 125 = 1 Coal
	public static final int MAX_HEAT = 1000;
	public static final int COAL_HEAT_CAP = 250;
	public static final int PRESSURE_TIME = 125; // 1 coal worth of heat
	public static final int INFUSE_TIME = 250;   // 2 coals worth of heat

	public static final DustParticleOptions PURPLE_FLAME_DUST =
			new DustParticleOptions(new Vector3f(0.75f, 0.18f, 1.0f), 1.3f);

	private static final int[] SLOTS_BOTTOM = new int[]{SLOT_TOOL_OUT};
	private static final int[] SLOTS_INPUT = new int[]{0, 1, 2, 3, SLOT_TOOL_IN, SLOT_FUEL, SLOT_INFUSED_STONE};

	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int heat;
	private int pendingHeatGain;
	private int currentFuelCap = COAL_HEAT_CAP;
	private int pressureProgress;
	private int infuseProgress;
	private ElementalFusion activeFusion = ElementalFusion.NONE;
	private int tickCounter;

	protected final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case 0 -> StoneshapingFurnaceBlockEntity.this.heat;
				case 1 -> MAX_HEAT;
				case 2 -> COAL_HEAT_CAP;
				case 3 -> StoneshapingFurnaceBlockEntity.this.pressureProgress;
				case 4 -> PRESSURE_TIME;
				case 5 -> StoneshapingFurnaceBlockEntity.this.infuseProgress;
				case 6 -> INFUSE_TIME;
				case 7 -> StoneshapingFurnaceBlockEntity.this.activeFusion.ordinal();
				default -> 0;
			};
		}

		@Override
		public void set(int index, int value) {
			switch (index) {
				case 0 -> StoneshapingFurnaceBlockEntity.this.heat = value;
				case 3 -> StoneshapingFurnaceBlockEntity.this.pressureProgress = value;
				case 5 -> StoneshapingFurnaceBlockEntity.this.infuseProgress = value;
				case 7 -> {
					ElementalFusion[] vals = ElementalFusion.values();
					StoneshapingFurnaceBlockEntity.this.activeFusion =
							(value >= 0 && value < vals.length) ? vals[value] : ElementalFusion.NONE;
				}
			}
		}

		@Override
		public int getCount() {
			return 8;
		}
	};

	public StoneshapingFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.STONESHAPING_FURNACE, pos, state);
	}

	public NonNullList<ItemStack> getItems() {
		return this.items;
	}

	public ItemStack getDisplayedTool() {
		ItemStack out = this.items.get(SLOT_TOOL_OUT);
		return !out.isEmpty() ? out : this.items.get(SLOT_TOOL_IN);
	}

	public static boolean isElementalShard(ItemStack stack) {
		return stack.is(ModItems.GRANITE_SHARD)
				|| stack.is(ModItems.SAND_ROD)
				|| stack.is(ModItems.CINDER_SHARD)
				|| stack.is(ModItems.AEROLITH_SHARD)
				|| stack.is(ModItems.DRIPSTONE_SHARD)
				|| stack.is(ModItems.PHALANX_SHARD)
				|| stack.is(ModItems.EMBER_SHARD)
				|| stack.is(ModItems.GLACIAL_SHARD);
	}

	public static int getFuelHeatCap(ItemStack fuel) {
		return fuel.is(Items.LAVA_BUCKET) ? MAX_HEAT : COAL_HEAT_CAP;
	}

	@Override
	public Component getDisplayName() {
		return Component.translatable("block.elemental_masonry.stoneshaping_furnace_base");
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return new StoneshapingFurnaceMenu(containerId, playerInventory, this, this.dataAccess);
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("Heat", this.heat);
		tag.putInt("PendingHeat", this.pendingHeatGain);
		tag.putInt("FuelCap", this.currentFuelCap);
		tag.putInt("PressureProgress", this.pressureProgress);
		tag.putInt("InfuseProgress", this.infuseProgress);
		tag.putString("ActiveFusion", this.activeFusion.getSerializedName());
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.items.clear();
		ContainerHelper.loadAllItems(tag, this.items, registries);
		this.heat = tag.getInt("Heat");
		this.pendingHeatGain = tag.getInt("PendingHeat");
		this.currentFuelCap = tag.contains("FuelCap") ? tag.getInt("FuelCap") : COAL_HEAT_CAP;
		this.pressureProgress = tag.getInt("PressureProgress");
		this.infuseProgress = tag.getInt("InfuseProgress");
		String fusionName = tag.getString("ActiveFusion");
		this.activeFusion = ElementalFusion.NONE;
		for (ElementalFusion f : ElementalFusion.values()) {
			if (f.getSerializedName().equals(fusionName)) {
				this.activeFusion = f;
				break;
			}
		}
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putInt("Heat", this.heat);
		return tag;
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	private void syncClient() {
		if (this.level != null && !this.level.isClientSide) {
			BlockState state = getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
		}
	}

	public void dispelActiveFusion(@Nullable Player player) {
		if (this.level == null || this.level.isClientSide) {
			return;
		}
		ItemStack geode = this.items.get(SLOT_GEODE);
		if (!geode.isEmpty()) {
			ItemStack returned = geode.copy();
			this.items.set(SLOT_GEODE, ItemStack.EMPTY);
			this.infuseProgress = 0;
			setChanged();
			if (player != null) {
				if (!player.getInventory().add(returned)) {
					player.drop(returned, false);
				}
			} else {
				Containers.dropItemStack(this.level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.8, this.worldPosition.getZ() + 0.5, returned);
			}
			this.level.playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.0f);
			return;
		}

		if (this.activeFusion == ElementalFusion.NONE) {
			return;
		}
		this.activeFusion = ElementalFusion.NONE;
		this.infuseProgress = 0;
		setChanged();

		if (this.level instanceof ServerLevel serverLevel) {
			Optional<StoneshapingChimneyBlock.ChimneyExit> exitOpt =
					StoneshapingChimneyBlock.findChimneyExit(serverLevel, this.worldPosition);
			BlockPos cuePos = exitOpt.map(StoneshapingChimneyBlock.ChimneyExit::pos).orElse(this.worldPosition.above());
			Direction cueDir = exitOpt.map(StoneshapingChimneyBlock.ChimneyExit::exitDirection).orElse(Direction.UP);

			Vec3 c = Vec3.atCenterOf(cuePos).add(cueDir.getStepX() * 0.55, cueDir.getStepY() * 0.55, cueDir.getStepZ() * 0.55);
			serverLevel.sendParticles(PURPLE_FLAME_DUST, c.x, c.y, c.z, 18, 0.25, 0.25, 0.25, 0.06);
			serverLevel.sendParticles(ParticleTypes.WITCH, c.x, c.y, c.z, 14, 0.22, 0.22, 0.22, 0.08);
			serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 10, 0.2, 0.2, 0.2, 0.05);
			serverLevel.playSound(null, cuePos, SoundEvents.BREEZE_SHOOT, SoundSource.BLOCKS, 0.9f, 0.85f);
			serverLevel.playSound(null, cuePos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.7f, 1.15f);
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, StoneshapingFurnaceBlockEntity be) {
		be.tickCounter++;
		boolean dirty = false;
		boolean toolChanged = false;

		// 1. Heat generation (requires BOTH Fuel + Infused Stone catalyst)
		// Heats up faster (+3/+5 per tick) than processes consume (-1 per tick) so heat visibly rises!
		ItemStack fuelStack = be.items.get(SLOT_FUEL);
		ItemStack infusedStack = be.items.get(SLOT_INFUSED_STONE);
		if (be.pendingHeatGain > 0) {
			int step = be.currentFuelCap > COAL_HEAT_CAP ? 5 : 3;
			int add = Math.min(step, Math.min(be.pendingHeatGain, be.currentFuelCap - be.heat));
			if (add > 0) {
				be.heat += add;
				be.pendingHeatGain -= add;
			} else {
				be.pendingHeatGain = 0;
			}
			dirty = true;
		} else if (!fuelStack.isEmpty()
				&& !infusedStack.isEmpty()
				&& infusedStack.is(ModItems.INFUSED_STONE)
				&& AbstractFurnaceBlockEntity.isFuel(fuelStack)) {
			int cap = getFuelHeatCap(fuelStack);
			int gain = fuelStack.is(Items.LAVA_BUCKET) ? MAX_HEAT : 125;
			// Only consume fuel + Infused Stone when heat has dropped enough to actually absorb the fuel
			int threshold = fuelStack.is(Items.LAVA_BUCKET) ? COAL_HEAT_CAP : (cap - gain);
			if (be.heat <= threshold) {
				be.currentFuelCap = cap;
				be.pendingHeatGain = gain;
				if (fuelStack.is(Items.LAVA_BUCKET)) {
					be.items.set(SLOT_FUEL, new ItemStack(Items.BUCKET));
				} else {
					fuelStack.shrink(1);
				}
				infusedStack.shrink(1);
				dirty = true;
			}
		}

		// 2. Pressure stage: requires 4 of the SAME shard and consumes 1 coal's worth (125) of heat
		//    Skipped if a Filled Geode is already placed in SLOT_GEODE.
		if (be.activeFusion == ElementalFusion.NONE && be.items.get(SLOT_GEODE).isEmpty()) {
			ElementalFusion pending = be.peekShardFusion();
			if (pending != ElementalFusion.NONE && be.heat > 0) {
				be.pressureProgress++;
				be.heat = Math.max(0, be.heat - 1);
				if (be.pressureProgress >= PRESSURE_TIME) {
					be.consumeShards();
					be.activeFusion = pending;
					be.pressureProgress = 0;
					level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85f, 1.1f);
				}
				dirty = true;
			} else if (be.pressureProgress > 0 && pending == ElementalFusion.NONE) {
				be.pressureProgress = 0;
				dirty = true;
			}
		} else if (be.pressureProgress > 0) {
			be.pressureProgress = 0;
			dirty = true;
		}

		// 3. Infuse stage: uses either active pressured fusion OR a Filled Geode in SLOT_GEODE
		ElementalFusion effectiveFusion = be.getEffectiveFusion();
		boolean hasRequiredHeat = isTier2Fusion(effectiveFusion) ? (be.heat > COAL_HEAT_CAP) : (be.heat > 0);
		ItemStack toolIn = be.items.get(SLOT_TOOL_IN);
		ItemStack toolOut = be.items.get(SLOT_TOOL_OUT);
		if (effectiveFusion != ElementalFusion.NONE
				&& ModToolEffects.isInfusableTool(toolIn)
				&& toolOut.isEmpty()
				&& hasRequiredHeat) {
			be.infuseProgress++;
			be.heat = Math.max(0, be.heat - 1);
			if (be.infuseProgress >= INFUSE_TIME) {
				ItemStack infused = ModToolEffects.applyInfusion(toolIn, effectiveFusion);
				be.items.set(SLOT_TOOL_OUT, infused);
				toolIn.shrink(1);
				if (!be.items.get(SLOT_GEODE).isEmpty()) {
					be.items.get(SLOT_GEODE).shrink(1);
				} else {
					be.activeFusion = ElementalFusion.NONE;
				}
				be.infuseProgress = 0;
				toolChanged = true;
				level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.65f, 1.35f);
			}
			dirty = true;
		} else if (be.infuseProgress > 0 && (effectiveFusion == ElementalFusion.NONE || !ModToolEffects.isInfusableTool(toolIn) || !toolOut.isEmpty())) {
			be.infuseProgress = 0;
			dirty = true;
		}

		// Passive heat decay only when idle & not heating
		if (be.pendingHeatGain == 0 && be.heat > 0 && be.tickCounter % 12 == 0) {
			be.heat = Math.max(0, be.heat - 1);
			dirty = true;
		}

		// 4. Sync lit state for rising purple flames inside the furnace
		boolean shouldBeLit = be.heat > 0;
		if (state.hasProperty(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE)
				&& state.getValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE) != shouldBeLit) {
			level.setBlock(pos, state.setValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE, shouldBeLit), Block.UPDATE_ALL);
		}

		// 5. High Heat Hazard & Chimney Exhaust Venting (active whenever heat >= 180)
		if (be.heat >= 180 && be.tickCounter % 15 == 0 && level instanceof ServerLevel serverLevel) {
			be.applyHeatHazard(serverLevel, pos);
		}

		if (dirty) {
			be.setChanged();
			if (toolChanged) {
				be.syncClient();
			}
		}
	}

	private static boolean isTier2Fusion(ElementalFusion fusion) {
		return fusion == ElementalFusion.EMBER || fusion == ElementalFusion.GLACIAL || fusion == ElementalFusion.FROSTFIRE;
	}

	public ElementalFusion getEffectiveFusion() {
		if (this.activeFusion != ElementalFusion.NONE) {
			return this.activeFusion;
		}
		return getFusionFromGeode(this.items.get(SLOT_GEODE));
	}

	public static ElementalFusion getFusionFromGeode(ItemStack stack) {
		if (stack.is(ModItems.GRANITE_GEODE)) return ElementalFusion.GRANITE;
		if (stack.is(ModItems.SAND_GEODE)) return ElementalFusion.SAND;
		if (stack.is(ModItems.CINDER_GEODE)) return ElementalFusion.CINDER;
		return ElementalFusion.NONE;
	}

	public static boolean isFilledGeode(ItemStack stack) {
		return getFusionFromGeode(stack) != ElementalFusion.NONE;
	}

	private ElementalFusion peekShardFusion() {
		int granite = 0;
		int sand = 0;
		int cinder = 0;
		int ember = 0;
		int glacial = 0;
		int aerolith = 0;
		int dripstone = 0;
		int phalanx = 0;
		for (int i = SLOT_SHARD_0; i <= SLOT_SHARD_3; i++) {
			ItemStack s = this.items.get(i);
			if (s.is(ModItems.GRANITE_SHARD)) granite++;
			else if (s.is(ModItems.SAND_ROD)) sand++;
			else if (s.is(ModItems.CINDER_SHARD)) cinder++;
			else if (s.is(ModItems.AEROLITH_SHARD)) aerolith++;
			else if (s.is(ModItems.DRIPSTONE_SHARD)) dripstone++;
			else if (s.is(ModItems.PHALANX_SHARD)) phalanx++;
			else if (s.is(ModItems.EMBER_SHARD)) ember++;
			else if (s.is(ModItems.GLACIAL_SHARD)) glacial++;
		}
		if (granite == 4) return ElementalFusion.GRANITE;
		if (sand == 4) return ElementalFusion.SAND;
		if (cinder == 4) return ElementalFusion.CINDER;
		if (aerolith == 4) return ElementalFusion.AEROLITH;
		if (dripstone == 4) return ElementalFusion.DRIPSTONE;
		if (phalanx == 4) return ElementalFusion.PHALANX;
		if (ember == 4) return ElementalFusion.EMBER;
		if (glacial == 4) return ElementalFusion.GLACIAL;
		if (ember == 2 && glacial == 2) return ElementalFusion.FROSTFIRE;
		return ElementalFusion.NONE;
	}

	private void consumeShards() {
		for (int i = SLOT_SHARD_0; i <= SLOT_SHARD_3; i++) {
			ItemStack s = this.items.get(i);
			if (!s.isEmpty()) {
				s.shrink(1);
			}
		}
	}

	private void applyHeatHazard(ServerLevel level, BlockPos pos) {
		double intensity = Mth.clamp((this.heat - 180) / (double) (MAX_HEAT - 180), 0.0, 1.0);
		double expFactor = (Math.exp(2.4 * intensity) - 1.0) / (Math.exp(2.4) - 1.0);
		double radius = 1.5 + expFactor * 7.5;
		float damage = (float) (1.0 + expFactor * 5.0);
		int fireSeconds = 2 + (int) Math.round(expFactor * 6.0);

		Optional<StoneshapingChimneyBlock.ChimneyExit> exitOpt = StoneshapingChimneyBlock.findChimneyExit(level, pos);
		if (exitOpt.isPresent()) {
			StoneshapingChimneyBlock.ChimneyExit exit = exitOpt.get();
			BlockPos exitPos = exit.pos();
			Direction dir = exit.exitDirection();
			double spread = 0.5 + expFactor * 1.6;

			Vec3 center = Vec3.atCenterOf(exitPos).add(dir.getStepX() * 0.6, dir.getStepY() * 0.6, dir.getStepZ() * 0.6);
			level.sendParticles(PURPLE_FLAME_DUST, center.x, center.y, center.z,
					5 + (int) (expFactor * 12),
					0.15 + Math.abs(dir.getStepX()) * radius * 0.3,
					0.15 + Math.abs(dir.getStepY()) * radius * 0.3,
					0.15 + Math.abs(dir.getStepZ()) * radius * 0.3, 0.04);
			level.sendParticles(ParticleTypes.WITCH, center.x, center.y, center.z,
					2 + (int) (expFactor * 5), 0.2, 0.2, 0.2, 0.03);

			AABB exhaustBox = new AABB(exitPos)
					.expandTowards(dir.getStepX() * radius, dir.getStepY() * radius, dir.getStepZ() * radius)
					.inflate(spread);
			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, exhaustBox)) {
				target.igniteForSeconds(fireSeconds);
				target.hurt(level.damageSources().inFire(), damage);
			}

			igniteBurnablesInBox(level, exhaustBox, 1 + (int) (expFactor * 4));
		} else {
			level.sendParticles(PURPLE_FLAME_DUST, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
					5 + (int) (expFactor * 12), 0.45, 0.25, 0.45, 0.03);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
					2 + (int) (expFactor * 5), 0.4, 0.2, 0.4, 0.02);

			AABB hazardBox = new AABB(pos).inflate(radius);
			for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, hazardBox)) {
				target.igniteForSeconds(fireSeconds);
				target.hurt(level.damageSources().inFire(), damage);
			}

			igniteBurnablesInBox(level, hazardBox, 1 + (int) (expFactor * 4));
		}
	}

	private static void igniteBurnablesInBox(ServerLevel level, AABB box, int attempts) {
		int minX = (int) Math.floor(box.minX);
		int minY = (int) Math.floor(box.minY);
		int minZ = (int) Math.floor(box.minZ);
		int spanX = Math.max(1, (int) Math.ceil(box.maxX) - minX + 1);
		int spanY = Math.max(1, (int) Math.ceil(box.maxY) - minY + 1);
		int spanZ = Math.max(1, (int) Math.ceil(box.maxZ) - minZ + 1);

		for (int i = 0; i < attempts * 4; i++) {
			BlockPos checkPos = new BlockPos(
					minX + level.random.nextInt(spanX),
					minY + level.random.nextInt(spanY),
					minZ + level.random.nextInt(spanZ)
			);
			BlockState state = level.getBlockState(checkPos);
			if (FlammableBlockRegistry.getDefaultInstance().get(state.getBlock()).getBurnChance() > 0) {
				for (Direction d : Direction.values()) {
					BlockPos firePos = checkPos.relative(d);
					if (level.isEmptyBlock(firePos) && BaseFireBlock.canBePlacedAt(level, firePos, d.getOpposite())) {
						level.setBlockAndUpdate(firePos, BaseFireBlock.getState(level, firePos));
						return;
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------
	// WorldlyContainer (Hopper & Dropper compatibility)
	// ------------------------------------------------------------------

	@Override
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.DOWN ? SLOTS_BOTTOM : SLOTS_INPUT;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		if (index >= SLOT_SHARD_0 && index <= SLOT_SHARD_3) {
			return isElementalShard(stack);
		}
		if (index == SLOT_TOOL_IN) {
			return ModToolEffects.isAnyTool(stack);
		}
		if (index == SLOT_FUEL) {
			return AbstractFurnaceBlockEntity.isFuel(stack);
		}
		if (index == SLOT_INFUSED_STONE) {
			return stack.is(ModItems.INFUSED_STONE);
		}
		return false;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		if (!canPlaceItem(index, stack)) {
			return false;
		}
		if (index == SLOT_TOOL_IN) {
			return this.items.get(SLOT_TOOL_IN).isEmpty();
		}
		return true;
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
		return index == SLOT_TOOL_OUT;
	}

	@Override
	public int getContainerSize() {
		return SLOT_COUNT;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack s : this.items) {
			if (!s.isEmpty()) return false;
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return this.items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
		if (!removed.isEmpty()) {
			setChanged();
			if (slot == SLOT_TOOL_IN || slot == SLOT_TOOL_OUT) {
				syncClient();
			}
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		ItemStack removed = ContainerHelper.takeItem(this.items, slot);
		if (!removed.isEmpty() && (slot == SLOT_TOOL_IN || slot == SLOT_TOOL_OUT)) {
			syncClient();
		}
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		this.items.set(slot, stack);
		if (!stack.isEmpty() && stack.getCount() > getMaxStackSize(stack)) {
			stack.setCount(getMaxStackSize(stack));
		}
		setChanged();
		if (slot == SLOT_TOOL_IN || slot == SLOT_TOOL_OUT) {
			syncClient();
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level != null
				&& this.level.getBlockEntity(this.worldPosition) == this
				&& player.distanceToSqr(Vec3.atCenterOf(this.worldPosition)) <= 64.0;
	}

	@Override
	public void clearContent() {
		this.items.clear();
		setChanged();
		syncClient();
	}
}
