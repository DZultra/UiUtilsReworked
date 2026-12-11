package net.dzultra.ui_utils_reworked.commands;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public class ModCommands {
    public static void registerCommands() {
        ClientCommandRegistrationCallback.EVENT.register(((dispatcher, registryAccess) -> {
            dispatcher.register(UiUtilsCommand.getCommand());
        }));
    }
}
