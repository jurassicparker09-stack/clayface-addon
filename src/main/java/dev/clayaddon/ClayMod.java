package dev.clayaddon;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ClayMod implements ModInitializer {
    public static final String ID = "clayaddon";
    public static final ResourceLocation SYNC = new ResourceLocation(ID, "sync");

    public static final Item CORE = add("clay_core", new CoreItem(new Item.Properties().stacksTo(1)));
    public static final Item MASS = add("mass_shaper", new MassItem(new Item.Properties().stacksTo(1)));
    public static final Item FACE = add("face_shaper", new FaceItem(new Item.Properties().stacksTo(1)));
    public static final Item ARM = add("clay_arm", new ArmItem(ArmItem.Form.ARM));
    public static final Item HAMMER = add("clay_hammer", new ArmItem(ArmItem.Form.HAMMER));
    public static final Item BLADE = add("clay_blade", new ArmItem(ArmItem.Form.BLADE));
    public static final Item SPIKE = add("clay_spike", new ArmItem(ArmItem.Form.SPIKE));

    private static Item add(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ID, name), item);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(tab -> tab.accept(CORE));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) Powers.tick(player);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> {
            if (Powers.has(player)) {
                Powers.giveShapers(player);
                Powers.tick(player);
                player.setHealth(player.getMaxHealth());
            }
        });
    }
}
