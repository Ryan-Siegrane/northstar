package com.lightning.northstar.client.renderer.armor;

import com.lightning.northstar.client.model.armor.MartianSteelSpaceSuitArmorModel;
import com.lightning.northstar.item.armor.MartianSteelSpaceSuitArmorItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class MartianSteelSpaceSuitModelRenderer extends GeoArmorRenderer<MartianSteelSpaceSuitArmorItem> {
	public MartianSteelSpaceSuitModelRenderer() {
		super(new MartianSteelSpaceSuitArmorModel());
	}
}
