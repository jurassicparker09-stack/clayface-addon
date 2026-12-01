package dev.clayaddon.mixin;

import dev.clayaddon.ClayState;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    private PlayerInfo clayaddon$copied() {
        UUID face = ClayState.CLIENT_FACE.get(((AbstractClientPlayer) (Object) this).getUUID());
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        return face == null || connection == null ? null : connection.getPlayerInfo(face);
    }

    @Inject(method = "getSkinTextureLocation", at = @At("HEAD"), cancellable = true)
    private void clayaddon$skin(CallbackInfoReturnable<ResourceLocation> info) {
        PlayerInfo copied = clayaddon$copied();
        if (copied != null) info.setReturnValue(copied.getSkinLocation());
    }

    @Inject(method = "getModelName", at = @At("HEAD"), cancellable = true)
    private void clayaddon$model(CallbackInfoReturnable<String> info) {
        PlayerInfo copied = clayaddon$copied();
        if (copied != null) info.setReturnValue(copied.getModelName());
    }
}
