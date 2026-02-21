package com.lightning.northstar.block.tech.combustion_engine;

import java.util.function.Consumer;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.createmod.catnip.math.AngleHelper;
import org.joml.Quaternionf;

public class CombustionEngineInstance extends ShaftVisual<CombustionEngineBlockEntity> implements SimpleDynamicVisual {
	
	private final CombustionEngineBlockEntity engine;
	private final OrientedInstance piston1;
	private final OrientedInstance piston2;
	private final OrientedInstance piston3;
	private final OrientedInstance piston4;
	private final OrientedInstance piston5;
	private final OrientedInstance piston6;
	private float time = 0;

	public CombustionEngineInstance(VisualizationContext context, CombustionEngineBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		Quaternionf q = new Quaternionf().rotationY((float) Math.toRadians(AngleHelper.horizontalAngle(blockState.getValue(CombustionEngineBlock.HORIZONTAL_FACING))));
		piston1 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON1)).createInstance();
		piston1.rotation(q);
		piston2 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON2)).createInstance();
		piston2.rotation(q);
		piston3 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON3)).createInstance();
		piston3.rotation(q);
		piston4 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON4)).createInstance();
		piston4.rotation(q);
		piston5 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON5)).createInstance();
		piston5.rotation(q);
		piston6 = instancerProvider().instancer(InstanceTypes.ORIENTED, Models.partial(NorthstarPartialModels.PISTON6)).createInstance();
		piston6.rotation(q);
		this.engine = blockEntity;
		transformModels();
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		transformModels();
	}

	private void transformModels() {
		if(!engine.isOverStressed() && Math.abs(engine.getSpeed()) > 0) {
			time += engine.getSpeed() * 0.002;
		}
		piston1.position(getVisualPosition()).translatePosition(0, getPistonOffset(time), 0);
		piston1.setChanged();
		piston2.position(getVisualPosition()).translatePosition(0, getPistonOffset(time + 2), 0);
		piston2.setChanged();
		piston3.position(getVisualPosition()).translatePosition(0, getPistonOffset(time + 4), 0);
		piston3.setChanged();
		piston4.position(getVisualPosition()).translatePosition(0, getPistonOffset(time + 8), 0);
		piston4.setChanged();
		piston5.position(getVisualPosition()).translatePosition(0, getPistonOffset(time + 10), 0);
		piston5.setChanged();
		piston6.position(getVisualPosition()).translatePosition(0, getPistonOffset(time + 12), 0);
		piston6.setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(piston1, piston2, piston3, piston4, piston5, piston6);
	}
	
	@Override
	protected void _delete() {
		super._delete();
		piston1.delete();
		piston2.delete();
		piston3.delete();
		piston4.delete();
		piston5.delete();
		piston6.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(piston1);
		consumer.accept(piston2);
		consumer.accept(piston3);
		consumer.accept(piston4);
		consumer.accept(piston5);
		consumer.accept(piston6);
	}

	public float getPistonOffset(double time2) {
		return (float) (Math.sin(time2) * 0.05f);
	}
}
