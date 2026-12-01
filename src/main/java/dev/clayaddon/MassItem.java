package dev.clayaddon;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Switches between normal size and the big form. */
public class MassItem extends Item {
    public MassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (user instanceof ServerPlayer player) {
            ClayData data = ClayData.get(player.server);
            ClayData.Entry entry = data.entry(player.getUUID());
            if (entry == null || player.isPassenger()) return InteractionResultHolder.fail(stack);
            if (!entry.big) {
                double half = 0.3 * ClayState.BIG_SCALE;
                AABB box = new AABB(player.getX() - half, player.getY() + 0.01, player.getZ() - half,
                        player.getX() + half, player.getY() + 1.8 * ClayState.BIG_SCALE, player.getZ() + half);
                if (!level.noCollision(player, box)) {
                    player.displayClientMessage(Component.translatable("clayaddon.no_room"), true);
                    return InteractionResultHolder.fail(stack);
                }
            }
            entry.big = !entry.big;
            data.setDirty();
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer player && !Powers.has(player)) stack.setCount(0);
    }
}
