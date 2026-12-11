package net.dzultra.ui_utils_reworked;

import net.dzultra.ui_utils_reworked.config.ConfigScreenFactory;
import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class UiUtilsCommand {
    private UiUtilsCommand() {
    }

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(literal("uiutils")
                .then(literal("toggle").executes(command -> {
                    boolean enabled = !ModConfig.get().enabled;
                    UiUtilsReworkedClient.setEnabled(enabled);
                    ModConfig.HANDLER.save();
                    ChatMessages.modToggled(enabled);
                    // typed into the chat box, the gui behind it would keep its buttons until reopened
                    Minecraft mc = command.getSource().getClient();
                    mc.schedule(() -> {
                        Screen screen = mc.gui.screen();
                        if (screen != null) {
                            screen.resize(screen.width, screen.height);
                        }
                    });
                    return 1;
                }))
                .then(literal("config").executes(command -> {
                    Minecraft mc = command.getSource().getClient();
                    // the chat screen closes right after the command runs, which would close the config screen too
                    mc.schedule(() -> mc.gui.setScreen(ConfigScreenFactory.create(mc.gui.screen())));
                    return 1;
                })))
        );
    }
}
