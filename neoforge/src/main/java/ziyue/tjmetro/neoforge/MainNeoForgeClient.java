package ziyue.tjmetro.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import ziyue.tjmetro.mapping.ModLoaderHelper;
import ziyue.tjmetro.mod.RegistryClient;
import ziyue.tjmetro.mod.TianjinMetroClient;
import ziyue.tjmetro.mod.client.Filters;
import ziyue.tjmetro.mod.config.ConfigClient;

public class MainNeoForgeClient
{
    private static boolean filtersInitialized;

    public static void init(IEventBus modEventBus) {
        TianjinMetroClient.init();
        registerConfigMenu();
        registerClientEvents(modEventBus);
        if (ModLoaderHelper.hasFilters()) {
            NeoForge.EVENT_BUS.addListener(MainNeoForgeClient::afterScreenInit);
        }
    }

    private static void afterScreenInit(ScreenEvent.Init.Post event) {
        if (!filtersInitialized) {
            Filters.init();
            filtersInitialized = true;
        }
    }

    private static void registerConfigMenu() {
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class,
                () -> (container, parent) -> ConfigClient.getConfigScreen(parent));
    }

    private static void registerClientEvents(IEventBus modEventBus) {
        modEventBus.addListener(RegistryClient::flushItemColors);
        modEventBus.addListener(RegistryClient::flushEntityRenderers);
    }
}