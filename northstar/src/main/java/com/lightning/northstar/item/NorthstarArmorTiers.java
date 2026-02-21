package com.lightning.northstar.item;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

import com.lightning.northstar.Northstar;

import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NorthstarArmorTiers {
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = 
        DeferredRegister.create(Registries.ARMOR_MATERIAL, Northstar.MOD_ID);

    public static final Holder<ArmorMaterial> MARTIAN_STEEL_ARMOR = ARMOR_MATERIALS.register("martian_steel_armor",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 3);
                map.put(ArmorItem.Type.LEGGINGS, 6);
                map.put(ArmorItem.Type.CHESTPLATE, 8);
                map.put(ArmorItem.Type.HELMET, 3);
                map.put(ArmorItem.Type.BODY, 8);
            }),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(NorthstarItems.MARTIAN_STEEL.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "martian_steel_armor"))),
            2.5f,
            0.05f
        ));

    public static final Holder<ArmorMaterial> IRON_SPACE_SUIT = ARMOR_MATERIALS.register("iron_space_suit",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 2);
                map.put(ArmorItem.Type.LEGGINGS, 5);
                map.put(ArmorItem.Type.CHESTPLATE, 7);
                map.put(ArmorItem.Type.HELMET, 2);
                map.put(ArmorItem.Type.BODY, 7);
            }),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(Items.IRON_INGOT),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "iron_space_suit"))),
            0.5f,
            0f
        ));

    public static final Holder<ArmorMaterial> MARTIAN_STEEL_SPACE_SUIT = ARMOR_MATERIALS.register("martian_steel_space_suit",
        () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 3);
                map.put(ArmorItem.Type.LEGGINGS, 6);
                map.put(ArmorItem.Type.CHESTPLATE, 8);
                map.put(ArmorItem.Type.HELMET, 3);
                map.put(ArmorItem.Type.BODY, 8);
            }),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            () -> Ingredient.of(NorthstarItems.MARTIAN_STEEL.get()),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Northstar.MOD_ID, "martian_steel_space_suit"))),
            2.5f,
            0.05f
        ));

    public static void register(IEventBus modEventBus) {
        ARMOR_MATERIALS.register(modEventBus);
    }
}
