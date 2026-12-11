package net.dzultra.ui_utils_reworked.util;

import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;

// the gui stored by "Save GUI" and reopened with the "Restore Screen" key
public class SavedScreen {
    private static @Nullable Screen screen;
    private static @Nullable AbstractContainerMenu menu;

    private SavedScreen() {
    }

    public static void register() {
        // a gui from one server must never be reopened on the next one
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
            screen = null;
            menu = null;
        });
    }

    public static void save(Minecraft mc) {
        if (mc.player != null) {
            screen = mc.gui.screen();
            menu = mc.player.containerMenu;
        }
    }

    public static void restore(Minecraft mc) {
        if (ModConfig.get().enabled && screen != null && menu != null && mc.player != null) {
            mc.gui.setScreen(screen);
            mc.player.containerMenu = menu;
        }
    }
}
