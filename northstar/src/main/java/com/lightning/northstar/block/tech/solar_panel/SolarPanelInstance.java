package com.lightning.northstar.block.tech.solar_panel;

import java.util.function.Consumer;

import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;

public class SolarPanelInstance extends KineticBlockEntityVisual<SolarPanelBlockEntity> {

	public SolarPanelInstance(VisualizationContext context, SolarPanelBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
	}

	@Override
	protected void _delete() {
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
	}

	@Override
	public void updateLight(float partialTick) {
	}
}
