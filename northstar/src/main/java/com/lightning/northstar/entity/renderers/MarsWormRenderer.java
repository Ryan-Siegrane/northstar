package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MarsWormEntity;
import com.lightning.northstar.entity.models.MarsWormModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MarsWormRenderer extends GeoEntityRenderer<MarsWormEntity> {

	public MarsWormRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MarsWormModel());
	}

	@Override
	public RenderType getRenderType(MarsWormEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
