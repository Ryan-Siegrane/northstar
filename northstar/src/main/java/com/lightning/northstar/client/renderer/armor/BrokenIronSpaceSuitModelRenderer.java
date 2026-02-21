package com.lightning.northstar.client.renderer.armor;

import com.lightning.northstar.client.model.armor.BrokenIronSpaceSuitArmorModel;
import com.lightning.northstar.item.armor.BrokenIronSpaceSuitArmorItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class BrokenIronSpaceSuitModelRenderer extends GeoArmorRenderer<BrokenIronSpaceSuitArmorItem> {
	public BrokenIronSpaceSuitModelRenderer() {
		super(new BrokenIronSpaceSuitArmorModel());
	}
}
