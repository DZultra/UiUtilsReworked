package net.dzultra.ui_utils_reworked.keybinds;

import com.mojang.blaze3d.platform.InputConstants;
import net.dzultra.ui_utils_reworked.UiUtilsReworkedClient;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class ModKeybinds {
    public static KeyMapping restoreScreenKeybind;
    public static KeyMapping openConfigKeybind;
    public static KeyMapping reachContainersKeybind;

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(UiUtilsReworkedClient.id("keybinds"));

        restoreScreenKeybind = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ui_utils_reworked.restore_screen",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_V,
                category
        ));

        openConfigKeybind = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ui_utils_reworked.open_settings",
                InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(),
                category
        ));

        // works while held, see ContainerReach
        reachContainersKeybind = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ui_utils_reworked.reach_containers",
                InputConstants.Type.KEYBOARD,
                InputConstants.UNKNOWN.getValue(),
                category
        ));
    }
}
