package net.dzultra.ui_utils_reworked.keybinds;

import net.dzultra.ui_utils_reworked.util.SavedScreen;
import net.dzultra.ui_utils_reworked.config.ConfigScreenFactory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.Gui;

public class KeybindHandler {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ModKeybinds.restoreScreenKeybind.consumeClick()) {
                SavedScreen.restore(client);
            }
            while (ModKeybinds.openConfigKeybind.consumeClick()) {
                if (client.player != null) {
                    Gui gui = client.gui;
                    gui.setScreen(ConfigScreenFactory.create(gui.screen()));
                }
            }
        });
    }
}
