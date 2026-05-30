package com.vikingmap.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.vikingmap.map.MapDataHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

public class MapScreen extends Screen {

    private final ItemStack mapStack;

    // Frozen world anchor captured when the screen opens — the map does NOT follow
    // the player while open, so markers/terrain never slide with leftover momentum.
    private double anchorX = Double.NaN;
    private double anchorZ = Double.NaN;

    private double panX = 0;
    private double panZ = 0;
    private float zoom = 2.0f;
    private static final float MIN_ZOOM = 0.25f;
    private static final float MAX_ZOOM = 16.0f;

    private boolean dragging = false;
    private double lastMouseX, lastMouseY;

    // Per-instance texture (rebuilt when view changes)
    private DynamicTexture mapTexture;
    private ResourceLocation mapTextureRL;
    private int textureW, textureH;

    private double lastBuildPanX = Double.NaN;
    private double lastBuildPanZ = Double.NaN;
    private float  lastBuildZoom = Float.NaN;

    // ABGR (fed into NativeImage.setPixelRGBA)
    private static final int FOG_ABGR              = ChunkColorCache.toAbgr(0xFF0D0A07);
    private static final int EXPLORED_UNLOADED_ABGR = ChunkColorCache.toAbgr(0xFF3D3020);
    // ARGB (GuiGraphics.fill)
    private static final int BG_ARGB               = 0xEE1A1208;
    private static final int MARKER_ARGB           = 0xFFFF3333;
    private static final int PLAYER_ARGB           = 0xFF3399FF;
    private static final int COORDS_ARGB           = 0xFFD4C88A;

