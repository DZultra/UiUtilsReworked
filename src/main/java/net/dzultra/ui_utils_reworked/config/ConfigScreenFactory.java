package net.dzultra.ui_utils_reworked.config;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class ConfigScreenFactory {
    public static Screen create(@Nullable Screen parent) {
        // every other option is greyed out while this one is off, so the categories need the same instance
        Option<Boolean> enabled = ModConfig.createEnabledOption();
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("ui_utils_reworked.config.title"))
                .category(ModConfigCategories.getGeneralCategory(enabled))
                .category(ModConfigCategories.getWidgetsCategory(enabled))
                .category(ModConfigCategories.getResourcePacksCategory(enabled))
                .save(ModConfig.HANDLER::save)
                .build().generateScreen(parent);
    }
}
