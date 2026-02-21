package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MarsToadEntity;
import com.lightning.northstar.entity.MarsWormEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MarsToadModel extends GeoModel<MarsToadEntity> {
	@Override
	public ResourceLocation getAnimationResource(MarsToadEntity entity) {
		return NorthstarEntityResources.TOAD_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MarsToadEntity entity) {
		return NorthstarEntityResources.TOAD_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MarsToadEntity entity) {
		return NorthstarEntityResources.TOAD_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MarsToadEntity animatable, long instanceId, AnimationState<MarsToadEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}