    public MapScreen(ItemStack mapStack) {
        super(Component.translatable("screen.vikingmap.map"));
        this.mapStack = mapStack;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        // Freeze the anchor on first render (map stays put while open)
        if (Double.isNaN(anchorX)) {
            anchorX = mc.player.getX();
            anchorZ = mc.player.getZ();
        }

        guiGraphics.fill(0, 0, width, height, BG_ARGB);

        rebuildIfNeeded(mc);

        if (mapTextureRL != null) {
            guiGraphics.blit(mapTextureRL, 0, 0, 0, 0, width, height, textureW, textureH);
        }

        renderMarkers(guiGraphics, mc.player);
        renderPlayerDot(guiGraphics, mc.player);
        renderCoordinates(guiGraphics, mc.player, mouseX, mouseY);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void rebuildIfNeeded(Minecraft mc) {
        if (panX == lastBuildPanX && panZ == lastBuildPanZ && zoom == lastBuildZoom
                && mapTexture != null && textureW == width && textureH == height) {
            return;
        }

        LocalPlayer player = mc.player;
        ClientLevel level  = mc.level;
        if (player == null || level == null) return;

        Set<String> explored = MapDataHelper.getExploredChunks(mapStack);
        double centerWorldX = anchorX + panX;
        double centerWorldZ = anchorZ + panZ;

        NativeImage image = new NativeImage(width, height, false);

        // Iterate column-major and cache the last chunk tile: adjacent pixels share
        // a chunk, so we avoid a hashmap lookup per pixel (huge win on big screens).
        for (int px = 0; px < width; px++) {
            int worldX = (int) Math.floor(centerWorldX + (px - width / 2.0) / zoom);
            int chunkX = worldX >> 4;
            int localX = worldX & 15;

            int lastChunkZ = Integer.MIN_VALUE;
            boolean lastExplored = false;
            int[] lastTile = null;

            for (int py = 0; py < height; py++) {
                int worldZ = (int) Math.floor(centerWorldZ + (py - height / 2.0) / zoom);
                int chunkZ = worldZ >> 4;

                if (chunkZ != lastChunkZ) {
                    lastChunkZ = chunkZ;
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
                image.setPixelRGBA(px, py, color);
            }
        }

        if (mapTexture == null || textureW != width || textureH != height) {
            if (mapTexture != null) mapTexture.close();
            mapTexture = new DynamicTexture(image);
            mapTextureRL = mc.getTextureManager().register("vikingmap_bigmap", mapTexture);
            textureW = width;
            textureH = height;
        } else {
            mapTexture.setPixels(image);
            mapTexture.upload();
        }

        lastBuildPanX = panX;
        lastBuildPanZ = panZ;
        lastBuildZoom = zoom;
    }

    private void renderMarkers(GuiGraphics guiGraphics, LocalPlayer player) {
        double cx = anchorX + panX;
        double cz = anchorZ + panZ;
        for (VikingMapClientData.MapMarker marker : VikingMapClientData.markers) {
            int sx = worldToScreenX(marker.worldX, cx);
            int sy = worldToScreenZ(marker.worldZ, cz);
            if (sx >= 4 && sx < width - 4 && sy >= 4 && sy < height - 4) {
                guiGraphics.fill(sx - 3, sy - 3, sx + 4, sy + 4, MARKER_ARGB);
                guiGraphics.fill(sx - 1, sy - 1, sx + 2, sy + 2, 0xFFFFAAAA);
            }
        }
    }

    private void renderPlayerDot(GuiGraphics guiGraphics, LocalPlayer player) {
        // Centered on the frozen anchor; the dot itself uses the live player position
        // so it moves over the static map instead of dragging the map with it.
        double cx = anchorX + panX;
        double cz = anchorZ + panZ;
        int sx = worldToScreenX((int) player.getX(), cx);
        int sy = worldToScreenZ((int) player.getZ(), cz);
        guiGraphics.fill(sx - 3, sy - 3, sx + 4, sy + 4, 0xFFFFFFFF);
        guiGraphics.fill(sx - 2, sy - 2, sx + 3, sy + 3, PLAYER_ARGB);
    }

    private void renderCoordinates(GuiGraphics guiGraphics, LocalPlayer player, int mouseX, int mouseY) {
        double cx = anchorX + panX;
        double cz = anchorZ + panZ;
        int wx = screenToWorldX(mouseX, cx);
        int wz = screenToWorldZ(mouseY, cz);

        guiGraphics.drawString(font, "X: " + wx + "  Z: " + wz,
            6, height - 14, COORDS_ARGB, true);
        guiGraphics.drawString(font, "Pos: " + (int)player.getX() + " / " + (int)player.getZ(),
            6, height - 26, COORDS_ARGB, true);

        String zoomLabel = "Zoom: " + String.format("%.1f", zoom) + "x";
        guiGraphics.drawString(font, zoomLabel,
            width - font.width(zoomLabel) - 6, height - 14, COORDS_ARGB, true);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * (delta > 0 ? 1.25f : 0.8f)));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { dragging = true; lastMouseX = mouseX; lastMouseY = mouseY; return true; }
        if (button == 1) { handleMarkerClick(mouseX, mouseY); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) { dragging = false; return true; }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) { panX -= dragX / zoom; panZ -= dragY / zoom; return true; }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void onClose() {
        if (mapTexture != null) { mapTexture.close(); mapTexture = null; }
        super.onClose();
    }

    private void handleMarkerClick(double mouseX, double mouseY) {
        double cx = anchorX + panX;
        double cz = anchorZ + panZ;
        int worldX = screenToWorldX((int) mouseX, cx);
        int worldZ = screenToWorldZ((int) mouseY, cz);
        int chunkX = worldX >> 4;
        int chunkZ = worldZ >> 4;
        boolean removed = VikingMapClientData.markers.removeIf(
            m -> (m.worldX >> 4) == chunkX && (m.worldZ >> 4) == chunkZ);
        if (!removed) VikingMapClientData.markers.add(new VikingMapClientData.MapMarker(worldX, worldZ));
        VikingMapClientData.needsRebuild = true;
    }

    private int worldToScreenX(double worldX, double centerWorldX) {
        return (int) (width  / 2.0 + (worldX - centerWorldX) * zoom);
    }

    private int worldToScreenZ(double worldZ, double centerWorldZ) {
        return (int) (height / 2.0 + (worldZ - centerWorldZ) * zoom);
    }

    private int screenToWorldX(int screenX, double centerWorldX) {
        return (int) Math.floor(centerWorldX + (screenX - width  / 2.0) / zoom);
    }

    private int screenToWorldZ(int screenZ, double centerWorldZ) {
        return (int) Math.floor(centerWorldZ + (screenZ - height / 2.0) / zoom);
    }
}
