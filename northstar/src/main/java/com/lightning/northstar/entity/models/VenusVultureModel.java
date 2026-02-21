package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.VenusVultureEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class VenusVultureModel extends GeoModel<VenusVultureEntity> {
	@Override
	public ResourceLocation getAnimationResource(VenusVultureEntity entity) {
		return NorthstarEntityResources.VULTURE_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(VenusVultureEntity entity) {
		return NorthstarEntityResources.VULTURE_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(VenusVultureEntity entity) {
		return NorthstarEntityResources.VULTURE_TEXTURE;
	}
	@Override
	public void setCustomAnimations(VenusVultureEntity animatable, long instanceId, AnimationState<VenusVultureEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone neck = this.getBone("neck").orElse(null);
		GeoBone head = this.getBone("head").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if(animatable.isFlying()) {
			if (neck != null) {
				neck.setRotX(extraData.headPitch() * -Mth.DEG_TO_RAD);
				neck.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
			}
		}else {
			head.setRotX(((extraData.headPitch() + 90) * -Mth.DEG_TO_RAD));
			head.setRotZ(-((extraData.netHeadYaw()) * Mth.DEG_TO_RAD));
		}
	}
}
