package com.lightning.northstar.block.tech.rocket_controls;

import java.util.function.Consumer;

import com.lightning.northstar.block.tech.NorthstarPartialModels;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import org.joml.Quaternionf;

public class RocketControlsInstance extends AbstractBlockEntityVisual<RocketControlsBlockEntity> implements SimpleDynamicVisual {

	private final OrientedInstance lever;
	
	public RocketControlsInstance(VisualizationContext context, RocketControlsBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		Quaternionf q = new Quaternionf().rotationY((float) Math.toRadians(AngleHelper.horizontalAngle(blockState.getValue(RocketControlsBlock.FACING))));
		lever = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.CONTROL_LEVER_BLOCK))
				.createInstance();
		lever.rotation(q);
		lever.position(getVisualPosition());
		lever.setChanged();
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		lever.position(getVisualPosition());
		lever.setChanged();
	}
	
	@Override
	public void updateLight(float partialTick) {
		relight(lever);
	}

	@Override
	protected void _delete() {
		lever.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		consumer.accept(lever);
	}
}
