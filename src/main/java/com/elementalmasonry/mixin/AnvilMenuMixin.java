package com.elementalmasonry.mixin;

import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
	protected AnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
		super(type, containerId, playerInventory, access);
	}

	@Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
	private void elementalMasonry$blockInfusionAndEnchantmentCombine(CallbackInfo ci) {
		ItemStack left = this.inputSlots.getItem(0);
		ItemStack right = this.inputSlots.getItem(1);
		boolean leftInfused = ModToolEffects.getInfusion(left) != ElementalFusion.NONE;
		boolean rightInfused = ModToolEffects.getInfusion(right) != ElementalFusion.NONE;
		boolean leftEnchanted = left.isEnchanted() || left.is(Items.ENCHANTED_BOOK);
		boolean rightEnchanted = right.isEnchanted() || right.is(Items.ENCHANTED_BOOK);

		if ((leftInfused && rightEnchanted) || (rightInfused && leftEnchanted)) {
			this.resultSlots.setItem(0, ItemStack.EMPTY);
			ci.cancel();
		}
	}
}
