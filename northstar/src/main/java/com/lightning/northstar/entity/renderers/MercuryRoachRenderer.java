package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MercuryRoachEntity;
import com.lightning.northstar.entity.models.MercuryRoachModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MercuryRoachRenderer extends GeoEntityRenderer<MercuryRoachEntity> {

	public MercuryRoachRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MercuryRoachModel());
	}

	@Override
	public RenderType getRenderType(MercuryRoachEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}