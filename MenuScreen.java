package pl.kolory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Component.literal("Kolory")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 70;
        for (int i = 0; i < Config.values.length; i++) addRenderableWidget(new Slider(x, y + i * 24, i));
        addRenderableWidget(Button.builder(Component.literal("Zapisz"), b -> { Config.save(); onClose(); })
                .bounds(x, y + 104, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Zresetuj"), b -> { Config.reset(); rebuildWidgets(); })
                .bounds(x + 102, y + 104, 98, 20).build());
    }

    // bez rozmycia tla, zeby bylo widac efekt na zywo
    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) { }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 86, 0xFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static class Slider extends AbstractSliderButton {
        private final int i;

        Slider(int x, int y, int i) {
            super(x, y, 200, 20, Component.empty(), Config.values[i] / 2.0);
            this.i = i;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(Config.NAMES[i] + ": " + Math.round(Config.values[i] * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            float v = (float) (value * 2.0);
            if (i == 1 || i == 2) v = Math.max(0.2f, v); // zeby nie bylo czarnego ekranu
            Config.values[i] = v;
        }
    }
}
