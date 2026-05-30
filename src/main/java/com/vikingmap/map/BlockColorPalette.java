package com.vikingmap.map;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

import java.util.HashMap;
import java.util.Map;

public class BlockColorPalette {

    // ARGB colors (0xAARRGGBB) — visually intuitive, matches what you see looking down
    private static final Map<Block, Integer> COLORS = new HashMap<>();

    static {
        // ── Végétation verte ──────────────────────────────────────────────
        put(0xFF52A028, Blocks.GRASS_BLOCK);
        put(0xFF4E9424, Blocks.GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
        put(0xFF3D8020, Blocks.OAK_LEAVES, Blocks.BIRCH_LEAVES, Blocks.JUNGLE_LEAVES,
                        Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES, Blocks.SPRUCE_LEAVES,
                        Blocks.MANGROVE_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES,
                        Blocks.CHERRY_LEAVES);
        put(0xFF2E6E18, Blocks.SPRUCE_LEAVES);
        put(0xFF6E9A3A, Blocks.MOSS_BLOCK, Blocks.MOSS_CARPET);
        put(0xFF487830, Blocks.VINE);
        put(0xFF64A844, Blocks.SEAGRASS, Blocks.TALL_SEAGRASS);
        put(0xFF3A6E28, Blocks.LILY_PAD);
        put(0xFF8A9A28, Blocks.DRIED_KELP_BLOCK);

        // ── Fleurs / plantes (couleur générique parchmin vert clair) ────────
        put(0xFF70B040, Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID,
                        Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.RED_TULIP,
                        Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP,
                        Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY,
                        Blocks.SUNFLOWER, Blocks.LILAC, Blocks.ROSE_BUSH, Blocks.PEONY,
                        Blocks.PITCHER_PLANT, Blocks.TORCHFLOWER);

        // ── Terre / sol ───────────────────────────────────────────────────
        put(0xFF7A5030, Blocks.DIRT, Blocks.COARSE_DIRT);
        put(0xFF6A3C20, Blocks.PODZOL);
        put(0xFF6E503A, Blocks.ROOTED_DIRT);
        put(0xFF5A3818, Blocks.MUD);
        put(0xFF6A5A4A, Blocks.MUDDY_MANGROVE_ROOTS);
        put(0xFF8B7A5A, Blocks.FARMLAND);
        put(0xFF846240, Blocks.SOUL_SAND, Blocks.SOUL_SOIL);
        put(0xFF787060, Blocks.GRAVEL);
        put(0xFF9AA7B4, Blocks.CLAY);
        put(0xFF7A604A, Blocks.MYCELIUM);

        // ── Sable ─────────────────────────────────────────────────────────
        put(0xFFDBC87A, Blocks.SAND);
        put(0xFFCFBA64, Blocks.SANDSTONE, Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE,
                        Blocks.SMOOTH_SANDSTONE, Blocks.SANDSTONE_SLAB, Blocks.SANDSTONE_STAIRS);
        put(0xFFC87840, Blocks.RED_SAND);
        put(0xFFBE6E38, Blocks.RED_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE,
                        Blocks.CUT_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE);

        // ── Pierre et variantes ───────────────────────────────────────────
        put(0xFF787878, Blocks.STONE, Blocks.STONE_SLAB, Blocks.STONE_STAIRS,
                        Blocks.STONE_BRICKS, Blocks.STONE_BRICK_SLAB, Blocks.STONE_BRICK_STAIRS,
                        Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS,
                        Blocks.CHISELED_STONE_BRICKS, Blocks.INFESTED_STONE,
                        Blocks.INFESTED_STONE_BRICKS);
        put(0xFF686868, Blocks.COBBLESTONE, Blocks.COBBLESTONE_SLAB, Blocks.COBBLESTONE_STAIRS,
                        Blocks.COBBLESTONE_WALL, Blocks.MOSSY_COBBLESTONE,
                        Blocks.MOSSY_COBBLESTONE_WALL, Blocks.INFESTED_COBBLESTONE);
        put(0xFF707070, Blocks.ANDESITE, Blocks.POLISHED_ANDESITE, Blocks.ANDESITE_SLAB,
                        Blocks.ANDESITE_STAIRS, Blocks.ANDESITE_WALL);
        put(0xFFD0D0D0, Blocks.DIORITE, Blocks.POLISHED_DIORITE, Blocks.DIORITE_SLAB,
                        Blocks.DIORITE_STAIRS, Blocks.DIORITE_WALL);
        put(0xFF9E7060, Blocks.GRANITE, Blocks.POLISHED_GRANITE, Blocks.GRANITE_SLAB,
                        Blocks.GRANITE_STAIRS, Blocks.GRANITE_WALL);
        put(0xFF484855, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS,
                        Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_BRICKS,
                        Blocks.CRACKED_DEEPSLATE_TILES, Blocks.POLISHED_DEEPSLATE,
                        Blocks.CHISELED_DEEPSLATE, Blocks.INFESTED_DEEPSLATE);
        put(0xFF303038, Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN);
        put(0xFF404040, Blocks.COAL_BLOCK);
        put(0xFFB8B8B8, Blocks.CALCITE);
        put(0xFFC0C0C8, Blocks.TUFF);

        // ── Neige / glace ─────────────────────────────────────────────────
        put(0xFFF0F0F0, Blocks.SNOW_BLOCK);
        put(0xFFEEEEEE, Blocks.SNOW);
        put(0xFFE8E8E8, Blocks.POWDER_SNOW);
        put(0xFF90C8E0, Blocks.ICE);
        put(0xFF70B8E0, Blocks.PACKED_ICE);
        put(0xFF58A8E8, Blocks.BLUE_ICE);

        // ── Eau / lave ───────────────────────────────────────────────────
        put(0xFF2A5CB4, Blocks.WATER);
        put(0xFFCC5510, Blocks.LAVA);

        // ── Bois / planche ────────────────────────────────────────────────
        int PLANK = 0xFFC0904C;
        put(PLANK, Blocks.OAK_PLANKS, Blocks.BIRCH_PLANKS, Blocks.JUNGLE_PLANKS,
                   Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS,
                   Blocks.MANGROVE_PLANKS, Blocks.CHERRY_PLANKS, Blocks.BAMBOO_PLANKS,
                   Blocks.CRIMSON_PLANKS, Blocks.WARPED_PLANKS);
        int LOG = 0xFF7A5830;
        put(LOG, Blocks.OAK_LOG, Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_LOG, Blocks.STRIPPED_OAK_WOOD,
                 Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_LOG,
                 Blocks.JUNGLE_LOG, Blocks.ACACIA_LOG, Blocks.DARK_OAK_LOG,
                 Blocks.SPRUCE_LOG, Blocks.MANGROVE_LOG, Blocks.CHERRY_LOG,
                 Blocks.BAMBOO_BLOCK, Blocks.CRIMSON_STEM, Blocks.WARPED_STEM);

        // ── Briques / terracotta ──────────────────────────────────────────
        put(0xFFA05040, Blocks.BRICKS, Blocks.BRICK_SLAB, Blocks.BRICK_STAIRS, Blocks.BRICK_WALL);
        put(0xFFB87850, Blocks.TERRACOTTA);
        put(0xFF883830, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_SLAB,
                        Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICK_WALL,
                        Blocks.CRACKED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS);
        put(0xFFB87070, Blocks.RED_NETHER_BRICKS);

        // ── Nether ────────────────────────────────────────────────────────
        put(0xFF7A1818, Blocks.NETHERRACK);
        put(0xFF6B4A30, Blocks.NETHER_WART_BLOCK);
        put(0xFF3A6A54, Blocks.WARPED_WART_BLOCK);
        put(0xFF505040, Blocks.BASALT, Blocks.POLISHED_BASALT, Blocks.SMOOTH_BASALT);
        put(0xFF888080, Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE,
                        Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.GILDED_BLACKSTONE);

        // ── Minéraux / blocs précieux ─────────────────────────────────────
        put(0xFFFFD700, Blocks.GOLD_BLOCK, Blocks.RAW_GOLD_BLOCK);
        put(0xFFB0B0B8, Blocks.IRON_BLOCK, Blocks.RAW_IRON_BLOCK);
        put(0xFF40C0FF, Blocks.DIAMOND_BLOCK);
        put(0xFF50FF80, Blocks.EMERALD_BLOCK);
        put(0xFF404060, Blocks.LAPIS_BLOCK);
        put(0xFFFF4040, Blocks.REDSTONE_BLOCK);
        put(0xFF10F0FF, Blocks.COPPER_BLOCK, Blocks.RAW_COPPER_BLOCK);
        put(0xFF30C890, Blocks.OXIDIZED_COPPER, Blocks.OXIDIZED_CUT_COPPER,
                        Blocks.WAXED_OXIDIZED_COPPER);

        // ── Béton / laine ─────────────────────────────────────────────────
        put(0xFFFFFFFF, Blocks.WHITE_CONCRETE,   Blocks.WHITE_WOOL,   Blocks.WHITE_TERRACOTTA);
        put(0xFFFF8C00, Blocks.ORANGE_CONCRETE,  Blocks.ORANGE_WOOL,  Blocks.ORANGE_TERRACOTTA);
        put(0xFFFF00FF, Blocks.MAGENTA_CONCRETE, Blocks.MAGENTA_WOOL);
        put(0xFF00A8FF, Blocks.LIGHT_BLUE_CONCRETE, Blocks.LIGHT_BLUE_WOOL);
        put(0xFFFFFF00, Blocks.YELLOW_CONCRETE,  Blocks.YELLOW_WOOL,  Blocks.YELLOW_TERRACOTTA);
        put(0xFF80FF00, Blocks.LIME_CONCRETE,    Blocks.LIME_WOOL);
        put(0xFFFF80A0, Blocks.PINK_CONCRETE,    Blocks.PINK_WOOL);
        put(0xFF808080, Blocks.GRAY_CONCRETE,    Blocks.GRAY_WOOL,    Blocks.GRAY_TERRACOTTA);
        put(0xFFC0C0C0, Blocks.LIGHT_GRAY_CONCRETE, Blocks.LIGHT_GRAY_WOOL, Blocks.LIGHT_GRAY_TERRACOTTA);
        put(0xFF00C8C8, Blocks.CYAN_CONCRETE,    Blocks.CYAN_WOOL);
        put(0xFF6000C0, Blocks.PURPLE_CONCRETE,  Blocks.PURPLE_WOOL);
        put(0xFF0000C0, Blocks.BLUE_CONCRETE,    Blocks.BLUE_WOOL,    Blocks.BLUE_TERRACOTTA);
        put(0xFF783C18, Blocks.BROWN_CONCRETE,   Blocks.BROWN_WOOL,   Blocks.BROWN_TERRACOTTA);
        put(0xFF008000, Blocks.GREEN_CONCRETE,   Blocks.GREEN_WOOL,   Blocks.GREEN_TERRACOTTA);
        put(0xFFC00000, Blocks.RED_CONCRETE,     Blocks.RED_WOOL,     Blocks.RED_TERRACOTTA);
        put(0xFF101010, Blocks.BLACK_CONCRETE,   Blocks.BLACK_WOOL);

        // ── Chemin / path ─────────────────────────────────────────────────
        put(0xFF907050, Blocks.DIRT_PATH);
    }

    private static void put(int argbColor, Block... blocks) {
        for (Block b : blocks) COLORS.put(b, argbColor);
    }

    /**
     * Returns ARGB color for a block state.
     * Tries the custom palette first; falls back to MapColor if unknown.
     */
    public static int getColor(BlockState state) {
        Integer color = COLORS.get(state.getBlock());
        if (color != null) return color;

        // Fallback: vanilla MapColor (covers all blocks incl. modded).
        // NOTE: calculateRGBColor() returns ABGR (0xAABBGGRR), not ARGB — it is
        // designed to feed vanilla's map texture directly. We swap R/B back to ARGB
        // so the value is consistent with the hardcoded palette above.
        try {
            MapColor mc = state.getBlock().defaultMapColor();
            if (mc != MapColor.NONE) {
                int abgr = mc.calculateRGBColor(MapColor.Brightness.NORMAL);
                int b = (abgr >> 16) & 0xFF;
                int g = (abgr >> 8) & 0xFF;
                int r = abgr & 0xFF;
                return 0xFF000000 | (r << 16) | (g << 8) | b;
            }
        } catch (Exception ignored) {}
        return 0xFF3A6B35;
    }
}
