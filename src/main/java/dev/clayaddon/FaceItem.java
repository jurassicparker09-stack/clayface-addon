package dev.clayaddon;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right-click a player to copy their skin. Sneak and use on air to change back. */
public class FaceItem extends Item {
    public FaceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player)) return InteractionResult.PASS;
        if (user instanceof ServerPlayer player) {
            ClayData data = ClayData.get(player.server);
            ClayData.Entry entry = data.entry(player.getUUID());
            if (entry == null) return InteractionResult.FAIL;
            entry.face = target.getUUID();
            data.setDirty();
            player.displayClientMessage(Component.translatable("clayaddon.copied", target.getName()), true);
        }
        return InteractionResult.sidedSuccess(user.level().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (!user.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (user instanceof ServerPlayer player) {
            ClayData data = ClayData.get(player.server);
            ClayData.Entry entry = data.entry(player.getUUID());
            if (entry == null) return InteractionResultHolder.fail(stack);
            entry.face = null;
            data.setDirty();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer player && !Powers.has(player)) stack.setCount(0);
    }
}
