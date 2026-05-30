package com.vikingmap.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.vikingmap.map.MapDataHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Builds and keeps the minimap DynamicTexture up to date. No longer drawn as a HUD
 * overlay — the texture is consumed by the in-hand map renderer. Call updateTexture
 * every frame while the map is held so it stays fresh (and never blinks out).
 */
public class MinimapRenderer {
    static final int TEXTURE_SIZE = 102;

    private static final int FOG_ABGR              = ChunkColorCache.toAbgr(0xFF0D0A07);
    private static final int EXPLORED_UNLOADED_ABGR = ChunkColorCache.toAbgr(0xFF3D3020);

    private static int lastPlayerX = Integer.MIN_VALUE;
    private static int lastPlayerZ = Integer.MIN_VALUE;
    private static int lastChunkX  = Integer.MIN_VALUE;
    private static int lastChunkZ  = Integer.MIN_VALUE;
    private static long lastTileRefreshTick = 0L;

    public static void updateTexture(Minecraft mc, LocalPlayer player, ItemStack mapStack) {
        if (mc.level == null) return;

        int playerX = (int) Math.floor(player.getX());
        int playerZ = (int) Math.floor(player.getZ());
        long tick = mc.level.getGameTime();

        // Expensive tile recompute only on chunk change or periodically (live edits).
        int pcx = playerX >> 4, pcz = playerZ >> 4;
        boolean chunkChanged = pcx != lastChunkX || pcz != lastChunkZ;
        if (chunkChanged) {
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    ChunkColorCache.refreshTile(mc.level, pcx + dx, pcz + dz);
            lastChunkX = pcx;
            lastChunkZ = pcz;
        } else if (tick - lastTileRefreshTick >= 40) {
            ChunkColorCache.refreshTile(mc.level, pcx, pcz);
            lastTileRefreshTick = tick;
        }

        // Cheap texture assembly (reads cached tiles) when the view shifts.
        boolean moved = playerX != lastPlayerX || playerZ != lastPlayerZ;
        boolean tickRefresh = tick - VikingMapClientData.lastRebuildTick >= 10;
        if (VikingMapClientData.minimapTexture == null || moved || tickRefresh
                || VikingMapClientData.needsRebuild) {
            rebuildTexture(mc, player, mapStack, playerX, playerZ);
            lastPlayerX = playerX;
            lastPlayerZ = playerZ;
            VikingMapClientData.lastRebuildTick = tick;
            VikingMapClientData.needsRebuild = false;
        }
    }

    private static void rebuildTexture(Minecraft mc, LocalPlayer player, ItemStack mapStack,
                                       int playerX, int playerZ) {
        ClientLevel level = mc.level;
        if (level == null) return;

        NativeImage image = new NativeImage(TEXTURE_SIZE, TEXTURE_SIZE, false);
        Set<String> explored = MapDataHelper.getExploredChunks(mapStack);
        int half = TEXTURE_SIZE / 2;

        // Column-major with a per-column chunk cache: adjacent rows share a chunk.
        for (int px = 0; px < TEXTURE_SIZE; px++) {
            int worldX = playerX - half + px;
            int chunkX = worldX >> 4;
            int localX = worldX & 15;

            int lastCZ = Integer.MIN_VALUE;
            boolean lastExplored = false;
            int[] lastTile = null;

            for (int pz = 0; pz < TEXTURE_SIZE; pz++) {
                int worldZ = playerZ - half + pz;
                int chunkZ = worldZ >> 4;

                if (chunkZ != lastCZ) {
                    lastCZ = chunkZ;
                    lastExplored = explored.contains(chunkX + "," + chunkZ);
                    lastTile = lastExplored ? ChunkColorCache.getTile(level, chunkX, chunkZ) : null;
                }

                int color;
                if (lastExplored) {
                    color = (lastTile != null)
                        ? lastTile[localX + (worldZ & 15) * 16]
                        : EXPLORED_UNLOADED_ABGR;
                } else {
                    color = FOG_ABGR;
                }
                image.setPixelRGBA(px, pz, color);
            }
        }

        if (VikingMapClientData.minimapTexture == null) {
            VikingMapClientData.minimapTexture = new DynamicTexture(image);
            VikingMapClientData.minimapTextureLocation = mc.getTextureManager()
                .register("vikingmap_minimap", VikingMapClientData.minimapTexture);
        } else {
            VikingMapClientData.minimapTexture.setPixels(image);
            VikingMapClientData.minimapTexture.upload();
        }
    }
}
