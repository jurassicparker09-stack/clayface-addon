package dev.clayaddon;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Saved with the world, so powers survive death and restarts. */
public class ClayData extends SavedData {
    public static class Entry {
        public boolean big;
        public UUID face;
    }

    private final Map<UUID, Entry> players = new HashMap<>();

    public static ClayData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(ClayData::load, ClayData::new, ClayMod.ID);
    }

    public Entry entry(UUID id) {
        return players.get(id);
    }

    public void grant(UUID id) {
        players.put(id, new Entry());
        setDirty();
    }

    private static ClayData load(CompoundTag tag) {
        ClayData data = new ClayData();
        for (String key : tag.getAllKeys()) {
            CompoundTag saved = tag.getCompound(key);
            Entry entry = new Entry();
            entry.big = saved.getBoolean("big");
            if (saved.hasUUID("face")) entry.face = saved.getUUID("face");
            data.players.put(UUID.fromString(key), entry);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        players.forEach((id, entry) -> {
            CompoundTag saved = new CompoundTag();
            saved.putBoolean("big", entry.big);
            if (entry.face != null) saved.putUUID("face", entry.face);
            tag.put(id.toString(), saved);
        });
        return tag;
    }
}
