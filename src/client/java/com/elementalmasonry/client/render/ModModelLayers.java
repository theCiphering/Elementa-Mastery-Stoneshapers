package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class ModModelLayers {
	public static final ModelLayerLocation GRANELING =
			new ModelLayerLocation(ElementalMasonry.id("graneling"), "main");
	public static final ModelLayerLocation SANDSTONE_SENTINEL =
			new ModelLayerLocation(ElementalMasonry.id("sandstone_sentinel"), "main");
	public static final ModelLayerLocation COBBLER =
			new ModelLayerLocation(ElementalMasonry.id("cobbler"), "main");
	public static final ModelLayerLocation EMBERSTONE_ELEMENTAL =
			new ModelLayerLocation(ElementalMasonry.id("emberstone_elemental"), "main");
	public static final ModelLayerLocation TAIGASTONE_ELEMENTAL =
			new ModelLayerLocation(ElementalMasonry.id("taigastone_elemental"), "main");

	private ModModelLayers() {
	}
}
