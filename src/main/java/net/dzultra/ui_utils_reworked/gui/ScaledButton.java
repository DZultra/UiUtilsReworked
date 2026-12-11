package net.dzultra.ui_utils_reworked.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

// a vanilla-looking button that keeps its GUI scale 3 size, see GuiScaling
public class ScaledButton extends Button {
    public ScaledButton(int x, int y, int width, Component message, OnPress onPress) {
        super(x, y, width, DEFAULT_HEIGHT, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        GuiScaling.begin(graphics);
        this.extractDefaultSprite(graphics);
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
        GuiScaling.end(graphics);
    }

    @Override
    protected boolean areCoordinatesInRectangle(double x, double y) {
        return super.areCoordinatesInRectangle(GuiScaling.toLayout(x), GuiScaling.toLayout(y));
    }
}
