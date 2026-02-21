package com.lightning.northstar.entity.renderers;

import com.lightning.northstar.entity.MoonLunargradeEntity;
import com.lightning.northstar.entity.models.MoonLunargradeModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import javax.annotation.Nullable;

public class MoonLunargradeRenderer extends GeoEntityRenderer<MoonLunargradeEntity> {

	public MoonLunargradeRenderer(EntityRendererProvider.Context renderManager) {
		super(renderManager, new MoonLunargradeModel());
	}

	@Override
	public RenderType getRenderType(MoonLunargradeEntity animatable, ResourceLocation texture,
									@Nullable MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(getTextureLocation(animatable));
	}
}
