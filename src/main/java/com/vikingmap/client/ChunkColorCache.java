package com.vikingmap.client;

import com.vikingmap.map.BlockColorPalette;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Caches per-chunk color tiles (16x16 ABGR ints) so the map never recomputes
 * block colors per-frame. A tile is computed once when first needed and reused.
 * Nearby chunks are force-refreshed for live updates; distant chunks stay cached.
 *
 * All colors stored are ABGR (0xAABBGGRR) — the format NativeImage.setPixelRGBA expects.
 */
public class ChunkColorCache {

    private static final int MAX_TILES = 8192;

    // Global darkening to match the Conquest resource pack's muted/darker textures
    private static final float CONQUEST_DARKEN = 0.78f;

    // LRU cache: evicts least-recently-used chunk tiles when capacity is exceeded
    private static final Map<Long, int[]> CACHE =
        new LinkedHashMap<>(1024, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, int[]> eldest) {
                return size() > MAX_TILES;
            }
        };

    private static final int DEFAULT_TERRAIN_ABGR = toAbgr(0xFF3A6B35);

    /** Returns cached tile, computing it if loaded. null if chunk not loaded. */
    public static int[] getTile(ClientLevel level, int chunkX, int chunkZ) {
        long key = ChunkPos.asLong(chunkX, chunkZ);
        int[] tile = CACHE.get(key);
        if (tile != null) return tile;
        tile = computeTile(level, chunkX, chunkZ);
        if (tile != null) CACHE.put(key, tile);
        return tile;
    }

    /** Forces recompute of a chunk (for live block-change updates near player). */
    public static void refreshTile(ClientLevel level, int chunkX, int chunkZ) {
        int[] tile = computeTile(level, chunkX, chunkZ);
        if (tile != null) CACHE.put(ChunkPos.asLong(chunkX, chunkZ), tile);
    }

    public static void clear() {
        CACHE.clear();
    }

    private static int[] computeTile(ClientLevel level, int chunkX, int chunkZ) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk == null || chunk.isEmpty()) return null;

        // North neighbor for cross-chunk slope shading (no seams at chunk borders)
        LevelChunk north = level.getChunkSource().getChunkNow(chunkX, chunkZ - 1);

        int[] colors = new int[256];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
                int argb = blockColorArgb(level, chunk, north, lx, lz, chunkX, chunkZ, pos);
                colors[lx + lz * 16] = toAbgr(shade(argb, CONQUEST_DARKEN));
            }
        }
        return colors;
    }

    private static int blockColorArgb(ClientLevel level, LevelChunk chunk, LevelChunk north,
                                      int lx, int lz, int chunkX, int chunkZ,
                                      BlockPos.MutableBlockPos pos) {
        int worldX = chunkX * 16 + lx;
        int worldZ = chunkZ * 16 + lz;

        // Scan down from above the heightmap to find the true top block.
        // Client heightmaps can be off in modded worlds, sampling dirt under grass.
        int top = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz);
        int minY = level.getMinBuildHeight();
        int y = Math.min(level.getMaxBuildHeight() - 1, top + 1);
        BlockState state = null;
        for (; y >= minY; y--) {
            pos.set(worldX, y, worldZ);
            BlockState s = chunk.getBlockState(pos);
            if (!s.isAir()) { state = s; break; }
        }
        if (state == null) return 0xFF3A6B35;

        int base = BlockColorPalette.getColor(state);

        // ── Water: shade by depth for realistic ocean/lake gradients ──
        FluidState fluid = state.getFluidState();
        if (!fluid.isEmpty()
                && (fluid.getType() == Fluids.WATER || fluid.getType() == Fluids.FLOWING_WATER)) {
            int depth = 1;
            int yy = y - 1;
            while (yy > level.getMinBuildHeight() && depth < 24) {
                pos.set(worldX, yy, worldZ);
                if (!chunk.getBlockState(pos).getFluidState().isEmpty()) {
                    depth++;
                    yy--;
                } else break;
            }
            float f = 1.0f - Math.min(depth, 16) / 16.0f * 0.55f; // deeper → darker
            return shade(base, f);
        }

        // ── Land: slope shading vs north neighbor for pseudo-3D relief ──
        // Use heightmap for both columns (relative comparison, consistent).
        int myH = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz);
        int ny;
        if (lz > 0) {
            ny = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz - 1);
        } else {
            ny = (north != null) ? north.getHeight(Heightmap.Types.WORLD_SURFACE, lx, 15) : myH;
        }
        float sh = (myH > ny) ? 1.18f : (myH < ny ? 0.76f : 1.0f);
        return (sh == 1.0f) ? base : shade(base, sh);
    }

    private static int shade(int argb, float f) {
        int a = (argb >> 24) & 0xFF;
        int r = Math.min(255, (int) (((argb >> 16) & 0xFF) * f));
        int g = Math.min(255, (int) (((argb >> 8) & 0xFF) * f));
        int b = Math.min(255, (int) ((argb & 0xFF) * f));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** ARGB (0xAARRGGBB) → ABGR (0xAABBGGRR) for NativeImage.setPixelRGBA. */
    public static int toAbgr(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    public static int defaultTerrainAbgr() {
        return DEFAULT_TERRAIN_ABGR;
    }
}
