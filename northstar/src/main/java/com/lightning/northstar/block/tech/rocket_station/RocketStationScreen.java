package com.lightning.northstar.block.tech.rocket_station;

import java.util.List;

import com.google.common.collect.Lists;
import com.lightning.northstar.Northstar;
import com.lightning.northstar.NorthstarPackets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.lightning.northstar.util.Lang;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

@OnlyIn(Dist.CLIENT)
public class RocketStationScreen extends AbstractContainerScreen<RocketStationMenu> implements ContainerListener {
	   private final ResourceLocation TABLE_LOCATION =  Northstar.asResource("textures/gui/rocket_station.png");

	public RocketStationScreen(RocketStationMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
		super(pMenu, pPlayerInventory, pTitle);

	}

	   protected void subInit() {
	   }

	   protected void init() {
	      super.init();
	      this.subInit();
	      this.menu.addSlotListener(this);
	   }

	   public void removed() {
	      super.removed();
	      this.menu.removeSlotListener(this);
	   }

	   public void render(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
	      this.renderBackground(guiGraphics, pMouseX, pMouseY, pPartialTick);
	      super.render(guiGraphics, pMouseX, pMouseY, pPartialTick);
	      RenderSystem.disableBlend();
	      this.renderFg(guiGraphics, pMouseX, pMouseY, pPartialTick);;
	      this.renderButtons(guiGraphics, pMouseX, pMouseY, pPartialTick);
	      this.renderCost(guiGraphics, pPartialTick);
	      this.renderTooltip(guiGraphics, pMouseX, pMouseY);
	   }
	   
	   protected void renderCost(GuiGraphics guiGraphics, float delta) {
		   this.menu.slotsChanged(this.menu.container);
		   int x = ((width - (imageWidth + (imageWidth / 2))) / 2);
		   int y = (height - (imageHeight + (imageHeight / 2))) / 2;
		   if (this.menu.blockEntity == null) {
		   }
		   if(this.menu.target != null)
		   guiGraphics.drawString(this.font, Component.literal("Estimated Fuel Cost: " + this.menu.fuelCost + " gJ"), x + imageWidth - 110, y + imageWidth - 100, 0x313a54);
		   if(this.menu.target == null)
		guiGraphics.drawString(this.font, Component.literal("Invalid Target"), x + imageWidth - 40, y + imageWidth - 100, 0x313a54);
	   }
	   
	   protected void renderButtons(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
	        int x = ((width - (imageWidth + (imageWidth / 2))) / 2);
	        int y = (height - (imageHeight + (imageHeight / 2))) / 2;
		   
	       IconButton assemble = new IconButton(x + imageWidth - 10, y + imageHeight - 79, AllIcons.I_ADD);
		   assemble.setToolTip(Lang.translateDirect("station.assemble_train"));
		   assemble.withCallback(() -> {
				PacketDistributor.sendToServer(RocketStationEditPacket.tryAssemble(menu.blockEntity.getBlockPos()));
				removed(); onClose();
			});
		   assemble.render(guiGraphics, mouseX, mouseY, delta);
		   addRenderableWidget(assemble);
		   
		   if ((Math.abs(x + imageWidth - mouseX) < 9 && Math.abs(y + imageHeight - 79 + 9 - mouseY) < 9)) {
	            List<Component> list = Lists.newArrayList();
	            RenderSystem.colorMask(true, true, true, true);
	            list.add((Lang.translateDirect("northstar.gui.rocket_station.assemble").withStyle(ChatFormatting.WHITE)));
	               
	            guiGraphics.renderComponentTooltip(this.font, list, mouseX, mouseY);
	        }
		   
	   }
	   protected void assemble() {
		   if (this.menu != null)
		   {this.menu.assemble();}

	   }

	   protected void renderFg(GuiGraphics guiGraphics, int pMouseX, int pMouseY, float pPartialTick) {

	   }
	   
	   protected void renderLabels(GuiGraphics guiGraphics, int pX, int pY) {
		      RenderSystem.disableBlend();
		      super.renderLabels(guiGraphics, pX, pY);
	   }

	   protected void renderBg(GuiGraphics guiGraphics, float pPartialTick, int pX, int pY) {
	      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
	      int i = (this.width - this.imageWidth) / 2;
	      int j = (this.height - this.imageHeight) / 2;
	      guiGraphics.blit(this.TABLE_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
	      guiGraphics.blit(this.TABLE_LOCATION, i + 59, j + 20, 0, this.imageHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16), 110, 16);
	      if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
	         guiGraphics.blit(this.TABLE_LOCATION, i + 99, j + 45, this.imageWidth, 0, 28, 21);
	      }

	   }

	   public void dataChanged(AbstractContainerMenu pContainerMenu, int pDataSlotIndex, int pValue) {
		   
	   }

	   /**
	    * Sends the contents of an inventory slot to the client-side Container. This doesn't have to match the actual
	    * contents of that slot.
	    */
	   public void slotChanged(AbstractContainerMenu pContainerToSend, int pSlotInd, ItemStack pStack) {
	   }
}
