package com.elementalmasonry.mixin;

import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
	@Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
	private void elementalMasonry$preventEnchantingInfusedTools(CallbackInfoReturnable<Boolean> cir) {
		ItemStack self = (ItemStack) (Object) this;
		if (ModToolEffects.getInfusion(self) != ElementalFusion.NONE) {
			cir.setReturnValue(false);
		}
	}
}
