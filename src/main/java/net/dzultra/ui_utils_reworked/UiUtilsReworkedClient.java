package net.dzultra.ui_utils_reworked;

import net.dzultra.ui_utils_reworked.commands.ModCommands;
import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.dzultra.ui_utils_reworked.keybinds.KeybindHandler;
import net.dzultra.ui_utils_reworked.keybinds.ModKeybinds;
import net.dzultra.ui_utils_reworked.util.ContainerReach;
import net.dzultra.ui_utils_reworked.util.CursorItemDrop;
import net.dzultra.ui_utils_reworked.util.SavedScreen;
import net.dzultra.ui_utils_reworked.util.UiPackets;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UiUtilsReworkedClient implements ClientModInitializer {
    public static final String MOD_ID = "ui_utils_reworked";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ModConfig.HANDLER.load();
        ModKeybinds.register();
        KeybindHandler.register();
        UiPackets.register();
        SavedScreen.register();
        CursorItemDrop.register();
        ContainerReach.register();
        ModCommands.registerCommands();

        // Minecraft's Main forces headless mode, but AWT only reads the property once it is first used,
        // so turning it off here is still early enough for the "Fabricate packet" windows
        System.setProperty("java.awt.headless", "false");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void setEnabled(boolean enabled) {
        ModConfig.get().enabled = enabled;
        if (!enabled) {
            UiPackets.reset();
            CursorItemDrop.reset();
        }
    }
}
