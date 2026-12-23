package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class DropGuard {
    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** true = dieser Drop wird verhindert */
    public static boolean blocks(ItemStack stack, boolean fromInventory) {
        Config c = Config.get;
        if (!c.enabled || !c.dropProtection || stack.isEmpty()) return false;
        boolean locked = fromInventory ? c.inventoryLock : c.hotbarLock;
        if (!locked && !c.protectedItems.contains(id(stack))) return false;

        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.literal("§9[zR1everse] §fDrop verhindert"), true);
        }
        return true;
    }
}
