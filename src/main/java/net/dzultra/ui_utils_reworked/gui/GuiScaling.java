package net.dzultra.ui_utils_reworked.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

// The mod's widgets are laid out for GUI scale 3 and keep that size on screen at every GUI scale.
// Their x, y, width and height stay in that layout ("layout coordinates"); they are drawn scaled by factor(),
// and mouse positions (in gui coordinates) are converted back with toLayout before checking them.
public final class GuiScaling {
    public static final int BASE_SCALE = 3;

    private GuiScaling() {
    }

    public static float factor() {
        return (float) BASE_SCALE / Minecraft.getInstance().getWindow().getGuiScale();
    }

    public static double toLayout(double gui) {
        return gui / factor();
    }

    public static double toGui(double layout) {
        return layout * factor();
    }

    public static MouseButtonEvent toLayout(MouseButtonEvent event) {
        return new MouseButtonEvent(toLayout(event.x()), toLayout(event.y()), event.buttonInfo());
    }

    public static void begin(GuiGraphicsExtractor graphics) {
        float factor = factor();
        graphics.pose().pushMatrix();
        graphics.pose().scale(factor, factor);
    }

    public static void end(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
    }
}
