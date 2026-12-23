package de.zr1everse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public class ZButton extends AbstractWidget {
    private final Supplier<String> label;
    private final Runnable action;
    private final ItemStack icon;

    public ZButton(int x, int y, int w, int h, Supplier<String> label, ItemStack icon, Runnable action) {
        super(x, y, w, h, Component.literal(label.get()));
        this.label = label;
        this.icon = icon;
        this.action = action;
    }

    public void refresh() {
        setMessage(Component.literal(label.get()));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int bg = isHoveredOrFocused() ? 0xE02A5A96 : 0xB0142A4A;
        g.fill(getX(), getY(), getX() + width, getY() + height, bg);
        g.fill(getX(), getY(), getX() + width, getY() + 1, 0x80BFE6FF);
        var font = Minecraft.getInstance().font;
        int cx = getX() + width / 2;
        if (icon != null) {
            g.renderItem(icon, cx - 8, getY() + height / 2 - 14);
            g.drawCenteredString(font, label.get(), cx, getY() + height / 2 + 6, 0xFFFFFFFF);
        } else {
            g.drawCenteredString(font, label.get(), cx, getY() + (height - 8) / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
        Config.save();
        setMessage(Component.literal(label.get()));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
