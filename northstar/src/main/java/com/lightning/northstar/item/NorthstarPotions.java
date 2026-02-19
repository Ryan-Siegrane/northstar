package com.lightning.northstar.item;

import com.lightning.northstar.Northstar;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;

public class NorthstarPotions {
	public static final DeferredRegister<Potion> POTIONS = DeferredRegister.create(Registries.POTION, Northstar.MOD_ID);
	
	public static final Supplier<Potion> ENHANCED_STRENGTH = POTIONS.register("enhanced_strength", () -> new Potion("strength", new MobEffectInstance(MobEffects.DAMAGE_BOOST, 900, 2)));
	public static final Supplier<Potion> ENHANCED_HEALING = POTIONS.register("enhanced_healing", () -> new Potion("healing", new MobEffectInstance(MobEffects.HEAL, 1, 2)));
	public static final Supplier<Potion> ENHANCED_REGENERATION = POTIONS.register("enhanced_regeneration", () -> new Potion("regeneration", new MobEffectInstance(MobEffects.REGENERATION, 225, 2)));
	
	public static void register(IEventBus eventBus)
	{POTIONS.register(eventBus);}

	public static void register() {}
}
