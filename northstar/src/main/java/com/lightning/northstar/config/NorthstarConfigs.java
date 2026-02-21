package com.lightning.northstar.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class NorthstarConfigs {

	public static final Common COMMON;
	public static final ModConfigSpec COMMON_SPEC;

	static {
		Pair<Common, ModConfigSpec> commonPair = new ModConfigSpec.Builder().configure(Common::new);
		COMMON = commonPair.getLeft();
		COMMON_SPEC = commonPair.getRight();
	}

	public static class Common {
		// Oxygen
		public final ModConfigSpec.BooleanValue enableOxygenSystem;
		public final ModConfigSpec.IntValue oxygenSpreadRadius;

		// Temperature
		public final ModConfigSpec.BooleanValue enableTemperatureSystem;

		// Rockets
		public final ModConfigSpec.IntValue rocketFuelConsumption;
		public final ModConfigSpec.DoubleValue rocketMaxSpeed;

		// Mobs
		public final ModConfigSpec.BooleanValue enableAlienMobSpawning;
		public final ModConfigSpec.IntValue marsWormDetectionRange;

		// Weather
		public final ModConfigSpec.BooleanValue enableVenusAcidRainDamage;
		public final ModConfigSpec.DoubleValue acidRainDamage;
		public final ModConfigSpec.BooleanValue enableMarsDustStormPush;

		// Gravity
		public final ModConfigSpec.DoubleValue moonGravityMultiplier;
		public final ModConfigSpec.DoubleValue marsGravityMultiplier;
		public final ModConfigSpec.DoubleValue venusGravityMultiplier;
		public final ModConfigSpec.DoubleValue mercuryGravityMultiplier;

		Common(ModConfigSpec.Builder builder) {
			builder.comment("Northstar Configuration").push("general");

			builder.comment("Oxygen Settings").push("oxygen");
			enableOxygenSystem = builder
					.comment("Enable the oxygen system on other planets")
					.define("enableOxygenSystem", true);
			oxygenSpreadRadius = builder
					.comment("Max radius for oxygen spreading from oxygen sources")
					.defineInRange("oxygenSpreadRadius", 32, 4, 128);
			builder.pop();

			builder.comment("Temperature Settings").push("temperature");
			enableTemperatureSystem = builder
					.comment("Enable the temperature system on other planets")
					.define("enableTemperatureSystem", true);
			builder.pop();

			builder.comment("Rocket Settings").push("rockets");
			rocketFuelConsumption = builder
					.comment("Fuel consumption rate for rockets (ticks between fuel use)")
					.defineInRange("rocketFuelConsumption", 10, 1, 100);
			rocketMaxSpeed = builder
					.comment("Maximum speed multiplier for rockets")
					.defineInRange("rocketMaxSpeed", 1.0, 0.1, 5.0);
			builder.pop();

			builder.comment("Mob Settings").push("mobs");
			enableAlienMobSpawning = builder
					.comment("Enable spawning of alien mobs on other planets")
					.define("enableAlienMobSpawning", true);
			marsWormDetectionRange = builder
					.comment("Range (in blocks) at which Mars Worms can detect vibrations")
					.defineInRange("marsWormDetectionRange", 16, 4, 48);
			builder.pop();

			builder.comment("Weather Settings").push("weather");
			enableVenusAcidRainDamage = builder
					.comment("Enable acid rain damage on Venus")
					.define("enableVenusAcidRainDamage", true);
			acidRainDamage = builder
					.comment("Damage per second from Venus acid rain")
					.defineInRange("acidRainDamage", 1.0, 0.0, 10.0);
			enableMarsDustStormPush = builder
					.comment("Enable dust storm push effect on Mars")
					.define("enableMarsDustStormPush", true);
			builder.pop();

			builder.comment("Gravity Settings").push("gravity");
			moonGravityMultiplier = builder
					.comment("Gravity multiplier on the Moon (Earth = 1.0)")
					.defineInRange("moonGravityMultiplier", 0.16, 0.01, 2.0);
			marsGravityMultiplier = builder
					.comment("Gravity multiplier on Mars (Earth = 1.0)")
					.defineInRange("marsGravityMultiplier", 0.37, 0.01, 2.0);
			venusGravityMultiplier = builder
					.comment("Gravity multiplier on Venus (Earth = 1.0)")
					.defineInRange("venusGravityMultiplier", 0.89, 0.01, 2.0);
			mercuryGravityMultiplier = builder
					.comment("Gravity multiplier on Mercury (Earth = 1.0)")
					.defineInRange("mercuryGravityMultiplier", 0.38, 0.01, 2.0);
			builder.pop();

			builder.pop(); // general
		}
	}
}
