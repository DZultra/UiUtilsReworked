package net.dzultra.ui_utils_reworked.gui;

import net.minecraft.network.chat.Component;

import java.util.Locale;

// the entries of the sortable widget list in the config, stored by name
public enum ContainerWidget {
    CLOSE_WITHOUT_PACKET,
    DE_SYNC,
    SEND_PACKETS,
    DELAY_PACKETS,
    SAVE_GUI,
    DISCONNECT_AND_SEND_PACKETS,
    FABRICATE_PACKET,
    COPY_GUI_TITLE_JSON,
    CHAT_BOX;

    public Component displayName() {
        return Component.translatable("ui_utils_reworked.widget." + name().toLowerCase(Locale.ROOT));
    }
}
