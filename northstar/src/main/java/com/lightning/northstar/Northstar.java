package com.lightning.northstar;

import org.slf4j.Logger;

import com.lightning.northstar.block.NorthstarBlocks;
import com.lightning.northstar.block.NorthstarTechBlocks;
import com.lightning.northstar.block.entity.NorthstarBlockEntityTypes;
import com.lightning.northstar.config.NorthstarConfigs;
import com.lightning.northstar.advancements.NorthstarAdvancements;
import com.lightning.northstar.advancements.NorthstarTriggers;
import com.lightning.northstar.block.tech.NorthstarPartialModels;
import com.lightning.northstar.block.tech.astronomy_table.AstronomyTableScreen;
import com.lightning.northstar.block.tech.combustion_engine.CombustionEngineBlockEntity;
import com.lightning.northstar.block.tech.electrolysis_machine.ElectrolysisMachineBlockEntity;
import com.lightning.northstar.block.tech.ice_box.IceBoxBlockEntity;
import com.lightning.northstar.block.tech.oxygen_concentrator.OxygenConcentratorBlockEntity;
import com.lightning.northstar.block.tech.oxygen_filler.OxygenFillerBlockEntity;
import com.lightning.northstar.block.tech.oxygen_generator.OxygenGeneratorBlockEntity;
import com.lightning.northstar.block.tech.rocket_station.RocketStationBlockEntity;
import com.lightning.northstar.block.tech.rocket_station.RocketStationScreen;
import com.lightning.northstar.block.tech.telescope.TelescopeScreen;
import com.lightning.northstar.client.renderer.armor.BrokenIronSpaceSuitLayerRenderer;
import com.lightning.northstar.client.renderer.armor.BrokenIronSpaceSuitModelRenderer;
import com.lightning.northstar.client.renderer.armor.IronSpaceSuitLayerRenderer;
import com.lightning.northstar.client.renderer.armor.IronSpaceSuitModelRenderer;
import com.lightning.northstar.client.renderer.armor.MartianSteelSpaceSuitLayerRenderer;
import com.lightning.northstar.client.renderer.armor.MartianSteelSpaceSuitModelRenderer;
import com.lightning.northstar.contraptions.NorthstarContraptionTypes;
import com.lightning.northstar.contraptions.RocketHandler;
import com.lightning.northstar.entity.MarsCobraEntity;
import com.lightning.northstar.entity.MarsMothEntity;
import com.lightning.northstar.entity.MarsToadEntity;
import com.lightning.northstar.entity.MarsWormEntity;
import com.lightning.northstar.entity.MercuryRaptorEntity;
import com.lightning.northstar.entity.MercuryRoachEntity;
import com.lightning.northstar.entity.MercuryTortoiseEntity;
import com.lightning.northstar.entity.MoonEelEntity;
import com.lightning.northstar.entity.MoonLunargradeEntity;
import com.lightning.northstar.entity.MoonSnailEntity;
import com.lightning.northstar.entity.NorthstarEntityTypes;
import com.lightning.northstar.entity.VenusMimicEntity;
import com.lightning.northstar.entity.VenusScorpionEntity;
import com.lightning.northstar.entity.VenusStoneBullEntity;
import com.lightning.northstar.entity.VenusVultureEntity;
import com.lightning.northstar.fluids.NorthstarFluids;
import com.lightning.northstar.item.NorthstarArmorTiers;
import com.lightning.northstar.item.NorthstarEnchantments;
import com.lightning.northstar.item.NorthstarItems;
import com.lightning.northstar.item.NorthstarCreativeModeTab;
import com.lightning.northstar.item.NorthstarPotions;
import com.lightning.northstar.item.NorthstarRecipeTypes;
import com.lightning.northstar.item.armor.BrokenIronSpaceSuitArmorItem;
import com.lightning.northstar.item.armor.IronSpaceSuitArmorItem;
import com.lightning.northstar.item.armor.MartianSteelSpaceSuitArmorItem;
import com.lightning.northstar.particle.NorthstarParticles;
import com.lightning.northstar.sound.NorthstarSounds;
import com.lightning.northstar.world.OxygenStuff;
import com.lightning.northstar.world.TemperatureStuff;
import com.lightning.northstar.world.dimension.NorthstarDimensions;
import com.lightning.northstar.world.dimension.NorthstarPlanets;
import com.lightning.northstar.world.features.NorthstarConfiguredFeatures;
import com.lightning.northstar.world.features.NorthstarFeatures;
import com.lightning.northstar.world.features.trunkplacers.NorthstarTrunkPlacerTypes;
import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper.Palette;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

// GeckoLib 4.7.2 auto-initializes on NeoForge

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Northstar.MOD_ID)
public class Northstar
{
    // Define mod id in a common place for everything to reference
    public static final double GRAV_CONSTANT = 0.08;
    public static final double EARTH_GRAV = 1;
    public static final double MARS_GRAV = 0.37;
    public static final double VENUS_GRAV = 0.89;
    //test
    
