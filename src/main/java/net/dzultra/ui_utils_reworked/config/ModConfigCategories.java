package net.dzultra.ui_utils_reworked.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import net.minecraft.network.chat.Component;

import static net.dzultra.ui_utils_reworked.config.ModConfig.requiresEnabled;

public class ModConfigCategories {
    public static ConfigCategory getGeneralCategory(Option<Boolean> enabled) {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.category.general"))
                .tooltip(Component.translatable("ui_utils_reworked.config.category.general.tooltip"))
                .group(ModOptionGroups.getMainOptionsGroup(enabled))
                .group(ModOptionGroups.getScreenOptionsGroup(enabled))
                .group(ModOptionGroups.getPacketOptionsGroup(enabled))
                .build();
    }

    public static ConfigCategory getWidgetsCategory(Option<Boolean> enabled) {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.category.widgets"))
                .tooltip(Component.translatable("ui_utils_reworked.config.category.widgets.tooltip"))
                .group(requiresEnabled(ModConfig.createContainerWidgetsOption(), enabled))
                .build();
    }

    public static ConfigCategory getResourcePacksCategory(Option<Boolean> enabled) {
        return ConfigCategory.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.category.resource_packs"))
                .tooltip(Component.translatable("ui_utils_reworked.config.category.resource_packs.tooltip"))
                .group(ModOptionGroups.getResourcePackOptionsGroup(enabled))
                .build();
    }
}
