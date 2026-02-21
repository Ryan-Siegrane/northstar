package com.lightning.northstar;

import com.lightning.northstar.block.tech.rocket_controls.RocketControlsHandler;
import com.lightning.northstar.client.renderer.armor.BrokenIronSpaceSuitModelRenderer;
import com.lightning.northstar.client.renderer.armor.IronSpaceSuitModelRenderer;
import com.lightning.northstar.client.renderer.armor.MartianSteelSpaceSuitModelRenderer;
import com.lightning.northstar.item.NorthstarItems;
import com.lightning.northstar.item.armor.RemainingOxygenOverlay;
import com.lightning.northstar.particle.NorthstarParticles;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

@EventBusSubscriber(Dist.CLIENT)
public class NorthstarClient {
	
	@SubscribeEvent
	public static void onTick(ClientTickEvent.Pre event) {
		RocketControlsHandler.tick();
	}
	
	public static void onCtorClient(IEventBus modEventBus, IEventBus forgeEventBus) {
		modEventBus.addListener(NorthstarParticles::registerFactories);
	}

	@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD, modid = Northstar.MOD_ID)
	public static class ModBusEvents {
		@SubscribeEvent
		public static void registerGuiLayers(RegisterGuiLayersEvent event) {
			event.registerAbove(VanillaGuiLayers.AIR_LEVEL, ResourceLocation.fromNamespaceAndPath("northstar", "remaining_oxygen"), RemainingOxygenOverlay.INSTANCE);
		}

		@SubscribeEvent
		public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
			// Iron Space Suit - GeckoLib 3D armor rendering
			IClientItemExtensions ironSuitExtensions = new IClientItemExtensions() {
				private GeoArmorRenderer<?> renderer;

				@Override
				public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
						EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
					if (renderer == null) renderer = new IronSpaceSuitModelRenderer();
					renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
					return renderer;
				}
			};
			event.registerItem(ironSuitExtensions,
					NorthstarItems.IRON_SPACE_SUIT_HELMET.get(),
					NorthstarItems.IRON_SPACE_SUIT_CHESTPIECE.get(),
					NorthstarItems.IRON_SPACE_SUIT_LEGGINGS.get(),
					NorthstarItems.IRON_SPACE_SUIT_BOOTS.get());

			// Broken Iron Space Suit
			IClientItemExtensions brokenSuitExtensions = new IClientItemExtensions() {
				private GeoArmorRenderer<?> renderer;

				@Override
				public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
						EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
					if (renderer == null) renderer = new BrokenIronSpaceSuitModelRenderer();
					renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
					return renderer;
				}
			};
			event.registerItem(brokenSuitExtensions,
					NorthstarItems.BROKEN_IRON_SPACE_SUIT_HELMET.get(),
					NorthstarItems.BROKEN_IRON_SPACE_SUIT_CHESTPIECE.get(),
					NorthstarItems.BROKEN_IRON_SPACE_SUIT_LEGGINGS.get(),
					NorthstarItems.BROKEN_IRON_SPACE_SUIT_BOOTS.get());

			// Martian Steel Space Suit
			IClientItemExtensions martianSuitExtensions = new IClientItemExtensions() {
				private GeoArmorRenderer<?> renderer;

				@Override
				public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack,
						EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
					if (renderer == null) renderer = new MartianSteelSpaceSuitModelRenderer();
					renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
					return renderer;
				}
			};
			event.registerItem(martianSuitExtensions,
					NorthstarItems.MARTIAN_STEEL_SPACE_SUIT_HELMET.get(),
					NorthstarItems.MARTIAN_STEEL_SPACE_SUIT_CHESTPIECE.get(),
					NorthstarItems.MARTIAN_STEEL_SPACE_SUIT_LEGGINGS.get(),
					NorthstarItems.MARTIAN_STEEL_SPACE_SUIT_BOOTS.get());
		}
	}
}
