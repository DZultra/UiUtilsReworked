package net.dzultra.ui_utils_reworked.config;

import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.dzultra.ui_utils_reworked.UiUtilsReworkedClient;
import net.dzultra.ui_utils_reworked.gui.ContainerWidget;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModConfig {
    public static final ConfigClassHandler<ModConfig> HANDLER = ConfigClassHandler.createBuilder(ModConfig.class)
            .id(UiUtilsReworkedClient.id("config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve(UiUtilsReworkedClient.MOD_ID + ".json5"))
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry
    public boolean enabled = true;

    @SerialEntry
    public boolean showContainerInfo = true;

    @SerialEntry
    public boolean containerScreens = true;

    @SerialEntry
    public boolean bookScreens = true;

    @SerialEntry
    public boolean signScreens = true;

    @SerialEntry
    public boolean inBedScreen = true;

    @SerialEntry
    public boolean keepPacketToggles = false;

    @SerialEntry
    public boolean resourcePackBypass = false;

    @SerialEntry
    public boolean forceDeny = false;

    @SerialEntry
    public List<ContainerWidget> containerWidgets = new ArrayList<>(List.of(ContainerWidget.values()));

    public static ModConfig get() {
        return HANDLER.instance();
    }

    // the config file can be edited by hand, so unknown names (read as null) are skipped
    private List<ContainerWidget> knownContainerWidgets() {
        return containerWidgets.stream().filter(Objects::nonNull).toList();
    }

    // the list in the config screen can hold a widget twice, it is only shown once
    public List<ContainerWidget> containerWidgets() {
        return knownContainerWidgets().stream().distinct().toList();
    }

    public static Option<Boolean> createEnabledOption() {
        return createBooleanOption("enabled", HANDLER.defaults().enabled,
                () -> get().enabled, UiUtilsReworkedClient::setEnabled);
    }

    public static Option<Boolean> createShowContainerInfoOption() {
        return createBooleanOption("show_container_info", HANDLER.defaults().showContainerInfo,
                () -> get().showContainerInfo, newVal -> get().showContainerInfo = newVal);
    }

    public static Option<Boolean> createContainerScreensOption() {
        return createBooleanOption("container_screens", HANDLER.defaults().containerScreens,
                () -> get().containerScreens, newVal -> get().containerScreens = newVal);
    }

    public static Option<Boolean> createBookScreensOption() {
        return createBooleanOption("book_screens", HANDLER.defaults().bookScreens,
                () -> get().bookScreens, newVal -> get().bookScreens = newVal);
    }

    public static Option<Boolean> createSignScreensOption() {
        return createBooleanOption("sign_screens", HANDLER.defaults().signScreens,
                () -> get().signScreens, newVal -> get().signScreens = newVal);
    }

    public static Option<Boolean> createInBedScreenOption() {
        return createBooleanOption("in_bed_screen", HANDLER.defaults().inBedScreen,
                () -> get().inBedScreen, newVal -> get().inBedScreen = newVal);
    }

    public static Option<Boolean> createKeepPacketTogglesOption() {
        return createBooleanOption("keep_packet_toggles", HANDLER.defaults().keepPacketToggles,
                () -> get().keepPacketToggles, newVal -> get().keepPacketToggles = newVal);
    }

    public static Option<Boolean> createResourcePackBypassOption() {
        return createBooleanOption("resource_pack_bypass", HANDLER.defaults().resourcePackBypass,
                () -> get().resourcePackBypass, newVal -> get().resourcePackBypass = newVal);
    }

    public static Option<Boolean> createForceDenyOption() {
        return createBooleanOption("force_deny", HANDLER.defaults().forceDeny,
                () -> get().forceDeny, newVal -> get().forceDeny = newVal);
    }

    public static ListOption<ContainerWidget> createContainerWidgetsOption() {
        // "+" should add a widget missing from the list in the screen, which may not be saved yet
        AtomicReference<ListOption<ContainerWidget>> listOption = new AtomicReference<>();
        listOption.set(ListOption.<ContainerWidget>createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.option.container_widgets"))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.option.container_widgets.description")))
                // the getter must return exactly what was saved, or YACL would always see unsaved changes
                .binding(HANDLER.defaults().containerWidgets, () -> get().knownContainerWidgets(), newVal -> get().containerWidgets = new ArrayList<>(newVal))
                .controller(option -> EnumControllerBuilder.create(option)
                        .enumClass(ContainerWidget.class)
                        .formatValue(ContainerWidget::displayName))
                .initial(() -> firstMissingWidget(listOption.get().pendingValue()))
                .insertEntriesAtEnd(true)
                .maximumNumberOfEntries(ContainerWidget.values().length)
                .build());
        return listOption.get();
    }

    // greys the option out while "Enabled" is switched off in the screen, before it is even saved
    public static <T extends Option<?>> T requiresEnabled(T option, Option<Boolean> enabled) {
        option.setAvailable(enabled.pendingValue());
        enabled.addEventListener((enabledOption, event) -> option.setAvailable(enabledOption.pendingValue()));
        return option;
    }

    private static ContainerWidget firstMissingWidget(List<ContainerWidget> current) {
        return Arrays.stream(ContainerWidget.values())
                .filter(widget -> !current.contains(widget))
                .findFirst()
                .orElse(ContainerWidget.CHAT_BOX);
    }

    private static Option<Boolean> createBooleanOption(
            String key,
            Boolean defaultValue,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter
    ) {
        return Option.<Boolean>createBuilder()
                .name(Component.translatable("ui_utils_reworked.config.option." + key))
                .description(OptionDescription.of(Component.translatable("ui_utils_reworked.config.option." + key + ".description")))
                .binding(defaultValue, getter, setter)
                .controller(ModConfig::createBooleanController)
                .build();
    }

    private static BooleanControllerBuilder createBooleanController(Option<Boolean> option) {
        return BooleanControllerBuilder.create(option)
                .formatValue(val -> Component.translatable(val ? "ui_utils_reworked.config.value.enabled" : "ui_utils_reworked.config.value.disabled"))
                .coloured(true);
    }
}
