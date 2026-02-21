package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.VenusStoneBullEntity;
import com.lightning.northstar.entity.models.VenusStoneBullModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class VenusStoneBullRenderer extends GeoEntityRenderer<VenusStoneBullEntity> {

	public VenusStoneBullRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new VenusStoneBullModel());
	}

	@Override
	public RenderType getRenderType(VenusStoneBullEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
