package net.dzultra.ui_utils_reworked.config;

import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import net.minecraft.network.chat.Component;

import static net.dzultra.ui_utils_reworked.config.ModConfig.requiresEnabled;

public class ModOptionGroups {
    public static OptionGroup getMainOptionsGroup(Option<Boolean> enabled) {
        return OptionGroup.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.group.main"))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.group.main.description")))
                .option(enabled)
                .option(requiresEnabled(ModConfig.createShowContainerInfoOption(), enabled))
                .build();
    }

    public static OptionGroup getScreenOptionsGroup(Option<Boolean> enabled) {
        return OptionGroup.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.group.screens"))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.group.screens.description")))
                .option(requiresEnabled(ModConfig.createContainerScreensOption(), enabled))
                .option(requiresEnabled(ModConfig.createBookScreensOption(), enabled))
                .option(requiresEnabled(ModConfig.createSignScreensOption(), enabled))
                .option(requiresEnabled(ModConfig.createInBedScreenOption(), enabled))
                .build();
    }

    public static OptionGroup getPacketOptionsGroup(Option<Boolean> enabled) {
        return OptionGroup.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.group.packets"))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.group.packets.description")))
                .option(requiresEnabled(ModConfig.createKeepPacketTogglesOption(), enabled))
                .build();
    }

    public static OptionGroup getResourcePackOptionsGroup(Option<Boolean> enabled) {
        return OptionGroup.createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.group.resource_packs"))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.group.resource_packs.description")))
                .option(requiresEnabled(ModConfig.createResourcePackBypassOption(), enabled))
                .option(requiresEnabled(ModConfig.createForceDenyOption(), enabled))
                .build();
    }
}
