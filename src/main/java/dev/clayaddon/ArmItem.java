package dev.clayaddon;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

/** Right-click to reshape: arm, hammer, blade, spike. */
public class ArmItem extends SwordItem {
    public enum Form {
        ARM(0, -2.0f), HAMMER(8, -3.2f), BLADE(4, -2.2f), SPIKE(3, -1.8f);

        final int damage;
        final float speed;

        Form(int damage, float speed) {
            this.damage = damage;
            this.speed = speed;
        }
    }

    private final Form form;

    public ArmItem(Form form) {
        super(Tiers.IRON, form.damage, form.speed, new Properties());
        this.form = form;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            if (!Powers.has(player)) return InteractionResultHolder.fail(stack);
            ArmItem next = (ArmItem) switch (form) {
                case ARM -> ClayMod.HAMMER;
                case HAMMER -> ClayMod.BLADE;
                case BLADE -> ClayMod.SPIKE;
                case SPIKE -> ClayMod.ARM;
            };
            ItemStack reshaped = new ItemStack(next);
            level.playSound(null, player.blockPosition(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 1f, 0.7f);
            return InteractionResultHolder.success(reshaped);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (form == Form.HAMMER) {
            target.knockback(1.5, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        } else if (form == Form.SPIKE) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), attacker);
        }
        return true; // never wears out
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.core.BlockPos pos, LivingEntity miner) {
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer player && !Powers.has(player)) stack.setCount(0);
    }
}
