package com.lightning.northstar.block.crops;

import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.level.block.Block;

public class SeedItem extends ItemNameBlockItem {

	public SeedItem(Block pBlock, Properties pProperties) {
		super(pBlock, pProperties);
	}

	// fillItemCategory removed in MC 1.21.1 - creative tabs registered via events
}
