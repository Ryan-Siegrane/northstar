package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.VenusVultureEntity;
import com.lightning.northstar.entity.models.VenusVultureModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class VenusVultureRenderer extends GeoEntityRenderer<VenusVultureEntity> {

	public VenusVultureRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new VenusVultureModel());
	}

	@Override
	public RenderType getRenderType(VenusVultureEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
