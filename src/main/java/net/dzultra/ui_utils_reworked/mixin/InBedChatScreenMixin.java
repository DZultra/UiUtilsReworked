package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.gui.UiUtilsWidgets;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InBedChatScreen.class)
abstract class InBedChatScreenMixin extends Screen {
    private InBedChatScreenMixin() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addWidgets(CallbackInfo ci) {
        UiUtilsWidgets.addInBedWidgets(this);
    }
}
