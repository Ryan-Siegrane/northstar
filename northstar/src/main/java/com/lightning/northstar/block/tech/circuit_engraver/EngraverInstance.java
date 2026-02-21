package com.lightning.northstar.block.tech.circuit_engraver;

import java.util.function.Consumer;

import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.lightning.northstar.sound.NorthstarSounds;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.base.ShaftVisual;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import net.createmod.catnip.animation.AnimationTickHolder;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;

public class EngraverInstance extends ShaftVisual<CircuitEngraverBlockEntity> implements SimpleDynamicVisual {

	private final RotatingInstance crystalHead;
	private final RotatingInstance crystalLaser;
	private final CircuitEngraverBlockEntity engraver;
	private int sound = 0;

	public EngraverInstance(VisualizationContext context, CircuitEngraverBlockEntity blockEntity, float partialTick) {
		super(context, blockEntity, partialTick);
		this.engraver = blockEntity;
		
		crystalHead = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.CIRCUIT_ENGRAVER_HEAD))
				.createInstance();
		crystalLaser = instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(NorthstarPartialModels.CIRCUIT_ENGRAVER_LASER))
				.createInstance();

		crystalHead.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		crystalLaser.setRotationAxis(Direction.Axis.Y)
				.setPosition(getVisualPosition());
		crystalHead.setChanged();
		crystalLaser.setChanged();
	}

	@Override
	public void beginFrame(DynamicVisual.Context ctx) {
		transformHead();
	}
	
	private void transformHead() {
		boolean runnin = engraver.engravingBehaviour.running;
		sound++;
		float speed = engraver.getRenderedHeadRotationSpeed(AnimationTickHolder.getPartialTicks());
		crystalHead.setPosition(getVisualPosition())
				.setRotationalSpeed(speed / 2);
		crystalHead.setChanged();
		if (runnin) {			
			crystalLaser.setPosition(getVisualPosition().getX(), (float) (getVisualPosition().getY() + -0.16), getVisualPosition().getZ())
					.setRotationalSpeed(speed / 1.5F);
			if (sound % 60 == 0) {
				sound = 0;
				engraver.getLevel().playLocalSound(engraver.getBlockPos().getX(), engraver.getBlockPos().getY(), engraver.getBlockPos().getZ(),
						NorthstarSounds.LASER_BURN.get(), SoundSource.BLOCKS, 0.5f, 0.5f, false);
			}
		} else {
			crystalLaser.setPosition(getVisualPosition().getX(), (float) (getVisualPosition().getY() + -100000000), getVisualPosition().getZ());
		}
		crystalLaser.setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		super.updateLight(partialTick);
		relight(crystalHead, crystalLaser);
	}

	@Override
	protected void _delete() {
		super._delete();
		crystalHead.delete();
		crystalLaser.delete();
	}

	@Override
	public void collectCrumblingInstances(Consumer<Instance> consumer) {
		super.collectCrumblingInstances(consumer);
		consumer.accept(crystalHead);
		consumer.accept(crystalLaser);
	}
}
