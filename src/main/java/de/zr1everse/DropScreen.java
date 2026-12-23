package de.zr1everse;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DropScreen extends ZScreen {
    @Override
    protected void init() {
        super.init();
        row(0, () -> "Drop Protection " + onOff(Config.get.dropProtection),
                () -> Config.get.dropProtection = !Config.get.dropProtection);
        row(1, () -> "Inventory Lock: " + onOff(Config.get.inventoryLock),
                () -> Config.get.inventoryLock = !Config.get.inventoryLock);
        row(2, () -> "Hotbar Lock: " + onOff(Config.get.hotbarLock),
                () -> Config.get.hotbarLock = !Config.get.hotbarLock);
        row(3, () -> "Item in der Hand schützen / freigeben", this::toggleHeld);

        int half = (panelW - 24) / 2;
        int y = top + panelH - 28;
        addRenderableWidget(new ZButton(left + 10, y, half, 20, () -> "Back", null,
                () -> minecraft.setScreen(new MainScreen())));
        addRenderableWidget(new ZButton(left + 14 + half, y, half, 20, () -> "Reset to default", null, () -> {
            Config.get.dropProtection = true;
            Config.get.inventoryLock = false;
            Config.get.hotbarLock = false;
            Config.get.protectedItems.clear();
        }));
    }

    private void row(int index, java.util.function.Supplier<String> label, Runnable action) {
        addRenderableWidget(new ZButton(left + 10, top + s(28) + index * s(24), panelW - 20, s(20),
                label, null, action));
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private void toggleHeld() {
        if (minecraft.player == null) return;
        ItemStack held = minecraft.player.getMainHandItem();
        if (held.isEmpty()) return;
        String id = DropGuard.id(held);
        if (!Config.get.protectedItems.remove(id)) Config.get.protectedItems.add(id);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int y = top + s(28) + 4 * s(24);
        g.drawString(font, Config.get.protectedItems.size() + " geschützte Items", left + 10, y, 0xFFBFE6FF, true);
        int x = left + 10;
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (stack.isEmpty() || !Config.get.protectedItems.contains(DropGuard.id(stack))) continue;
            if (x + 16 > left + panelW - 10) break;
            g.renderItem(stack, x, y + 12);
            x += 18;
        }
    }
}
