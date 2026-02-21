package com.lightning.northstar.item.enchantments;

import com.lightning.northstar.Northstar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Frostbite enchantment - now data-driven in MC 1.21.1.
 * Define the enchantment in data/northstar/enchantment/frostbite.json
 */
public class FrostbiteEnchantment {
    public static final ResourceKey<Enchantment> FROSTBITE_KEY = ResourceKey.create(
        Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "frostbite"));
}
