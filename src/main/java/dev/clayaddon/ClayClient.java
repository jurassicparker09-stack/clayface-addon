package dev.clayaddon;

import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.entity.player.Player;

public class ClayClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ClayMod.SYNC, (client, handler, buf, sender) -> {
            UUID id = buf.readUUID();
            boolean big = buf.readBoolean();
            UUID face = buf.readBoolean() ? buf.readUUID() : null;
            client.execute(() -> {
                if (face == null) ClayState.CLIENT_FACE.remove(id);
                else ClayState.CLIENT_FACE.put(id, face);
                ClayState.CLIENT_BIG.put(id, big);
                if (client.level == null) return;
                Player player = client.level.getPlayerByUUID(id);
                if (player != null) {
                    float wanted = player.getDimensions(player.getPose()).height;
                    if (Math.abs(wanted - player.getBbHeight()) > 0.01f) player.refreshDimensions();
                }
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClayState.CLIENT_BIG.clear();
            ClayState.CLIENT_FACE.clear();
        });
    }
}
