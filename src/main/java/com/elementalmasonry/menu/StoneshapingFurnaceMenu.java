package com.elementalmasonry.menu;

import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.registry.ModMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.jetbrains.annotations.Nullable;

public class StoneshapingFurnaceMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;
	@Nullable
	private final StoneshapingFurnaceBlockEntity blockEntity;

	public StoneshapingFurnaceMenu(int containerId, Inventory playerInventory) {
		this(containerId, playerInventory, new SimpleContainer(StoneshapingFurnaceBlockEntity.SLOT_COUNT), new SimpleContainerData(8));
	}

	public StoneshapingFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
		super(ModMenuTypes.STONESHAPING_FURNACE, containerId);
		this.container = container;
		this.data = data;
		this.blockEntity = (container instanceof StoneshapingFurnaceBlockEntity be) ? be : null;
		this.addDataSlots(data);

		// 2x2 Elemental Shard input grid (top-left under "Pressure")
		for (int row = 0; row < 2; row++) {
			for (int col = 0; col < 2; col++) {
				int idx = row * 2 + col;
				this.addSlot(new Slot(this.container, idx, 20 + col * 18, 29 + row * 18) {
					@Override
					public boolean mayPlace(ItemStack stack) {
						return StoneshapingFurnaceBlockEntity.isElementalShard(stack);
					}
				});
			}
		}

		// Normal tool input (bottom-center under "Infuse" - accepts any tool so invalid tiers show an X)
		this.addSlot(new Slot(this.container, StoneshapingFurnaceBlockEntity.SLOT_TOOL_IN, 80, 82) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return ModToolEffects.isAnyTool(stack);
			}
		});

		// Output Infused Tool (top-center under "Infuse")
		this.addSlot(new Slot(this.container, StoneshapingFurnaceBlockEntity.SLOT_TOOL_OUT, 80, 29) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});

		// Heat source / fuel slot (bottom-right left)
		this.addSlot(new Slot(this.container, StoneshapingFurnaceBlockEntity.SLOT_FUEL, 128, 82) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return AbstractFurnaceBlockEntity.isFuel(stack);
			}
		});

		// Infused Stone catalyst slot (bottom-right right, next to Fuel)
		this.addSlot(new Slot(this.container, StoneshapingFurnaceBlockEntity.SLOT_INFUSED_STONE, 148, 82) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return stack.is(ModItems.INFUSED_STONE);
			}
		});

		// Filled Geode slot (sits at the Pressured Fusion display slot at 30, 82)
		this.addSlot(new Slot(this.container, StoneshapingFurnaceBlockEntity.SLOT_GEODE, 30, 82) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return getActiveFusion() == ElementalFusion.NONE && StoneshapingFurnaceBlockEntity.isFilledGeode(stack);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});

		// Player Inventory (3x9)
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 12 + col * 18, 114 + row * 18));
			}
		}

		// Player Hotbar (1x9)
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 12 + col * 18, 172));
		}
	}

	public void dispelFusion(Player player) {
		if (this.blockEntity != null) {
			this.blockEntity.dispelActiveFusion(player);
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return this.container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack copy = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack stack = slot.getItem();
			copy = stack.copy();
			if (index < StoneshapingFurnaceBlockEntity.SLOT_COUNT) {
				if (!this.moveItemStackTo(stack, StoneshapingFurnaceBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (StoneshapingFurnaceBlockEntity.isElementalShard(stack)) {
				if (!this.moveItemStackTo(stack, 0, 4, false)) {
					return ItemStack.EMPTY;
				}
			} else if (ModToolEffects.isAnyTool(stack)) {
				if (!this.moveItemStackTo(stack, 4, 5, false)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.is(ModItems.INFUSED_STONE)) {
				if (!this.moveItemStackTo(stack, 7, 8, false)) {
					return ItemStack.EMPTY;
				}
			} else if (StoneshapingFurnaceBlockEntity.isFilledGeode(stack)) {
				if (!this.moveItemStackTo(stack, StoneshapingFurnaceBlockEntity.SLOT_GEODE, StoneshapingFurnaceBlockEntity.SLOT_GEODE + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (AbstractFurnaceBlockEntity.isFuel(stack)) {
				if (!this.moveItemStackTo(stack, 6, 7, false)) {
					return ItemStack.EMPTY;
				}
			} else if (index < StoneshapingFurnaceBlockEntity.SLOT_COUNT + 27) {
				if (!this.moveItemStackTo(stack, StoneshapingFurnaceBlockEntity.SLOT_COUNT + 27, this.slots.size(), false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, StoneshapingFurnaceBlockEntity.SLOT_COUNT, StoneshapingFurnaceBlockEntity.SLOT_COUNT + 27, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return copy;
	}

	public int getHeat() {
		return this.data.get(0);
	}

	public int getMaxHeat() {
		return Math.max(1, this.data.get(1));
	}

	public int getCoalHeatCap() {
		return this.data.get(2);
	}

	public int getPressureProgress() {
		return this.data.get(3);
	}

	public int getPressureMax() {
		return Math.max(1, this.data.get(4));
	}

	public int getInfuseProgress() {
		return this.data.get(5);
	}

	public int getInfuseMax() {
		return Math.max(1, this.data.get(6));
	}

	public ElementalFusion getActiveFusion() {
		int ord = this.data.get(7);
		ElementalFusion[] vals = ElementalFusion.values();
		return (ord >= 0 && ord < vals.length) ? vals[ord] : ElementalFusion.NONE;
	}
}
