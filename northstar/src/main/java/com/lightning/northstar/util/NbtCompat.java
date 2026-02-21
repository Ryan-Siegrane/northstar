package com.lightning.northstar.util;

import javax.annotation.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Compatibility layer for ItemStack NBT access, bridging old getTagElement/getOrCreateTagElement
 * patterns to the 1.21.1 DataComponents API.
 */
public class NbtCompat {

    @Nullable
    public static CompoundTag getTagElement(ItemStack stack, String key) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = cd.copyTag();
        return root.contains(key) ? root.getCompound(key) : null;
    }

    public static CompoundTag getOrCreateTagElement(ItemStack stack, String key) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = cd.copyTag();
        return root.contains(key) ? root.getCompound(key) : new CompoundTag();
    }

    /**
     * Write a sub-tag back to the item's CustomData
     */
    public static void setTagElement(ItemStack stack, String key, CompoundTag value) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag root = cd.copyTag();
        root.put(key, value);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
    }

    @Nullable
    public static CompoundTag getTag(ItemStack stack) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        CompoundTag tag = cd.copyTag();
        return tag.isEmpty() ? null : tag;
    }

    public static CompoundTag getOrCreateTag(ItemStack stack) {
        CustomData cd = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return cd.copyTag();
    }

    public static boolean hasTag(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static void setTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
