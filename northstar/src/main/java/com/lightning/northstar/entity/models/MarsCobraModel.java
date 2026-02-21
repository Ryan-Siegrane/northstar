package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MarsCobraEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MarsCobraModel extends GeoModel<MarsCobraEntity> {
	@Override
	public ResourceLocation getAnimationResource(MarsCobraEntity entity) {
		return NorthstarEntityResources.COBRA_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MarsCobraEntity entity) {
		return NorthstarEntityResources.COBRA_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MarsCobraEntity entity) {
		return NorthstarEntityResources.COBRA_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MarsCobraEntity animatable, long instanceId, AnimationState<MarsCobraEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX((extraData.headPitch() * -Mth.DEG_TO_RAD));
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
//			head.setRotZ((extraData.netHeadYaw() * Mth.DEG_TO_RAD));
		}
	}
}
