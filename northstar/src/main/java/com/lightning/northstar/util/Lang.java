package com.lightning.northstar.util;

import com.lightning.northstar.Northstar;

import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public final class Lang {
    private Lang() {
    }

    public static String asId(String input) {
        return net.createmod.catnip.lang.Lang.asId(input);
    }

    public static LangBuilder builder() {
        return new LangBuilder(Northstar.MOD_ID);
    }

    public static LangBuilder translate(String key, Object... args) {
        return builder().translate(key, args);
    }

    public static MutableComponent translateDirect(String key, Object... args) {
        Object[] resolved = LangBuilder.resolveBuilders(args);
        return Component.translatable(Northstar.MOD_ID + "." + key, resolved);
    }

    public static LangBuilder text(String text) {
        return builder().text(text);
    }

    public static LangBuilder number(double value) {
        return builder().text(String.valueOf(value));
    }

    public static LangBuilder itemName(ItemStack stack) {
        return builder().add(stack.getHoverName().copy());
    }

    public static LangBuilder fluidName(FluidStack stack) {
        return builder().add(stack.getHoverName().copy());
    }
}
