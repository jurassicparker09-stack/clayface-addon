package dev.clayaddon.mixin;

import dev.clayaddon.ClayState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getDimensions", at = @At("RETURN"), cancellable = true)
    private void clayaddon$size(Pose pose, CallbackInfoReturnable<EntityDimensions> info) {
        if (ClayState.isBig((Player) (Object) this)) {
            info.setReturnValue(info.getReturnValue().scale(ClayState.BIG_SCALE));
        }
    }

    @Inject(method = "getStandingEyeHeight", at = @At("RETURN"), cancellable = true)
    private void clayaddon$eyes(Pose pose, EntityDimensions size, CallbackInfoReturnable<Float> info) {
        Player self = (Player) (Object) this;
        // Called during construction too, before the player has a level or id.
        if (self.getGameProfile() != null && ClayState.isBig(self)) {
            info.setReturnValue(info.getReturnValue() * ClayState.BIG_SCALE);
        }
    }
}
