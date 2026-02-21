package com.lightning.northstar.item;

import com.lightning.northstar.item.enchantments.FrostbiteEnchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Enchantments are now data-driven in MC 1.21.1.
 * Define enchantments in data/northstar/enchantment/*.json
 */
public class NorthstarEnchantments {
    
    public static final ResourceKey<Enchantment> FROSTBITE = FrostbiteEnchantment.FROSTBITE_KEY;

    public static void register() {
        // Enchantments are data-driven in 1.21.1 - no code registration needed
    }
}
