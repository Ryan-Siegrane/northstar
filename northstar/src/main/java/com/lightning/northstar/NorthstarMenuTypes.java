package com.lightning.northstar;

import com.lightning.northstar.block.tech.astronomy_table.AstronomyTableMenu;
import com.lightning.northstar.block.tech.rocket_station.RocketStationMenu;
import com.lightning.northstar.block.tech.telescope.TelescopeMenu;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;

public class NorthstarMenuTypes {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Northstar.MOD_ID);

   public static final Supplier<MenuType<TelescopeMenu>> TELESCOPE_MENU =
            registerMenuType(TelescopeMenu::new, "telescope_menu");
   public static final Supplier<MenuType<AstronomyTableMenu>> ASTRONOMY_TABLE_MENU =
           registerMenuType(AstronomyTableMenu::new, "astronomy_table_menu");
   public static final Supplier<MenuType<RocketStationMenu>> ROCKET_STATION =
           registerMenuType(RocketStationMenu::new, "rocket_station");


    private static <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenuType(IContainerFactory<T> factory,
                                                                                                  String name) {
        return MENUS.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
