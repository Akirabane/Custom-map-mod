package com.vikingmap.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * Client-only entry point for opening the map screen. Isolated in its own class so a
 * dedicated server never classloads MapScreen (and thus never touches client-only
 * {@code net.minecraft.client.gui.screens.Screen}).
 */
public final class ClientScreenHooks {
    private ClientScreenHooks() {}

    public static void openMapScreen(ItemStack stack) {
        Minecraft.getInstance().setScreen(new MapScreen(stack));
    }
}
