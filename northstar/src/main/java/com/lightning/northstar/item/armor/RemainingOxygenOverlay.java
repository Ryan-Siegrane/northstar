package com.lightning.northstar.item.armor;

import com.lightning.northstar.world.OxygenStuff;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;

public class RemainingOxygenOverlay implements LayeredDraw.Layer {
	public static final RemainingOxygenOverlay INSTANCE = new RemainingOxygenOverlay();
	
	@Override
	public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.gameMode.getPlayerMode() == GameType.SPECTATOR)
			return;

		LocalPlayer player = mc.player;
		if (player == null)
			return;
		if (player.isCreative())
			return;


		
		ItemStack oxytank = OxygenStuff.getOxy(player);
		if (oxytank.isEmpty()) {
			return;
		}

		CustomData data = oxytank.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
		int timeLeft = data.isEmpty() ? 0 : data.getUnsafe().getInt("Oxygen");

		int width = guiGraphics.guiWidth();
		int height = guiGraphics.guiHeight();
		int baseX = width / 2 + 90;
		int baseY = height - 53 + (oxytank.has(DataComponents.FIRE_RESISTANT) ? 9 : 0);

		Component text = Component.literal(StringUtil.formatTickDuration(Math.max(0, timeLeft - 1) * 20, 20.0F));
		guiGraphics.renderItem(oxytank, baseX, baseY);
		int color = 0xFF_FFFFFF;
		if (timeLeft < 60 && timeLeft % 2 == 0) {
			float mix = Mth.clamp(timeLeft / 60.0F, 0.25F, 1.0F);
			color = mixColors(0xFF_FF0000, color, mix);
		}
		guiGraphics.drawString(mc.font, text, baseX + 16, baseY + 5, color, true);
	}

	private static int mixColors(int from, int to, float blend) {
		int a1 = (from >>> 24) & 0xFF;
		int r1 = (from >>> 16) & 0xFF;
		int g1 = (from >>> 8) & 0xFF;
		int b1 = from & 0xFF;
		int a2 = (to >>> 24) & 0xFF;
		int r2 = (to >>> 16) & 0xFF;
		int g2 = (to >>> 8) & 0xFF;
		int b2 = to & 0xFF;
		int a = Mth.lerpInt(blend, a1, a2);
		int r = Mth.lerpInt(blend, r1, r2);
		int g = Mth.lerpInt(blend, g1, g2);
		int b = Mth.lerpInt(blend, b1, b2);
		return (a << 24) | (r << 16) | (g << 8) | b;
	}
}








