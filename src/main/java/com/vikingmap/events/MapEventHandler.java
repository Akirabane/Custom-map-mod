package com.vikingmap.events;

import com.vikingmap.map.MapDataHelper;
import com.vikingmap.registration.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MapEventHandler {
    private final Map<UUID, ChunkPos> lastChunkPos = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.level().isClientSide()) return;

        Player player = event.player;
        ItemStack mapStack = getHeldMapStack(player);

        if (mapStack == null) {
            lastChunkPos.remove(player.getUUID());
            return;
        }

        // Assign a UUID to this map if it doesn't have one yet
        MapDataHelper.ensureMapId(mapStack);

        ChunkPos currentChunk = new ChunkPos(player.blockPosition());
        ChunkPos lastChunk = lastChunkPos.get(player.getUUID());

        if (!currentChunk.equals(lastChunk)) {
            lastChunkPos.put(player.getUUID(), currentChunk);
            // Reveal the 5x5 chunks around the player so the fog clears faster
            boolean changed = false;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (MapDataHelper.addExploredChunk(mapStack, currentChunk.x + dx, currentChunk.z + dz)) {
                        changed = true;
                    }
                }
            }
            if (changed) player.getInventory().setChanged();
        }
    }

    private ItemStack getHeldMapStack(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() == ModItems.VIKING_MAP.get()) return main;
        ItemStack off = player.getOffhandItem();
        if (off.getItem() == ModItems.VIKING_MAP.get()) return off;
        return null;
    }
}
