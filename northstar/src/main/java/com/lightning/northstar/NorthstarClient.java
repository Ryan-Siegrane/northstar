package com.lightning.northstar;

import com.lightning.northstar.block.tech.rocket_controls.RocketControlsHandler;
import com.lightning.northstar.item.armor.RemainingOxygenOverlay;
import com.lightning.northstar.particle.NorthstarParticles;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.resources.ResourceLocation;

@EventBusSubscriber(Dist.CLIENT)
public class NorthstarClient {
	
	@SubscribeEvent
	public static void onTick(ClientTickEvent.Pre event) {
		RocketControlsHandler.tick();
	}
	
	public static void onCtorClient(IEventBus modEventBus, IEventBus forgeEventBus) {
		modEventBus.addListener(NorthstarParticles::registerFactories);
	}

	@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
	public static class ModBusEvents {
		@SubscribeEvent
		public static void registerGuiLayers(RegisterGuiLayersEvent event) {
			// TODO: Verify NeoForge 1.21.1 GUI layer registration API
			event.registerAbove(VanillaGuiLayers.AIR_LEVEL, ResourceLocation.fromNamespaceAndPath("northstar", "remaining_oxygen"), RemainingOxygenOverlay.INSTANCE);
		}
		
	}
}
