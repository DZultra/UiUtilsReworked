package net.dzultra.ui_utils_reworked.gui;

import com.google.gson.Gson;
import com.mojang.serialization.JsonOps;
import net.dzultra.ui_utils_reworked.util.ChatMessages;
import net.dzultra.ui_utils_reworked.util.CursorItemDrop;
import net.dzultra.ui_utils_reworked.util.SavedScreen;
import net.dzultra.ui_utils_reworked.util.UiPackets;
import net.dzultra.ui_utils_reworked.UiUtilsReworkedClient;
import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.util.CommonColors;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

// everything the mod adds to vanilla screens; the mixins only decide when these get called.
// Positions and sizes are for GUI scale 3; the widgets keep that size on screen at every GUI scale (see GuiScaling).
public final class UiUtilsWidgets {
    private static final Gson GSON = new Gson();
    private static final int LEFT = 5;
    private static final int TOP = 5;
    private static final int ROW_HEIGHT = 30;
    private static final int WIDTH = 115;
    private static final int WIDE = 160;

    private UiUtilsWidgets() {
    }

    public static void addContainerWidgets(Screen screen) {
        ModConfig config = ModConfig.get();
        if (config.enabled && config.containerScreens) {
            addWidgetColumn(screen, config.containerWidgets());
            // bottom left, outside the configurable column
            int bottom = (int) GuiScaling.toLayout(screen.height) - TOP - Button.DEFAULT_HEIGHT;
            screen.addRenderableWidget(new DropToggle(bottom));
        }
    }

    // whether the mouse is over one of the widgets the mod added to the screen
    public static boolean isOverWidget(Screen screen, double mouseX, double mouseY) {
        return isOver(screen, mouseX, mouseY, child -> child instanceof ScaledButton || child instanceof ChatBox);
    }

    public static boolean isOverDropToggle(Screen screen, double mouseX, double mouseY) {
        return isOver(screen, mouseX, mouseY, child -> child instanceof DropToggle);
    }

    private static boolean isOver(Screen screen, double mouseX, double mouseY, Predicate<GuiEventListener> filter) {
        for (GuiEventListener child : screen.children()) {
            if (filter.test(child) && child.isMouseOver(mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    public static void addBookWidgets(Screen screen) {
        ModConfig config = ModConfig.get();
        if (config.enabled && config.bookScreens) {
            addWidgetColumn(screen, config.containerWidgets());
        }
    }

    public static void addSignWidgets(Screen screen, Runnable closeWithoutPacket) {
        ModConfig config = ModConfig.get();
        if (!config.enabled || !config.signScreens) {
            return;
        }
        addButton(screen, "close_without_packet", WIDTH, row(0), closeWithoutPacket);
        addButton(screen, "disconnect", WIDTH, row(1), () -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null) {
                disconnect(connection);
            }
        });
    }

    public static void addInBedWidgets(Screen screen) {
        ModConfig config = ModConfig.get();
        if (!config.enabled || !config.inBedScreen) {
            return;
        }
        // wakes the player up client-side only, the server still thinks they are in bed
        addButton(screen, "client_wake_up", WIDTH, row(0), () -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.stopSleeping();
                mc.gui.setScreen(null);
            }
        });
    }

    public static void drawContainerInfo(GuiGraphicsExtractor graphics, Font font) {
        ModConfig config = ModConfig.get();
        if (config.containerScreens) {
            drawContainerInfo(graphics, font, config);
        }
    }

    public static void drawLecternContainerInfo(GuiGraphicsExtractor graphics, Font font) {
        ModConfig config = ModConfig.get();
        if (config.bookScreens) {
            drawContainerInfo(graphics, font, config);
        }
    }

