package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MoonLunargradeEntity;
import com.lightning.northstar.entity.MoonSnailEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MoonSnailModel extends GeoModel<MoonSnailEntity> {
	@Override
	public ResourceLocation getAnimationResource(MoonSnailEntity entity) {
		return NorthstarEntityResources.SNAIL_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MoonSnailEntity entity) {
		return NorthstarEntityResources.SNAIL_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MoonSnailEntity entity) {
		return NorthstarEntityResources.SNAIL_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MoonSnailEntity animatable, long instanceId, AnimationState<MoonSnailEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}
