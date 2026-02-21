package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MoonEelEntity;
import com.lightning.northstar.entity.models.MoonEelModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MoonEelRenderer extends GeoEntityRenderer<MoonEelEntity> {

	public MoonEelRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MoonEelModel());
	}

	@Override
	public RenderType getRenderType(MoonEelEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}