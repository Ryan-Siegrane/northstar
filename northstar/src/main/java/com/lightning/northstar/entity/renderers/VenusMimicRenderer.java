package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.VenusMimicEntity;
import com.lightning.northstar.entity.models.VenusMimicModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class VenusMimicRenderer extends GeoEntityRenderer<VenusMimicEntity> {

	public VenusMimicRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new VenusMimicModel());
	}

	@Override
	public RenderType getRenderType(VenusMimicEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
