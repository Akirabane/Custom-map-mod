package com.vikingmap.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

public class ClientSetup {

    public static void register(IEventBus modEventBus) {
        // No HUD overlay anymore — the map only renders in hand.
        MinecraftForge.EVENT_BUS.register(new HandMapRenderer());
    }
}
