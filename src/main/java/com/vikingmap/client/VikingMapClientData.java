package com.vikingmap.client;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class VikingMapClientData {
    public static DynamicTexture minimapTexture;
    public static ResourceLocation minimapTextureLocation;
    public static boolean needsRebuild = true;
    public static long lastRebuildTick = -1L;

    // Ephemeral markers — cleared when map leaves hand
    public static final List<MapMarker> markers = new ArrayList<>();
    public static String currentMapId = null;

    public static void clearMarkers() {
        markers.clear();
        currentMapId = null;
        needsRebuild = true;
    }

    public static void checkMapChanged(String newMapId) {
        if (!newMapId.equals(currentMapId)) {
            currentMapId = newMapId;
            markers.clear();
            needsRebuild = true;
        }
    }

    public static class MapMarker {
        public final int worldX;
        public final int worldZ;

        public MapMarker(int worldX, int worldZ) {
            this.worldX = worldX;
            this.worldZ = worldZ;
        }
    }
}
