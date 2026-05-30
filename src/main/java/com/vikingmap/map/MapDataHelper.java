package com.vikingmap.map;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MapDataHelper {
    private static final String KEY_MAP_ID = "VikingMapId";
    private static final String KEY_EXPLORED = "ExploredChunks";

    public static String ensureMapId(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(KEY_MAP_ID)) {
            tag.putString(KEY_MAP_ID, UUID.randomUUID().toString());
        }
        return tag.getString(KEY_MAP_ID);
    }

    public static String getMapId(ItemStack stack) {
        if (!stack.hasTag()) return null;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(KEY_MAP_ID)) return null;
        return tag.getString(KEY_MAP_ID);
    }

    public static boolean isExplored(ItemStack stack, int chunkX, int chunkZ) {
        if (!stack.hasTag()) return false;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(KEY_EXPLORED, Tag.TAG_LIST)) return false;
        ListTag list = tag.getList(KEY_EXPLORED, Tag.TAG_STRING);
        String key = chunkX + "," + chunkZ;
        for (Tag t : list) {
            if (t.getAsString().equals(key)) return true;
        }
        return false;
    }

    // Returns true if the chunk was newly added
    public static boolean addExploredChunk(ItemStack stack, int chunkX, int chunkZ) {
        CompoundTag tag = stack.getOrCreateTag();
        String key = chunkX + "," + chunkZ;
        ListTag list;
        if (tag.contains(KEY_EXPLORED, Tag.TAG_LIST)) {
            list = tag.getList(KEY_EXPLORED, Tag.TAG_STRING);
            for (Tag t : list) {
                if (t.getAsString().equals(key)) return false;
            }
        } else {
            list = new ListTag();
        }
        list.add(StringTag.valueOf(key));
        tag.put(KEY_EXPLORED, list);
        return true;
    }

    public static Set<String> getExploredChunks(ItemStack stack) {
        Set<String> result = new HashSet<>();
        if (!stack.hasTag()) return result;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(KEY_EXPLORED, Tag.TAG_LIST)) return result;
        ListTag list = tag.getList(KEY_EXPLORED, Tag.TAG_STRING);
        for (Tag t : list) {
            result.add(t.getAsString());
        }
        return result;
    }
}
