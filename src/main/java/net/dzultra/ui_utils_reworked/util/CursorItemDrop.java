package net.dzultra.ui_utils_reworked.util;

import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.dzultra.ui_utils_reworked.gui.UiUtilsWidgets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;

// Whether clicking one of the mod's widgets while an item is on the cursor drops that item.
// Since 26.4, AbstractContainerScreen goes on with its slot handling after a widget took the click, so a click on a
// button outside the inventory counts as a click outside and drops the item on release. The original UI-Utils kept it,
// which is the default here. Never saved, and reset when leaving a server. Game thread only.
public class CursorItemDrop {
    private static boolean dropping = false;

    private CursorItemDrop() {
    }

    public static void register() {
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> dropping = false);
    }

    public static void reset() {
        dropping = false;
    }

    public static boolean isDropping() {
        return dropping;
    }

    public static void toggle() {
        dropping = !dropping;
    }

    // asked before the click reaches the widgets. Clicking the toggle itself never drops the item, whatever it is set to.
    public static boolean keepsItem(Screen screen, double mouseX, double mouseY) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!ModConfig.get().enabled || player == null || player.containerMenu.getCarried().isEmpty()) {
            return false;
        }
        return UiUtilsWidgets.isOverDropToggle(screen, mouseX, mouseY) || (!dropping && UiUtilsWidgets.isOverWidget(screen, mouseX, mouseY));
    }
}
