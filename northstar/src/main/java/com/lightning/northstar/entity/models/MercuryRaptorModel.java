package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MercuryRaptorEntity;
import com.lightning.northstar.entity.MoonLunargradeEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MercuryRaptorModel extends GeoModel<MercuryRaptorEntity> {
	@Override
	public ResourceLocation getAnimationResource(MercuryRaptorEntity entity) {
		return NorthstarEntityResources.RAPTOR_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MercuryRaptorEntity entity) {
		return NorthstarEntityResources.RAPTOR_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MercuryRaptorEntity entity) {
		return NorthstarEntityResources.RAPTOR_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MercuryRaptorEntity animatable, long instanceId, AnimationState<MercuryRaptorEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * -Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}