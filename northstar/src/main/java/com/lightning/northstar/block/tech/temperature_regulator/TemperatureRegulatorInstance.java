package com.lightning.northstar.block.tech.temperature_regulator;

import java.util.function.Consumer;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.lightning.northstar.world.dimension.NorthstarPlanets;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

public class TemperatureRegulatorInstance extends SingleAxisRotatingVisual<TemperatureRegulatorBlockEntity> implements SimpleDynamicVisual {
	
	private final RotatingInstance warmSpinny;
	private final RotatingInstance coldSpinny;
	private final TemperatureRegulatorBlockEntity regulator;

	public TemperatureRegulatorInstance(VisualizationContext context, TemperatureRegulatorBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.partial(NorthstarPartialModels.HALF_SHAFT));
		this.regulator = blockEntity;
		warmSpinny = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.WARM_SPINNY))
				.createInstance();
		warmSpinny.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		warmSpinny.setChanged();
		coldSpinny = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.COLD_SPINNY))
				.createInstance();
		coldSpinny.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		coldSpinny.setChanged();
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		transformSpinnys();
	}
	
	private void transformSpinnys() {
		float speed = regulator.getSpeed();
		if(regulator.temp >= NorthstarPlanets.getPlanetTemp(level.dimension())) {
			warmSpinny.setPosition(getVisualPosition())
					.setRotationalSpeed(speed / 2);
			coldSpinny.setPosition(getVisualPosition()).nudge(0, -1500, 0)
					.setRotationalSpeed(speed / 2);
		}
		if(regulator.temp < NorthstarPlanets.getPlanetTemp(level.dimension())) {
			warmSpinny.setPosition(getVisualPosition()).nudge(0, -1500, 0)
					.setRotationalSpeed(speed / 2);
			coldSpinny.setPosition(getVisualPosition())
					.setRotationalSpeed(speed / 2);
		}
		warmSpinny.setChanged();
		coldSpinny.setChanged();
	}
	
	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(warmSpinny);
		relight(coldSpinny);
	}
	
	@Override
	protected void _delete() {
		super._delete();
		warmSpinny.delete();
		coldSpinny.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(warmSpinny);
		consumer.accept(coldSpinny);
	}
}
