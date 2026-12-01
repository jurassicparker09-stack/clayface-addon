package dev.clayaddon.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.clayaddon.ClayState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "scale(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("TAIL"))
    private void clayaddon$grow(AbstractClientPlayer player, PoseStack pose, float tick, CallbackInfo info) {
        if (ClayState.isBig(player)) {
            pose.scale(ClayState.BIG_SCALE, ClayState.BIG_SCALE, ClayState.BIG_SCALE);
        }
    }
}
