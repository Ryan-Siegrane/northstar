package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MercuryTortoiseEntity;
import com.lightning.northstar.entity.models.MercuryTortoiseModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MercuryTortoiseRenderer extends GeoEntityRenderer<MercuryTortoiseEntity> {

	public MercuryTortoiseRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MercuryTortoiseModel());
	}

	@Override
	public RenderType getRenderType(MercuryTortoiseEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}