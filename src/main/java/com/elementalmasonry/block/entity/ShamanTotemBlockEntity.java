package com.elementalmasonry.block.entity;

import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.shaman.TotemElement;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.joml.Vector3f;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks Shaman Totem ownership, active Elemental attunement, and remaining duration (5 hours while placed).
 */
public class ShamanTotemBlockEntity extends BlockEntity {
	public static final int MELODIES_RADIUS = 24;
	public static final int IGNITION_RADIUS = 10;
	public static final int EXHAUSTION_RADIUS = 10;
	public static final int LEVITY_RADIUS = 16;
	public static final int TREMORS_RADIUS = 10;
	public static final int BULWARK_RADIUS = 12;

	private static final String TAG_OWNER_UUID = "OwnerUuid";
	private static final String TAG_OWNER_NAME = "OwnerName";
	private static final String TAG_ELEMENT = "TotemElement";
	private static final String TAG_REMAINING_TICKS = "RemainingTicks";

	private static final Set<GlobalPos> ACTIVE_MELODIES = ConcurrentHashMap.newKeySet();

	@Nullable
	private UUID ownerUuid;
	@Nullable
	private String ownerName;
	private TotemElement element = TotemElement.NONE;
	private int remainingTicks = 0;

	public ShamanTotemBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.SHAMAN_TOTEM, pos, state);
	}

	public void setOwner(UUID uuid, String name) {
		this.ownerUuid = uuid;
		this.ownerName = name;
		this.setChanged();
	}

	public boolean hasOwner() {
		return this.ownerUuid != null;
	}

	public boolean isOwnedBy(@Nullable Player player) {
		if (player == null || this.ownerUuid == null) {
			return false;
		}
		if (this.ownerUuid.equals(player.getUUID())) {
			return true;
		}
		// In dev environments, runClient generates a random Player### UUID each launch
		if (FabricLoader.getInstance().isDevelopmentEnvironment()
				&& this.ownerName != null && this.ownerName.startsWith("Player")
				&& player.getScoreboardName().startsWith("Player")) {
			return true;
		}
		return false;
	}

	@Nullable
	public UUID getOwnerUuid() {
		return this.ownerUuid;
	}

	@Nullable
	public String getOwnerName() {
		return this.ownerName;
	}

	public TotemElement getElement() {
		return this.element;
	}

	public int getRemainingTicks() {
		return this.remainingTicks;
	}

	public void attuneTo(TotemElement newElement) {
		setAttunement(newElement, newElement == TotemElement.NONE ? 0 : TotemElement.MAX_DURATION_TICKS);
	}

	public void setAttunement(TotemElement newElement, int ticks) {
		this.element = newElement != null ? newElement : TotemElement.NONE;
		this.remainingTicks = this.element == TotemElement.NONE ? 0 : Math.max(0, ticks);
		updateMelodiesRegistry();
		if (this.level != null && !this.level.isClientSide) {
			BlockState state = getBlockState();
			if (state.hasProperty(ShamanTotemBlock.ELEMENT) && state.getValue(ShamanTotemBlock.ELEMENT) != this.element) {
				this.level.setBlock(this.worldPosition, state.setValue(ShamanTotemBlock.ELEMENT, this.element), Block.UPDATE_ALL);
			}
			this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
		this.setChanged();
	}

	private void updateMelodiesRegistry() {
		if (this.level == null || this.level.isClientSide) {
			return;
		}
		GlobalPos gp = GlobalPos.of(this.level.dimension(), this.worldPosition);
		if (this.element == TotemElement.MELODIES && !this.isRemoved()) {
			ACTIVE_MELODIES.add(gp);
		} else {
			ACTIVE_MELODIES.remove(gp);
		}
	}

	public static boolean isNearMelodiesTotem(Level level, BlockPos entityPos, net.minecraft.world.entity.Entity entity) {
		var dim = level.dimension();
		double maxSq = MELODIES_RADIUS * MELODIES_RADIUS;
		for (GlobalPos gp : ACTIVE_MELODIES) {
			if (gp.dimension().equals(dim) && gp.pos().distSqr(entityPos) <= maxSq) {
				if (level.isLoaded(gp.pos())
						&& level.getBlockEntity(gp.pos()) instanceof ShamanTotemBlockEntity totem
						&& totem.getElement() == TotemElement.MELODIES) {
					if (entity instanceof Player player && totem.isOwnedBy(player)) {
						continue;
					}
					return true;
				}
				ACTIVE_MELODIES.remove(gp);
			}
		}
		return false;
	}

	@Override
	public void setRemoved() {
		if (this.level != null && !this.level.isClientSide) {
			ACTIVE_MELODIES.remove(GlobalPos.of(this.level.dimension(), this.worldPosition));
		}
		super.setRemoved();
	}

	@Override
	public void setLevel(Level level) {
		super.setLevel(level);
		updateMelodiesRegistry();
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, ShamanTotemBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel) || be.element == TotemElement.NONE) {
			return;
		}

		be.remainingTicks--;
		if (be.remainingTicks <= 0) {
			be.setAttunement(TotemElement.NONE, 0);
			serverLevel.sendParticles(
					ParticleTypes.SMOKE,
					pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
					12, 0.2, 0.3, 0.2, 0.02
			);
			serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 0.7f, 0.7f);
			return;
		}

		long tick = serverLevel.getGameTime();
		tickBoundaryIndicator(serverLevel, pos, be.element, tick);
		switch (be.element) {
			case MELODIES -> tickMelodies(serverLevel, pos, tick);
			case IGNITION -> tickIgnition(serverLevel, pos, be.ownerUuid, tick);
			case EXHAUSTION -> tickExhaustion(serverLevel, pos, be.ownerUuid, tick);
			case LEVITY -> tickLevity(serverLevel, pos, tick);
			case TREMORS -> tickTremors(serverLevel, pos, tick);
			case BULWARK -> tickBulwark(serverLevel, pos, be.ownerUuid, tick);
			default -> {
			}
		}

		if (tick % 100 == 0) {
			be.setChanged();
		}
	}

	private static void tickBoundaryIndicator(ServerLevel level, BlockPos pos, TotemElement element, long tick) {
		if (tick % 6 != 0) {
			return;
		}
		int radius = switch (element) {
			case MELODIES -> MELODIES_RADIUS;
			case IGNITION -> IGNITION_RADIUS;
			case EXHAUSTION -> EXHAUSTION_RADIUS;
			case LEVITY -> LEVITY_RADIUS;
			case TREMORS -> TREMORS_RADIUS;
			case BULWARK -> BULWARK_RADIUS;
			default -> 0;
		};
		if (radius <= 0) {
			return;
		}
		Vector3f color = switch (element) {
			case MELODIES -> new Vector3f(1.0f, 0.82f, 0.25f);
			case IGNITION -> new Vector3f(1.0f, 0.35f, 0.12f);
			case EXHAUSTION -> new Vector3f(0.91f, 0.83f, 0.62f);
			case LEVITY -> new Vector3f(0.42f, 0.83f, 0.97f);
			case TREMORS -> new Vector3f(0.65f, 0.53f, 0.44f);
			case BULWARK -> new Vector3f(0.68f, 0.70f, 0.74f);
			default -> new Vector3f(1.0f, 1.0f, 1.0f);
		};
		DustParticleOptions dust = new DustParticleOptions(color, 1.15f);
		double baseAngle = (tick * 0.08) % (Math.PI * 2.0);
		for (int i = 0; i < 4; i++) {
			double angle = baseAngle + i * (Math.PI / 2.0);
			double px = pos.getX() + 0.5 + Math.cos(angle) * radius;
			double pz = pos.getZ() + 0.5 + Math.sin(angle) * radius;
			level.sendParticles(dust, px, pos.getY() + 0.35, pz, 1, 0.0, 0.05, 0.0, 0.0);
		}
	}

	private static void tickBulwark(ServerLevel level, BlockPos pos, @Nullable UUID ownerUuid, long tick) {
		if (tick % 20 != 0 || ownerUuid == null) {
			return;
		}
		AABB box = new AABB(pos).inflate(BULWARK_RADIUS);
		for (Player player : level.getEntitiesOfClass(Player.class, box)) {
			if (player.getUUID().equals(ownerUuid)) {
				player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false, true));
			}
		}
	}

	private static void tickTremors(ServerLevel level, BlockPos pos, long tick) {
		if (tick % 60 != 0) {
			return;
		}
		level.playSound(null, pos, SoundEvents.DRIPSTONE_BLOCK_BREAK, SoundSource.BLOCKS, 0.8f, 0.55f);
		level.sendParticles(
				new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.DRIPSTONE_BLOCK.defaultBlockState()),
				pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5,
				18, TREMORS_RADIUS * 0.45, 0.15, TREMORS_RADIUS * 0.45, 0.02
		);
		// Check rock ceilings above (high vertical range) and drop pointed dripstone
		for (int attempt = 0; attempt < 4; attempt++) {
			int dx = level.random.nextInt(TREMORS_RADIUS * 2 + 1) - TREMORS_RADIUS;
			int dz = level.random.nextInt(TREMORS_RADIUS * 2 + 1) - TREMORS_RADIUS;
			if (dx * dx + dz * dz > TREMORS_RADIUS * TREMORS_RADIUS) {
				continue;
			}
			for (int dy = 3; dy <= 14; dy++) {
				BlockPos ceilPos = pos.offset(dx, dy, dz);
				BlockPos belowPos = ceilPos.below();
				BlockState ceilState = level.getBlockState(ceilPos);
				if (ceilState.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD)
						|| ceilState.is(Blocks.DRIPSTONE_BLOCK)
						|| ceilState.is(Blocks.COBBLESTONE)) {
					if (level.getBlockState(belowPos).isAir()) {
						BlockState spike = Blocks.POINTED_DRIPSTONE.defaultBlockState()
								.setValue(net.minecraft.world.level.block.PointedDripstoneBlock.TIP_DIRECTION, net.minecraft.core.Direction.DOWN);
						var falling = net.minecraft.world.entity.item.FallingBlockEntity.fall(level, belowPos, spike);
						falling.dropItem = false;
						break;
					}
				}
			}
		}
	}

	private static void tickLevity(ServerLevel level, BlockPos pos, long tick) {
		if (tick % 16 == 0) {
			level.sendParticles(
					ParticleTypes.CLOUD,
					pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 2.5,
					pos.getY() + 0.9 + level.random.nextDouble() * 1.2,
					pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 2.5,
					1, 0.05, 0.04, 0.05, 0.01
			);
		}
		if (tick % 20 == 0) {
			AABB box = new AABB(pos).inflate(LEVITY_RADIUS);
			for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box)) {
				entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false, true));
			}
		}
	}

	private static void tickMelodies(ServerLevel level, BlockPos pos, long tick) {
		if (tick % 18 == 0) {
			level.sendParticles(
					ParticleTypes.NOTE,
					pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4,
					pos.getY() + 1.15,
					pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4,
					1, 0.0, 0.0, 0.0, 0.0
			);
		}
	}

	private static void tickIgnition(ServerLevel level, BlockPos pos, @Nullable UUID ownerUuid, long tick) {
		// Gentle flame fog showing the medium-range area of effect
		if (tick % 4 == 0) {
			for (int i = 0; i < 3; i++) {
				double ang = level.random.nextDouble() * Math.PI * 2.0;
				double dist = 1.2 + level.random.nextDouble() * (IGNITION_RADIUS - 1.2);
				double px = pos.getX() + 0.5 + Math.cos(ang) * dist;
				double pz = pos.getZ() + 0.5 + Math.sin(ang) * dist;
				double py = pos.getY() + 0.15 + level.random.nextDouble() * 0.9;
				level.sendParticles(ParticleTypes.SMALL_FLAME, px, py, pz, 1, 0.02, 0.02, 0.02, 0.01);
			}
		}

		// Occasionally lightly burn non-friendly entities in range
		if (tick % 45 == 0) {
			AABB box = new AABB(pos).inflate(IGNITION_RADIUS);
			List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
			for (LivingEntity entity : entities) {
				if (isFriendlyToOwner(entity, ownerUuid) || entity.fireImmune()) {
					continue;
				}
				if (!(entity instanceof Enemy) || (entity instanceof NeutralMob neutral && !neutral.isAngry())) {
					continue;
				}
				if (level.random.nextFloat() < 0.45f) {
					entity.igniteForSeconds(2.0f);
				}
			}
		}

		// Occasionally spark fire on nearby burnable blocks
		if (tick % 80 == 0 && level.random.nextFloat() < 0.35f) {
			int dx = level.random.nextInt(IGNITION_RADIUS * 2 + 1) - IGNITION_RADIUS;
			int dz = level.random.nextInt(IGNITION_RADIUS * 2 + 1) - IGNITION_RADIUS;
			if (dx * dx + dz * dz <= IGNITION_RADIUS * IGNITION_RADIUS) {
				int dy = level.random.nextInt(5) - 2;
				BlockPos target = pos.offset(dx, dy, dz);
				BlockState bs = level.getBlockState(target);
				if (FlammableBlockRegistry.getDefaultInstance().get(bs.getBlock()).getBurnChance() > 0) {
					BlockPos above = target.above();
					if (level.isEmptyBlock(above)) {
						level.setBlock(above, BaseFireBlock.getState(level, above), Block.UPDATE_ALL);
					}
				}
			}
		}
	}

	private static void tickExhaustion(ServerLevel level, BlockPos pos, @Nullable UUID ownerUuid, long tick) {
		// Subtle sand-like ground overlay across the 10-block area
		if (tick % 2 == 0) {
			BlockParticleOption sandDust = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
			for (int i = 0; i < 4; i++) {
				double ang = level.random.nextDouble() * Math.PI * 2.0;
				double dist = 0.8 + level.random.nextDouble() * (EXHAUSTION_RADIUS - 0.8);
				int sx = (int) Math.floor(pos.getX() + 0.5 + Math.cos(ang) * dist);
				int sz = (int) Math.floor(pos.getZ() + 0.5 + Math.sin(ang) * dist);
				int sy = Math.min(pos.getY() + 3, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz));
				level.sendParticles(sandDust, sx + 0.5, sy + 0.08, sz + 0.5, 1, 0.25, 0.02, 0.25, 0.0);
			}
		}

		// Quicksand-like slowness on all entities other than the owner and pets
		if (tick % 15 == 0) {
			AABB box = new AABB(pos).inflate(EXHAUSTION_RADIUS);
			List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive);
			for (LivingEntity entity : entities) {
				if (isFriendlyToOwner(entity, ownerUuid)) {
					continue;
				}
				entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 2, true, false));
			}
		}
	}

	private static boolean isFriendlyToOwner(LivingEntity entity, @Nullable UUID ownerUuid) {
		if (ownerUuid != null && entity instanceof Player p && p.getUUID().equals(ownerUuid)) {
			return true;
		}
		if (entity instanceof TamableAnimal tame && tame.isTame()) {
			return true;
		}
		if (entity instanceof AbstractHorse horse && horse.isTamed()) {
			return true;
		}
		return entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null;
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		if (this.ownerUuid != null) {
			tag.putUUID(TAG_OWNER_UUID, this.ownerUuid);
		}
		if (this.ownerName != null && !this.ownerName.isEmpty()) {
			tag.putString(TAG_OWNER_NAME, this.ownerName);
		}
		tag.putString(TAG_ELEMENT, this.element.getSerializedName());
		tag.putInt(TAG_REMAINING_TICKS, this.remainingTicks);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.ownerUuid = tag.hasUUID(TAG_OWNER_UUID) ? tag.getUUID(TAG_OWNER_UUID) : null;
		this.ownerName = tag.contains(TAG_OWNER_NAME) ? tag.getString(TAG_OWNER_NAME) : null;
		this.element = TotemElement.NONE;
		if (tag.contains(TAG_ELEMENT)) {
			String elemId = tag.getString(TAG_ELEMENT);
			for (TotemElement e : TotemElement.values()) {
				if (e.getSerializedName().equals(elemId)) {
					this.element = e;
					break;
				}
			}
		}
		this.remainingTicks = tag.getInt(TAG_REMAINING_TICKS);
		updateMelodiesRegistry();
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
