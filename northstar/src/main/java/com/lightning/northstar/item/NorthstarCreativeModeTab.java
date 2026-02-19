package com.lightning.northstar.item;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.block.NorthstarBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NorthstarCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = 
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Northstar.MOD_ID);
    
    public static final Supplier<CreativeModeTab> NORTHSTAR_TAB = TABS.register("northstartab",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstartab"))
            .icon(() -> new ItemStack(NorthstarItems.MARTIAN_STEEL.get()))
            .build());
    
    public static final Supplier<CreativeModeTab> NORTHSTAR_BLOCKS = TABS.register("northstarblocks",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstarblocks"))
            .icon(() -> new ItemStack(NorthstarBlocks.MARTIAN_STEEL_BLOCK.get()))
            .build());
    
    public static final Supplier<CreativeModeTab> NORTHSTAR_TECH = TABS.register("northstartech",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstartech"))
            .icon(() -> new ItemStack(NorthstarBlocks.TELESCOPE.get()))
            .build());
    
    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
