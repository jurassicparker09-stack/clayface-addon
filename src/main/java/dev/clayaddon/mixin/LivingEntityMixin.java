package dev.clayaddon.mixin;

import dev.clayaddon.Powers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Weakness: electricity (lightning) does four times the damage. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float clayaddon$shock(float amount, DamageSource source) {
        if ((Object) this instanceof ServerPlayer player
                && source.is(DamageTypeTags.IS_LIGHTNING) && Powers.has(player)) {
            return amount * 4.0f;
        }
        return amount;
    }
}
