package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MercuryTortoiseEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MercuryTortoiseModel extends GeoModel<MercuryTortoiseEntity> {
	@Override
	public ResourceLocation getAnimationResource(MercuryTortoiseEntity entity) {
		return NorthstarEntityResources.TORTOISE_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MercuryTortoiseEntity entity) {
		return NorthstarEntityResources.TORTOISE_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MercuryTortoiseEntity entity) {
		return NorthstarEntityResources.TORTOISE_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MercuryTortoiseEntity animatable, long instanceId, AnimationState<MercuryTortoiseEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("neck").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}