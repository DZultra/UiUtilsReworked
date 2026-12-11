package net.dzultra.ui_utils_reworked.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class ChatBox extends EditBox {
    public ChatBox(Font font, int x, int y) {
        super(font, x, y, 160, 20, Component.translatable("ui_utils_reworked.chat_box"));
        this.setMaxLength(256);
    }

    // for screens that handle keys themselves before the focused widget gets them (creative inventory, recipe book
    // screens): their mixins use this to give the chat box priority
    public static @Nullable ChatBox typingIn(Screen screen) {
        return screen.getFocused() instanceof ChatBox chatBox && chatBox.capturesInput() ? chatBox : null;
    }

    @Override
    public void extractWidgetRenderState(@NonNull GuiGraphicsExtractor graphics) {
        GuiScaling.begin(graphics);
        super.extractWidgetRenderState(graphics);
        GuiScaling.end(graphics);
    }

    @Override
    protected boolean areCoordinatesInRectangle(double x, double y) {
        return super.areCoordinatesInRectangle(GuiScaling.toLayout(x), GuiScaling.toLayout(y));
    }

    @Override
    public void onClick(@NonNull MouseButtonEvent event, boolean doubleClick) {
        super.onClick(GuiScaling.toLayout(event), doubleClick);
    }

    @Override
    protected void onDrag(@NonNull MouseButtonEvent event, double dx, double dy) {
        super.onDrag(GuiScaling.toLayout(event), GuiScaling.toLayout(dx), GuiScaling.toLayout(dy));
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (this.capturesInput() && event.isConfirmation()) {
            String text = this.getValue();
            this.setValue("");
            send(text);
            return true;
        }
        return super.keyPressed(event);
    }

    private static void send(String text) {
        // same normalization as vanilla's ChatScreen
        String message = StringUtils.normalizeSpace(text);
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (message.isEmpty() || connection == null) {
            return;
        }
        if (message.startsWith("/")) {
            connection.sendCommand(message.substring(1));
        } else {
            connection.sendChat(message);
        }
    }
}
