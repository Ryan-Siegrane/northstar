package com.lightning.northstar.item;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.block.NorthstarBlocks;
import com.tterrag.registrate.util.entry.RegistryEntry;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NorthstarCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = 
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Northstar.MOD_ID);
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NORTHSTAR_TAB = TABS.register("northstartab",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstartab"))
            .icon(() -> new ItemStack(NorthstarItems.MARTIAN_STEEL.get()))
            .build());
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NORTHSTAR_BLOCKS = TABS.register("northstarblocks",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstarblocks"))
            .icon(() -> new ItemStack(NorthstarBlocks.MARTIAN_STEEL_BLOCK.get()))
            .build());
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NORTHSTAR_TECH = TABS.register("northstartech",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Northstar.MOD_ID + ".northstartech"))
            .icon(() -> new ItemStack(NorthstarBlocks.TELESCOPE.get()))
            .build());
    
    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
        eventBus.addListener(NorthstarCreativeModeTab::buildContents);
    }
    
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        // Items tab
        if (event.getTabKey() == NORTHSTAR_TAB.getKey()) {
            for (var entry : NorthstarItems.ITEMS.getEntries()) {
                Item item = entry.get();
                // Skip BlockItems (they go in the blocks tab) and spawn eggs
                if (item instanceof net.minecraft.world.item.BlockItem) continue;
                event.accept(item);
            }
        }
        // Blocks tab
        if (event.getTabKey() == NORTHSTAR_BLOCKS.getKey()) {
            for (var entry : NorthstarBlocks.BLOCKS.getEntries()) {
                // Add the block's item form
                Item blockItem = entry.get().asItem();
                if (blockItem != net.minecraft.world.item.Items.AIR) {
                    event.accept(blockItem);
                }
            }
        }
        // Tech tab - add all Registrate items (tech blocks, telescope, star map, etc.)
        if (event.getTabKey() == NORTHSTAR_TECH.getKey()) {
            for (RegistryEntry<Item, ? extends Item> entry : Northstar.REGISTRATE.getAll(Registries.ITEM)) {
                try {
                    event.accept(entry.get());
                } catch (IllegalArgumentException e) {
                    // Skip duplicates - item was already added by another handler
                }
            }
        }
    }
}
