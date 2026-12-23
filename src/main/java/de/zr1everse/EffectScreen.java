package de.zr1everse;

public class EffectScreen extends ZScreen {
    private static final String[] STYLES = {"Frost", "Blitz", "Eiszapfen", "Schneewirbel"};

    private static String style(int index) {
        return STYLES[Math.floorMod(index, STYLES.length)];
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ZButton(left + 10, top + s(34), panelW - 20, 20,
                () -> "Kill Effects " + (Config.get.killEffects ? "ON" : "OFF"), null,
                () -> Config.get.killEffects = !Config.get.killEffects));
        addRenderableWidget(new ZButton(left + 10, top + s(64), panelW - 20, 20,
                () -> "Mace Effects " + (Config.get.maceEffects ? "ON" : "OFF"), null,
                () -> Config.get.maceEffects = !Config.get.maceEffects));
        addRenderableWidget(new ZButton(left + 10, top + s(94), panelW - 20, 20,
                () -> "Kill-Animation: " + style(Config.get.killStyle), null,
                () -> Config.get.killStyle = Math.floorMod(Config.get.killStyle + 1, STYLES.length)));
        addRenderableWidget(new ZButton(left + 10, top + s(124), panelW - 20, 20,
                () -> "Mace-Animation: " + style(Config.get.maceStyle), null,
                () -> Config.get.maceStyle = Math.floorMod(Config.get.maceStyle + 1, STYLES.length)));
        addRenderableWidget(new ZButton(left + 10, top + panelH - 28, panelW - 20, 20,
                () -> "Back", null, () -> minecraft.setScreen(new MainScreen())));
    }
}
