package com.lightning.northstar.item;

import com.lightning.northstar.util.NbtCompat;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StarMapItem extends Item {

	public StarMapItem(Properties pProperties) {
		super(pProperties);
	}

	public void fillItemCategory(NonNullList<ItemStack> pItems) {
			ItemStack earth = new ItemStack(NorthstarItems.STAR_MAP.get());
			earth.set(DataComponents.CUSTOM_NAME, Component.translatable("item.northstar.star_map" + "_" + "earth").setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
	        CompoundTag earthTag = NbtCompat.getOrCreateTagElement(earth, "Planet");
	        earthTag.putString("name", "earth");
	        NbtCompat.setTagElement(earth, "Planet", earthTag);
	        pItems.add(earth);
			ItemStack moon = new ItemStack(NorthstarItems.STAR_MAP.get());
			moon.set(DataComponents.CUSTOM_NAME, Component.translatable("item.northstar.star_map" + "_" + "moon").setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
	        CompoundTag moonTag = NbtCompat.getOrCreateTagElement(moon, "Planet");
	        moonTag.putString("name", "moon");
	        NbtCompat.setTagElement(moon, "Planet", moonTag);
	        pItems.add(moon);
			ItemStack mars = new ItemStack(NorthstarItems.STAR_MAP.get());
			mars.set(DataComponents.CUSTOM_NAME, Component.translatable("item.northstar.star_map" + "_" + "mars").setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
	        CompoundTag marsTag = NbtCompat.getOrCreateTagElement(mars, "Planet");
	        marsTag.putString("name", "mars");
	        NbtCompat.setTagElement(mars, "Planet", marsTag);
	        pItems.add(mars);
			ItemStack mercury = new ItemStack(NorthstarItems.STAR_MAP.get());
			mercury.set(DataComponents.CUSTOM_NAME, Component.translatable("item.northstar.star_map" + "_" + "mercury").setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
	        CompoundTag mercuryTag = NbtCompat.getOrCreateTagElement(mercury, "Planet");
	        mercuryTag.putString("name", "mercury");
	        NbtCompat.setTagElement(mercury, "Planet", mercuryTag);
	        pItems.add(mercury);
			ItemStack venus = new ItemStack(NorthstarItems.STAR_MAP.get());
			venus.set(DataComponents.CUSTOM_NAME, Component.translatable("item.northstar.star_map" + "_" + "venus").setStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withItalic(false)));
	        CompoundTag venusTag = NbtCompat.getOrCreateTagElement(venus, "Planet");
	        venusTag.putString("name", "venus");
	        NbtCompat.setTagElement(venus, "Planet", venusTag);
	        pItems.add(venus);
    }
}