    public static final String MOD_ID = "northstar";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
	public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID);
	// NorthstarRegistrate removed - unused and incompatible with NeoForge 1.21.1 Registrate
	

	static {
		REGISTRATE.setTooltipModifierFactory(item -> {
			return new ItemDescription.Modifier(item, new Palette(TooltipHelper.styleFromColor(0x9ba4ae), TooltipHelper.styleFromColor(0x80afd2)))
				.andThen(TooltipModifier.mapNull(KineticStats.create(item)));
		});
	}

    public Northstar(IEventBus modEventBus, ModContainer modContainer)
    {
        // Register config
        modContainer.registerConfig(ModConfig.Type.COMMON, NorthstarConfigs.COMMON_SPEC, "northstar-common.toml");

        // Prevent Registrate from auto-adding items to the SEARCH tab
        // (SEARCH tab already includes all items via displayItemsGenerator,
        // so Registrate adding them again causes IllegalArgumentException duplicates)
        REGISTRATE.defaultCreativeTab((net.minecraft.resources.ResourceKey<net.minecraft.world.item.CreativeModeTab>) null);

        REGISTRATE.registerEventListeners(modEventBus);
        NorthstarCreativeModeTab.register(modEventBus);
        NorthstarItems.register(modEventBus);
        NorthstarArmorTiers.register(modEventBus);
        NorthstarBlocks.register(modEventBus);
        NorthstarPotions.register(modEventBus);
        NorthstarEnchantments.register();
        NorthstarTechBlocks.register();
        NorthstarContraptionTypes.register(modEventBus);
  //      NorthstarTechBlocks.register(modEventBus);
        NorthstarBlockEntityTypes.register(modEventBus);
        NorthstarFeatures.register(modEventBus);
        NorthstarConfiguredFeatures.register(modEventBus);
        NorthstarRecipeTypes.register(modEventBus);
        NorthstarParticles.register(modEventBus);
        NorthstarSounds.register(modEventBus);
        NorthstarMenuTypes.register(modEventBus);
        NorthstarPlanets.register();
        NorthstarDimensions.register();
        NorthstarEntityTypes.register();
        NorthstarEntityTypes.ENTITIES.register(modEventBus);
        NorthstarFluids.register();

        
        NorthstarTrunkPlacerTypes.register(modEventBus);
		NorthstarPartialModels.init();
		
        OxygenStuff.register();
        TemperatureStuff.register();
        
        RocketHandler.register();
        
        // GeckoLib 4.7.2 auto-initializes as a @Mod on NeoForge
        // Register the commonSetup method for modloading
		modEventBus.addListener(NorthstarPackets::registerPackets);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(Northstar::registerCapabilities);
        
		if (FMLEnvironment.dist == Dist.CLIENT) {
			NorthstarClient.onCtorClient(modEventBus, NeoForge.EVENT_BUS);
		}



        // Event handler methods use @EventBusSubscriber inner classes or addListener() above
    }
	// NorthstarPackets.registerPackets now registered as mod event listener
	
	// Advancement system re-enabled for 1.21.1

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        OxygenGeneratorBlockEntity.registerCapabilities(event);
        OxygenFillerBlockEntity.registerCapabilities(event);
        OxygenConcentratorBlockEntity.registerCapabilities(event);
        ElectrolysisMachineBlockEntity.registerCapabilities(event);
        CombustionEngineBlockEntity.registerCapabilities(event);
        RocketStationBlockEntity.registerCapabilities(event);
        IceBoxBlockEntity.registerCapabilities(event);
    }
    
    private void commonSetup(final FMLCommonSetupEvent event)
    {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");
        LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));

    }
	
	private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
		
		
		
        event.register(NorthstarEntityTypes.MARS_WORM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MarsWormEntity::wormSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MARS_TOAD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MarsToadEntity::toadSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MARS_COBRA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MarsCobraEntity::cobraSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MARS_MOTH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MarsMothEntity::mothSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        
        event.register(NorthstarEntityTypes.VENUS_MIMIC.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		VenusMimicEntity::mimicSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.VENUS_SCORPION.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		VenusScorpionEntity::scorpionSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.VENUS_STONE_BULL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		VenusStoneBullEntity::stoneBullSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.VENUS_VULTURE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		VenusVultureEntity::vultureSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        
        event.register(NorthstarEntityTypes.MOON_SNAIL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MoonSnailEntity::snailSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MOON_LUNARGRADE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MoonLunargradeEntity::lunargradeSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MOON_EEL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MoonEelEntity::eelSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        
        event.register(NorthstarEntityTypes.MERCURY_RAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MercuryRaptorEntity::raptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MERCURY_ROACH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MercuryRoachEntity::roachSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NorthstarEntityTypes.MERCURY_TORTOISE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		MercuryTortoiseEntity::tortoiseSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        
        event.register(NorthstarEntityTypes.FROZEN_ZOMBIE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
        		net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            // Some client setup code
            LOGGER.info("HELLO FROM CLIENT SETUP");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
        @SubscribeEvent
        public static void registerMenuScreens(RegisterMenuScreensEvent event) {
            event.register(NorthstarMenuTypes.TELESCOPE_MENU.get(), TelescopeScreen::new);
            event.register(NorthstarMenuTypes.ASTRONOMY_TABLE_MENU.get(), AstronomyTableScreen::new);
            event.register(NorthstarMenuTypes.ROCKET_STATION.get(), RocketStationScreen::new);
        }
    	@SubscribeEvent
    	public static void registerRenderers(final EntityRenderersEvent.AddLayers event) {
    		// GeckoLib 4 armor rendering is now handled via RegisterClientExtensionsEvent in NorthstarClient
    	}
		@SubscribeEvent	
		public static void addEntityRendererLayers(EntityRenderersEvent.AddLayers event) {
			EntityRenderDispatcher dispatcher = Minecraft.getInstance()
					.getEntityRenderDispatcher();
				IronSpaceSuitLayerRenderer.registerOnAll(dispatcher);
				BrokenIronSpaceSuitLayerRenderer.registerOnAll(dispatcher);
				MartianSteelSpaceSuitLayerRenderer.registerOnAll(dispatcher);
		}
    	// TODO: Render types are now set in block model JSONs using "render_type": "minecraft:cutout" or "minecraft:translucent"
    	// All ItemBlockRenderTypes.setRenderLayer() calls have been removed as this API no longer exists in 1.21
    }
	public static ResourceLocation asResource(String path) {
		return ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, path);
	}
}
