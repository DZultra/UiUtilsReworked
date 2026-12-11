package net.dzultra.ui_utils_reworked.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.dzultra.ui_utils_reworked.UiUtilsReworkedClient;
import net.dzultra.ui_utils_reworked.config.ConfigScreenFactory;
import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.dzultra.ui_utils_reworked.util.ChatMessages;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public class UiUtilsCommand {
    public static LiteralArgumentBuilder<FabricClientCommandSource> getCommand() {
      return literal("uiutils")
              .then(toggleArg())
              .then(configArg());
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> toggleArg() {
        return literal("toggle").executes(command -> {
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
        });
    }

    private static LiteralArgumentBuilder<FabricClientCommandSource> configArg() {
        return literal("config").executes(command -> {
            Minecraft mc = command.getSource().getClient();
            // the chat screen closes right after the command runs, which would close the config screen too
            mc.schedule(() -> mc.gui.setScreen(ConfigScreenFactory.create(mc.gui.screen())));
            return 1;
        });
    }
}
