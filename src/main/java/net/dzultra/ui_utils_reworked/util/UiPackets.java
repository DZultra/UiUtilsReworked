package net.dzultra.ui_utils_reworked.util;

import io.netty.channel.Channel;
import net.dzultra.ui_utils_reworked.UiUtilsReworkedClient;
import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// container click and button click packets, which the "Send packets" / "Delay packets" toggles apply to.
// Only touched from the game thread.
public class UiPackets {
    private static boolean sending = true;
    private static boolean delaying = false;
    private static final List<Packet<?>> delayed = new ArrayList<>();

    private UiPackets() {
    }

    public static void register() {
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> {
            // delayed packets from one server must never reach the next one, even when the toggles are kept
            delayed.clear();
            if (!ModConfig.get().keepPacketToggles) {
                sending = true;
                delaying = false;
            }
        });
    }

    public static void reset() {
        sending = true;
        delaying = false;
        delayed.clear();
    }

    public static boolean isSending() {
        return sending;
    }

    public static boolean isDelaying() {
        return delaying;
    }

    public static int delayedCount() {
        return delayed.size();
    }

    public static void toggleSending() {
        sending = !sending;
    }

    public static void startDelaying() {
        delaying = true;
    }

    // returns the number of packets sent
    public static int stopDelaying(Consumer<Packet<?>> send) {
        // before sending, or the packets would just be queued again
        delaying = false;
        int count = delayed.size();
        delayed.forEach(send);
        delayed.clear();
        return count;
    }

    // true if the packet was dropped or queued instead of sent
    public static boolean intercept(Packet<?> packet) {
        // Connection.send also runs for the integrated server's connections, so the cheap check comes first
        if (!(packet instanceof ServerboundContainerClickPacket || packet instanceof ServerboundContainerButtonClickPacket)) {
            return false;
        }
        if (!ModConfig.get().enabled) {
            return false;
        }
        if (!sending) {
            return true;
        }
        if (delaying) {
            delayed.add(packet);
            return true;
        }
        return false;
    }

    // skips Connection.send and with it ConnectionMixin, so the send / delay toggles don't apply
    public static void sendDirectly(ClientPacketListener connection, Packet<?> packet) {
        Channel channel = connection.getConnection().channel;
        channel.writeAndFlush(packet).addListener(future -> {
            if (!future.isSuccess()) {
                UiUtilsReworkedClient.LOGGER.error("Failed to send {}", packet, future.cause());
            }
        });
    }
}
