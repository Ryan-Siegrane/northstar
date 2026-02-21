package com.lightning.northstar.entity.models;

import com.lightning.northstar.client.NorthstarEntityResources;
import com.lightning.northstar.entity.MarsWormEntity;
import com.lightning.northstar.entity.MoonLunargradeEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class MoonLunargradeModel extends GeoModel<MoonLunargradeEntity> {
	@Override
	public ResourceLocation getAnimationResource(MoonLunargradeEntity entity) {
		return NorthstarEntityResources.LUNARGRADE_ANIMATIONS;
	}

	@Override
	public ResourceLocation getModelResource(MoonLunargradeEntity entity) {
		return NorthstarEntityResources.LUNARGRADE_MODEL;
	}

	@Override
	public ResourceLocation getTextureResource(MoonLunargradeEntity entity) {
		return NorthstarEntityResources.LUNARGRADE_TEXTURE;
	}
	@Override
	public void setCustomAnimations(MoonLunargradeEntity animatable, long instanceId, AnimationState<MoonLunargradeEntity> animationState) {
		super.setCustomAnimations(animatable, instanceId, animationState);
		GeoBone head = this.getBone("neck").orElse(null);

		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
		if (head != null) {
			head.setRotX(extraData.headPitch() * Mth.DEG_TO_RAD);
			head.setRotY(extraData.netHeadYaw() * Mth.DEG_TO_RAD);
		}
	}
}
