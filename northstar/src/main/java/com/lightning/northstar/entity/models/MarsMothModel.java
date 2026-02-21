package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MarsMothEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MarsMothModel extends GeoModel<MarsMothEntity> {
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
	public void setCustomAnimations(MarsMothEntity animatable, long instanceId, AnimationState<MarsMothEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * -Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}
