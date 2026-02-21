package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MercuryRaptorEntity;
import com.lightning.northstar.entity.models.MercuryRaptorModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MercuryRaptorRenderer extends GeoEntityRenderer<MercuryRaptorEntity> {

	public MercuryRaptorRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MercuryRaptorModel());
	}

	@Override
	public RenderType getRenderType(MercuryRaptorEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutoutNoCull(getTextureLocation(animatable));
	}
}