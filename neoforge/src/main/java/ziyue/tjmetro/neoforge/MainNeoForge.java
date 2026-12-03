package ziyue.tjmetro.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import ziyue.tjmetro.mod.Reference;
import ziyue.tjmetro.mod.Registry;
import ziyue.tjmetro.mod.TianjinMetro;

@Mod(Reference.MOD_ID)
public final class MainNeoForge
{
    public MainNeoForge(IEventBus modEventBus) {
        Registry.register(modEventBus);
        TianjinMetro.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MainNeoForgeClient.init(modEventBus);
        }
    }
}
