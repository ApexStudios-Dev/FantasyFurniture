package dev.apexstudios.fantasyfurniture.client;

import dev.apexstudios.apexcore.api.menu.SimpleMenu;
import dev.apexstudios.apexcore.api.menu.SimpleMenuScreen;
import dev.apexstudios.fantasyfurniture.common.FantasyFurniture;
import dev.apexstudios.fantasyfurniture.common.FurnitureMenus;
import dev.apexstudios.fantasyfurniture.common.station.FurnitureStationClientSetup;
import dev.apexstudios.fantasyfurniture.common.station.FurnitureStationMenu;
import dev.apexstudios.fantasyfurniture.common.station.FurnitureStationScreen;
import dev.apexstudios.fantasyfurniture.common.station.FurnitureStationSetup;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = FantasyFurniture.ID, dist = Dist.CLIENT)
public final class FantasyFurnitureClient {
    public FantasyFurnitureClient(IEventBus modBus) {
        var menuScreens = DeferredRegister.create(ClientRegistries.MENU_SCREEN, FantasyFurniture.ID);
        menuScreens.<MenuScreens.ScreenConstructor<SimpleMenu, SimpleMenuScreen>>register(FurnitureMenus.INVENTORY.getId().getPath(), () -> SimpleMenuScreen::new);
        menuScreens.<MenuScreens.ScreenConstructor<FurnitureStationMenu, FurnitureStationScreen>>register(FurnitureStationSetup.MENU.getId().getPath(), () -> FurnitureStationScreen::new);
        menuScreens.register(modBus);

        FurnitureStationClientSetup.register();
    }
}
