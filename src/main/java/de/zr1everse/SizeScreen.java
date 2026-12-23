package de.zr1everse;

import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Zwei Seiten: Dropped Loot (loot = true) und Totem/Shield. */
public class SizeScreen extends ZScreen {
    private static final String[] MODES = {"3D (normal)", "2D zur Kamera", "3D zur Kamera", "Flach liegend"};
    private final boolean loot;

    public SizeScreen(boolean loot) {
        this.loot = loot;
    }

    @Override
    protected void init() {
        super.init();
        if (loot) {
            addRenderableWidget(new ZButton(left + 10, top + s(34), panelW - 20, 20,
                    () -> "Modus: " + MODES[Math.floorMod(Config.get.lootMode, MODES.length)], null,
                    () -> Config.get.lootMode = Math.floorMod(Config.get.lootMode + 1, MODES.length)));
            sizeRow(1, "Item-Größe", () -> Config.get.itemSize, v -> Config.get.itemSize = v);
        } else {
            sizeRow(0, "Totem-Größe", () -> Config.get.totemSize, v -> Config.get.totemSize = v);
            sizeRow(1, "Totem-Pop-Größe", () -> Config.get.totemPopSize, v -> Config.get.totemPopSize = v);
            sizeRow(2, "Shield-Größe", () -> Config.get.shieldSize, v -> Config.get.shieldSize = v);
            addRenderableWidget(new ZButton(left + 10, top + s(34) + 3 * s(30), panelW - 20, 20,
                    () -> "Totem Pop testen", null, this::testPop));
        }

        int half = (panelW - 24) / 2;
        int y = top + panelH - 28;
        addRenderableWidget(new ZButton(left + 10, y, half, 20, () -> "Back", null,
                () -> minecraft.setScreen(new MainScreen())));
        addRenderableWidget(new ZButton(left + 14 + half, y, half, 20, () -> "Reset to default", null, () -> {
            if (loot) {
                Config.get.lootMode = 0;
                Config.get.itemSize = 100;
            } else {
                Config.get.totemSize = 100;
                Config.get.totemPopSize = 100;
                Config.get.shieldSize = 100;
            }
            rebuildWidgets();
        }));
    }

    /** Spielt den Totem-Pop nur lokal ab, es geht nichts an den Server. */
    private void testPop() {
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.player == null) return;
        var packet = new ClientboundEntityEventPacket(minecraft.player, (byte) 35);
        minecraft.setScreen(null);
        connection.handleEntityEvent(packet);
    }

    private void sizeRow(int index, String name, IntSupplier get, IntConsumer set) {
        int y = top + s(34) + index * s(30);
        ZButton label = new ZButton(left + 34, y, panelW - 68, 20,
                () -> name + ": " + get.getAsInt() + "%", null, () -> { });
        addRenderableWidget(label);
        addRenderableWidget(new ZButton(left + 10, y, 20, 20, () -> "-", null, () -> {
            set.accept(Math.max(10, get.getAsInt() - 10));
            label.refresh();
        }));
        addRenderableWidget(new ZButton(left + panelW - 30, y, 20, 20, () -> "+", null, () -> {
            set.accept(Math.min(200, get.getAsInt() + 10));
            label.refresh();
        }));
    }
}
