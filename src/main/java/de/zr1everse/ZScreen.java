package de.zr1everse;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Gemeinsames Fenster: Schnee, Titel mit Glint, Menuegroesse. */
public abstract class ZScreen extends Screen {
    protected int left, top, panelW, panelH;

    protected ZScreen() {
        super(Component.literal("zR1everse Essentials"));
    }

    protected int s(int value) {
        return value * Config.get.menuScale / 100;
    }

    @Override
    protected void init() {
        panelW = Math.min(s(340), width - 8);
        panelH = Math.min(s(220), height - 8);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.renderBackground(g, mouseX, mouseY, delta);
        g.fill(left, top, left + panelW, top + panelH, 0xC00B1A33);
        g.fill(left, top, left + panelW, top + 2, 0xFF6FC3FF);

        double time = System.currentTimeMillis() / 1000.0;
        for (int i = 0; i < 70; i++) {
            double fall = (time * (9 + i % 7 * 3) + i * 53) % (panelH - 4);
            double drift = Math.sin(time + i) * 5;
            int x = left + 6 + (int) ((i * 97) % (panelW - 12) + drift);
            int y = top + 2 + (int) fall;
            int size = i % 9 == 0 ? 2 : 1;
            g.fill(x, y, x + size, y + size, 0xB0FFFFFF);
        }
        crystal(g, left + 12, top + 12);
        crystal(g, left + panelW - 13, top + 12);
    }

    private void crystal(GuiGraphics g, int x, int y) {
        g.fill(x - 6, y, x + 7, y + 1, 0xFFBFE6FF);
        g.fill(x, y - 6, x + 1, y + 7, 0xFFBFE6FF);
        for (int i = -4; i <= 4; i++) {
            g.fill(x + i, y + i, x + i + 1, y + i + 1, 0xFFBFE6FF);
            g.fill(x + i, y - i, x + i + 1, y - i + 1, 0xFFBFE6FF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        drawTitle(g);
    }

    private void drawTitle(GuiGraphics g) {
        String name = "zR1everse";
        Component rest = Component.literal(" Essentials").withStyle(ChatFormatting.BOLD);
        int total = font.width(rest);
        for (char c : name.toCharArray()) total += font.width(bold(c));

        int x = left + (panelW - total) / 2;
        int y = top + 8;
        double glint = (System.currentTimeMillis() % 2200) / 2200.0 * (name.length() + 8) - 4;
        for (int i = 0; i < name.length(); i++) {
            double mix = Math.max(0, 1 - Math.abs(i - glint) / 2.0);
            int red = (int) (0x8F + (0xFF - 0x8F) * mix);
            int green = (int) (0xDC + (0xFF - 0xDC) * mix);
            Component letter = bold(name.charAt(i));
            g.drawString(font, letter, x, y, 0xFF000000 | red << 16 | green << 8 | 0xFF, true);
            x += font.width(letter);
        }
        g.drawString(font, rest, x, y, 0xFFFFFFFF, true);
    }

    private static Component bold(char c) {
        return Component.literal(String.valueOf(c)).withStyle(ChatFormatting.BOLD);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
