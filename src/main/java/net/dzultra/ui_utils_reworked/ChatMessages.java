package net.dzultra.ui_utils_reworked;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class ChatMessages {
    private static final int ACCENT = 0x5B9BD5;

    private ChatMessages() {
    }

    public static void packetsSent(int count) {
        send(Component.translatable("ui_utils_reworked.message.packets_sent",
                Component.literal(String.valueOf(count)).withStyle(ChatFormatting.WHITE)));
    }

    public static void packetsDropped(int count) {
        send(Component.translatable("ui_utils_reworked.message.packets_dropped",
                Component.literal(String.valueOf(count)).withStyle(ChatFormatting.WHITE)));
    }

    public static void modToggled(boolean enabled) {
        Component state = enabled
                ? Component.translatable("ui_utils_reworked.message.state.enabled").withStyle(ChatFormatting.GREEN)
                : Component.translatable("ui_utils_reworked.message.state.disabled").withStyle(ChatFormatting.RED);
        send(Component.translatable("ui_utils_reworked.message.mod_toggled", state));
    }

    private static void send(MutableComponent message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        Component prefix = Component.literal("[").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.translatable("ui_utils_reworked.message.prefix").withColor(ACCENT))
                .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY));
        mc.player.sendSystemMessage(Component.empty().append(prefix).append(message.withStyle(ChatFormatting.GRAY)));
    }
}
