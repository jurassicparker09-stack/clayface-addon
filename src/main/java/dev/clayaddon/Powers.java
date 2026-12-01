package dev.clayaddon;

import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Powers {
    private static final UUID HEALTH = UUID.fromString("5b0e7a10-1c2d-4e8a-9a51-000000000001");
    private static final UUID KNOCKBACK = UUID.fromString("5b0e7a10-1c2d-4e8a-9a51-000000000002");
    private static final UUID STRENGTH = UUID.fromString("5b0e7a10-1c2d-4e8a-9a51-000000000003");

    public static boolean has(ServerPlayer player) {
        return ClayData.get(player.server).entry(player.getUUID()) != null;
    }

    public static void giveShapers(ServerPlayer player) {
        for (Item item : new Item[] {ClayMod.ARM, ClayMod.MASS, ClayMod.FACE}) {
            boolean owned = item == ClayMod.ARM
                    ? player.getInventory().hasAnyMatching(s -> s.getItem() instanceof ArmItem)
                    : player.getInventory().hasAnyMatching(s -> s.is(item));
            if (!owned) {
                ItemStack stack = new ItemStack(item);
                if (!player.getInventory().add(stack)) player.drop(stack, false);
            }
        }
    }

    public static void tick(ServerPlayer player) {
        ClayData.Entry entry = ClayData.get(player.server).entry(player.getUUID());
        boolean powered = entry != null;
        boolean big = powered && entry.big;

        ClayState.SERVER_BIG.put(player.getUUID(), big);
        // Compare with the real hitbox: after respawn or rejoin the entity is new.
        float wanted = player.getDimensions(player.getPose()).height;
        if (Math.abs(wanted - player.getBbHeight()) > 0.01f) player.refreshDimensions();

        // Tougher body, even tougher when big.
        modifier(player, Attributes.MAX_HEALTH, HEALTH, powered ? (big ? 40 : 20) : 0);
        modifier(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK, powered ? (big ? 1.0 : 0.5) : 0);
        modifier(player, Attributes.ATTACK_DAMAGE, STRENGTH, big ? 4 : 0);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());

        if (powered && player.isAlive() && player.tickCount % 20 == 0) {
            if (player.isInWaterOrRain()) {
                // Weakness: water dissolves the clay.
                effect(player, MobEffects.WEAKNESS, 1);
                effect(player, MobEffects.MOVEMENT_SLOWDOWN, 1);
                player.hurt(player.damageSources().drown(), 2.0f);
            } else {
                effect(player, MobEffects.DAMAGE_RESISTANCE, 0);
                if (player.getHealth() < player.getMaxHealth()) player.heal(1.0f);
            }
        }

        if (player.tickCount % 10 == 0) sync(player);
    }

    private static void effect(ServerPlayer player, MobEffect effect, int level) {
        player.addEffect(new MobEffectInstance(effect, 30, level, true, false, true));
    }

    private static void modifier(ServerPlayer player, Attribute attribute, UUID id, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (current != null && current.getAmount() == amount) return;
        if (current != null) instance.removeModifier(id);
        if (amount != 0) {
            instance.addTransientModifier(
                    new AttributeModifier(id, "clayaddon", amount, AttributeModifier.Operation.ADDITION));
        }
    }

    /** Sends one player's form to everyone. Repeated so late joiners catch up. */
    private static void sync(ServerPlayer subject) {
        ClayData.Entry entry = ClayData.get(subject.server).entry(subject.getUUID());
        for (ServerPlayer viewer : subject.server.getPlayerList().getPlayers()) {
            if (!ServerPlayNetworking.canSend(viewer, ClayMod.SYNC)) continue;
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeUUID(subject.getUUID());
            buf.writeBoolean(entry != null && entry.big);
            boolean disguised = entry != null && entry.face != null;
            buf.writeBoolean(disguised);
            if (disguised) buf.writeUUID(entry.face);
            ServerPlayNetworking.send(viewer, ClayMod.SYNC, buf);
        }
    }
}
