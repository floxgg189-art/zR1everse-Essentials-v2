package de.zr1everse;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MainScreen extends ZScreen {
    @Override
    protected void init() {
        super.init();
        int inner = panelW - 20;
        int tileW = (inner - 8) / 2;

        ZButton drop = new ZButton(left + 10, top + s(46), tileW, s(50),
                () -> "Drop Protection", new ItemStack(Items.TRIPWIRE_HOOK),
                () -> minecraft.setScreen(new DropScreen()));
        ZButton effects = new ZButton(left + 18 + tileW, top + s(46), tileW, s(50),
                () -> "Effects", new ItemStack(Items.NETHER_STAR),
                () -> minecraft.setScreen(new EffectScreen()));

        ZButton loot = new ZButton(left + 10, top + s(100), tileW, s(50),
                () -> "Dropped Loot", new ItemStack(Items.CHEST),
                () -> minecraft.setScreen(new SizeScreen(true)));
        ZButton sizes = new ZButton(left + 18 + tileW, top + s(100), tileW, s(50),
                () -> "Totem & Shield", new ItemStack(Items.TOTEM_OF_UNDYING),
                () -> minecraft.setScreen(new SizeScreen(false)));

        EditBox search = new EditBox(font, left + 10, top + s(26), inner, 16, Component.literal("Search"));
        search.setHint(Component.literal("Search"));
        search.setResponder(text -> {
            String q = text.toLowerCase();
            drop.visible = "drop protection".contains(q);
            effects.visible = "effects kill mace".contains(q);
            loot.visible = "dropped loot item scale 2d 3d".contains(q);
            sizes.visible = "totem pop shield size".contains(q);
        });

        addRenderableWidget(search);
        addRenderableWidget(drop);
        addRenderableWidget(effects);
        addRenderableWidget(loot);
        addRenderableWidget(sizes);

        int third = (inner - 8) / 3;
        int y = top + panelH - 30;
        addRenderableWidget(new ZButton(left + 10, y, third, 20,
                () -> "Scale " + Config.get.menuScale + "%", null, () -> {
                    Config.get.menuScale = Config.get.menuScale >= 130 ? 80 : Config.get.menuScale + 10;
                    rebuildWidgets();
                }));
        addRenderableWidget(new ZButton(left + 14 + third, y, third, 20,
                () -> "Mod " + (Config.get.enabled ? "ON" : "OFF"), null,
                () -> Config.get.enabled = !Config.get.enabled));
        addRenderableWidget(new ZButton(left + 18 + third * 2, y, third, 20,
                () -> "Close", null, this::onClose));
    }
}
