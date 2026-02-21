package com.lightning.northstar.block.tech.cogs;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.BracketedKineticBlockEntity;

import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class IronCogwheelVisual {

	public static BlockEntityVisual<BracketedKineticBlockEntity> create(
			VisualizationContext context, BracketedKineticBlockEntity blockEntity, float partialTick) {
		return new SingleAxisRotatingVisual<>(context, blockEntity, partialTick,
				Models.partial(NorthstarPartialModels.IRON_COGWHEEL));
	}
}
