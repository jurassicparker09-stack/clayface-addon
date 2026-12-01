package dev.clayaddon;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.player.Player;

/** What each side currently knows. Server and client copies are separate so single player stays correct. */
public final class ClayState {
    public static final Map<UUID, Boolean> SERVER_BIG = new ConcurrentHashMap<>();
    public static final Map<UUID, Boolean> CLIENT_BIG = new ConcurrentHashMap<>();
    public static final Map<UUID, UUID> CLIENT_FACE = new ConcurrentHashMap<>();
    public static final float BIG_SCALE = 2.5f;

    public static boolean isBig(Player player) {
        Map<UUID, Boolean> map = player.level().isClientSide ? CLIENT_BIG : SERVER_BIG;
        return map.getOrDefault(player.getUUID(), false);
    }
}
