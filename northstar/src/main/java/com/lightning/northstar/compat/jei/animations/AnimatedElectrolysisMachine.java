package com.lightning.northstar.compat.jei.animations;

import com.lightning.northstar.block.NorthstarTechBlocks;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import net.minecraft.client.gui.GuiGraphics;

public class AnimatedElectrolysisMachine extends AnimatedKinetics {

	public AnimatedElectrolysisMachine() {
	}

	@Override
	public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(xOffset, yOffset + 22, 200);
		guiGraphics.pose().mulPose(Axis.XP.rotationDegrees(-15.5f));
		guiGraphics.pose().mulPose(Axis.YP.rotationDegrees(22.5f));
		int scale = 24;

		blockElement(NorthstarTechBlocks.ELECTROLYSIS_MACHINE.getDefaultState())
				.scale(scale)
				.render(guiGraphics);
		guiGraphics.pose().popPose();
	}

}