    // each widget takes the next row, so the default order gives the original layout
    private static void addWidgetColumn(Screen screen, List<ContainerWidget> widgets) {
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < widgets.size(); i++) {
            int y = row(i);
            switch (widgets.get(i)) {
                // closes the gui client-side only, the server still thinks it is open
                case CLOSE_WITHOUT_PACKET -> addButton(screen, "close_without_packet", WIDTH, y, () -> mc.gui.setScreen(null));
                // the opposite: the server closes the gui while it stays open client-side
                case DE_SYNC -> addButton(screen, "de_sync", WIDTH, y, () -> {
                    LocalPlayer player = mc.player;
                    if (player != null) {
                        player.connection.send(new ServerboundContainerClosePacket(player.containerMenu.containerId));
                    }
                });
                case SEND_PACKETS -> addToggle(screen, "send_packets", WIDTH, y, UiPackets::isSending, UiPackets::toggleSending);
                case DELAY_PACKETS -> addToggle(screen, "delay_packets", WIDTH, y, UiPackets::isDelaying, () -> toggleDelay(mc));
                // reopened with the "Restore Screen" key
                case SAVE_GUI -> addButton(screen, "save_gui", WIDTH, y, () -> SavedScreen.save(mc));
                // the delayed packets and the disconnect reach the server back to back, which can cause race conditions on some servers
                case DISCONNECT_AND_SEND_PACKETS -> addButton(screen, "disconnect_and_send_packets", WIDE, y, () -> {
                    ClientPacketListener connection = mc.getConnection();
                    if (connection != null) {
                        UiPackets.stopDelaying(connection::send);
                        disconnect(connection);
                    }
                });
                case FABRICATE_PACKET -> addButton(screen, "fabricate_packet", WIDTH, y, () -> SwingUtilities.invokeLater(FabricatePacketWindow::open));
                // fixes #137, see https://docs.fabricmc.net/develop/text-and-translations#serializing-text
                case COPY_GUI_TITLE_JSON -> addButton(screen, "copy_gui_title_json", WIDTH, y, () ->
                        ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, screen.getTitle())
                                .resultOrPartial(error -> UiUtilsReworkedClient.LOGGER.error("Could not serialize gui title: {}", error))
                                .ifPresent(json -> mc.keyboardHandler.setClipboard(GSON.toJson(json))));
                case CHAT_BOX -> screen.addRenderableWidget(new ChatBox(screen.getFont(), LEFT, y));
            }
        }
    }

    private static void drawContainerInfo(GuiGraphicsExtractor graphics, Font font, ModConfig config) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!config.enabled || !config.showContainerInfo || player == null) {
            return;
        }
        // scaled like the widgets next to it
        GuiScaling.begin(graphics);
        graphics.text(font, Component.translatable("ui_utils_reworked.container_info.sync_id", player.containerMenu.containerId),
                200, row(0), CommonColors.WHITE, false);
        graphics.text(font, Component.translatable("ui_utils_reworked.container_info.revision", player.containerMenu.getStateId()),
                200, row(1), CommonColors.WHITE, false);
        GuiScaling.end(graphics);
    }

    private static void toggleDelay(Minecraft mc) {
        if (!UiPackets.isDelaying()) {
            UiPackets.startDelaying();
            return;
        }
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) {
            return;
        }
        // with "Send packets" off, the released packets are dropped like any other click
        boolean sending = UiPackets.isSending();
        int count = UiPackets.stopDelaying(connection::send);
        if (count > 0 && sending) {
            ChatMessages.packetsSent(count);
        } else if (count > 0) {
            ChatMessages.packetsDropped(count);
        }
    }

    private static void disconnect(ClientPacketListener connection) {
        connection.getConnection().disconnect(Component.translatable("ui_utils_reworked.disconnect_reason"));
    }

    private static int row(int index) {
        return TOP + index * ROW_HEIGHT;
    }

    private static void addButton(Screen screen, String key, int width, int y, Runnable onPress) {
        screen.addRenderableWidget(new ScaledButton(LEFT, y, width, Component.translatable("ui_utils_reworked.button." + key), _ -> onPress.run()));
    }

    private static void addToggle(Screen screen, String key, int width, int y, Supplier<Boolean> state, Runnable toggle) {
        Supplier<Component> label = () -> Component.translatable("ui_utils_reworked.button." + key, String.valueOf(state.get()));
        screen.addRenderableWidget(new ScaledButton(LEFT, y, width, label.get(), button -> {
            toggle.run();
            button.setMessage(label.get());
        }));
    }

    // the "Drop cursor item" toggle; its own class so CursorItemDrop can tell that it was clicked
    private static final class DropToggle extends ScaledButton {
        private DropToggle(int y) {
            super(LEFT, y, WIDE, label(), button -> {
                CursorItemDrop.toggle();
                button.setMessage(label());
            });
        }

        private static Component label() {
            return Component.translatable("ui_utils_reworked.button.drop_cursor_item", String.valueOf(CursorItemDrop.isDropping()));
        }
    }
}
