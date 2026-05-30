package com.vikingmap;

import com.vikingmap.client.ClientSetup;
import com.vikingmap.events.MapEventHandler;
import com.vikingmap.registration.ModItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VikingMapMod.MOD_ID)
public class VikingMapMod {
    public static final String MOD_ID = "vikingmap";

    public VikingMapMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        MinecraftForge.EVENT_BUS.register(new MapEventHandler());
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.register(modEventBus));
    }
}
