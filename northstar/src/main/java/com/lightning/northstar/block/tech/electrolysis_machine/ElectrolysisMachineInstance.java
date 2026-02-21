package com.lightning.northstar.block.tech.electrolysis_machine;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;

public class ElectrolysisMachineInstance extends SingleAxisRotatingVisual<ElectrolysisMachineBlockEntity> {

	public ElectrolysisMachineInstance(VisualizationContext context, ElectrolysisMachineBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.partial(NorthstarPartialModels.HALF_SHAFT));
	}
}