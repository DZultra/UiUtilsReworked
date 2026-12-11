package net.dzultra.ui_utils_reworked.util;

import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;

public class ResourcePackBypass {
    private ResourcePackBypass() {}

    public static boolean shouldBypass(ClientboundResourcePackPushPacket packet) {
        ModConfig config = ModConfig.get();
        return config.enabled && config.resourcePackBypass && (packet.required() || config.forceDeny);
    }
}
