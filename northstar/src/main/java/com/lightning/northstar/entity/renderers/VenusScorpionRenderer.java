package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.VenusScorpionEntity;
import com.lightning.northstar.entity.models.VenusScorpionModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class VenusScorpionRenderer extends GeoEntityRenderer<VenusScorpionEntity> {

	public VenusScorpionRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new VenusScorpionModel());
	}

	@Override
	public RenderType getRenderType(VenusScorpionEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
