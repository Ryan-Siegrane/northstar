package com.lightning.northstar.compat.jei.subcategory;

import com.lightning.northstar.compat.jei.animations.AnimatedEngraver;
import net.minecraft.client.gui.GuiGraphics;
import com.simibubi.create.compat.jei.category.sequencedAssembly.SequencedAssemblySubCategory;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;

public class AssemblyEngraving extends SequencedAssemblySubCategory {

	AnimatedEngraver engraver;

	public AssemblyEngraving() {
		super(25);
		engraver = new AnimatedEngraver();
	}

	@Override
	public void draw(SequencedRecipe<?> recipe, GuiGraphics guiGraphics, double mouseX, double mouseY, int index) {
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(-5.5, 46.3, 0);
		guiGraphics.pose().scale(.625f, .625f, .625f);
		engraver.draw(guiGraphics, getWidth() / 2, 30);
		guiGraphics.pose().popPose();
	}

}
