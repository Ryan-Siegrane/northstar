package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MarsMothEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.core.processor.IBone;
import software.bernie.geckolib.model.AnimatedTickingGeoModel;
import software.bernie.geckolib.model.provider.data.EntityModelData;

public class MarsMothModel extends AnimatedTickingGeoModel<MarsMothEntity> {
	@Override
	public ResourceLocation getAnimationResource(MarsMothEntity entity) {
		return NorthstarEntityResources.MOTH_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MarsMothEntity entity) {
		return NorthstarEntityResources.MOTH_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MarsMothEntity entity) {
		return NorthstarEntityResources.MOTH_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MarsMothEntity animatable, int instanceId, AnimationState AnimationState) {
		super.setCustomAnimations(animatable, instanceId, AnimationState);
		IBone head = this.getAnimationProcessor().getBone("head");

		EntityModelData extraData = (EntityModelData) AnimationState.getExtraDataOfType(EntityModelData.class).get(0);
		if (head != null) {
			head.setRotationX(extraData.headPitch * -Mth.DEG_TO_RAD);
			head.setRotationY(extraData.netHeadYaw * Mth.DEG_TO_RAD);
		}
	}
}
