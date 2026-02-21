package com.lightning.northstar.block.tech.oxygen_concentrator;

import java.util.function.Consumer;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

public class OxygenConcentratorInstance extends SingleAxisRotatingVisual<OxygenConcentratorBlockEntity> implements SimpleDynamicVisual {
	
	private final RotatingInstance fan;
	private final OxygenConcentratorBlockEntity concentrator;

	public OxygenConcentratorInstance(VisualizationContext context, OxygenConcentratorBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.partial(NorthstarPartialModels.HALF_SHAFT));
		this.concentrator = blockEntity;
		fan = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.OXYGEN_CONCENTATOR_FAN))
				.createInstance();
		fan.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		fan.setChanged();
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		transformFan();
	}

	private void transformFan() {
		float speed = concentrator.getSpeed();
		fan.setPosition(getVisualPosition())
				.setRotationalSpeed(speed / 4);
		fan.setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(fan);
	}
	
	@Override
	protected void _delete() {
		super._delete();
		fan.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(fan);
	}
}
