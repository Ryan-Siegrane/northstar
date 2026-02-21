package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MarsToadEntity;
import com.lightning.northstar.entity.models.MarsToadModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MarsToadRenderer extends GeoEntityRenderer<MarsToadEntity> {

	public MarsToadRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MarsToadModel());
	}

	@Override
	public RenderType getRenderType(MarsToadEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
