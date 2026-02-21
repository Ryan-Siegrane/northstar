package com.lightning.northstar.client.renderer.armor;

import com.lightning.northstar.client.model.armor.IronSpaceSuitArmorModel;
import com.lightning.northstar.item.armor.IronSpaceSuitArmorItem;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class IronSpaceSuitModelRenderer extends GeoArmorRenderer<IronSpaceSuitArmorItem> {
	public IronSpaceSuitModelRenderer() {
		super(new IronSpaceSuitArmorModel());
	}
}
