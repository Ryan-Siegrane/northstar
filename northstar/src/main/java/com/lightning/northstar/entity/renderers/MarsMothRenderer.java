package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MarsMothEntity;
import com.lightning.northstar.entity.models.MarsMothModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MarsMothRenderer extends GeoEntityRenderer<MarsMothEntity> {

	public MarsMothRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MarsMothModel());
	}

	@Override
	public RenderType getRenderType(MarsMothEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
