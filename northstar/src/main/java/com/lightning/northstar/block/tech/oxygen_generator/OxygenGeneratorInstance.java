package com.lightning.northstar.block.tech.oxygen_generator;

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

public class OxygenGeneratorInstance extends SingleAxisRotatingVisual<OxygenGeneratorBlockEntity> implements SimpleDynamicVisual {

	private final RotatingInstance propeller;
	private final OxygenGeneratorBlockEntity gen;
	
	public OxygenGeneratorInstance(VisualizationContext context, OxygenGeneratorBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick, Models.partial(NorthstarPartialModels.HALF_SHAFT));
		propeller = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.OXYGEN_FAN))
				.createInstance();
		propeller.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		propeller.setChanged();
		gen = blockEntity;
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		transformSpinnys();
	}

	private void transformSpinnys() {
		float speed = gen.getSpeed();
		propeller.setPosition(getVisualPosition())
				.setRotationalSpeed(speed);
		propeller.setChanged();
	}
	
	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(propeller);
	}
	
	@Override
	protected void _delete() {
		super._delete();
		propeller.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(propeller);
	}
}
