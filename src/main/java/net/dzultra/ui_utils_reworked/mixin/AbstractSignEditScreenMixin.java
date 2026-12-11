package net.dzultra.ui_utils_reworked.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.dzultra.ui_utils_reworked.gui.UiUtilsWidgets;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
abstract class AbstractSignEditScreenMixin extends Screen {
    @Unique
    private boolean closeWithoutPacket;

    private AbstractSignEditScreenMixin() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addWidgets(CallbackInfo ci) {
        UiUtilsWidgets.addSignWidgets(this, () -> {
            this.closeWithoutPacket = true;
            this.minecraft.gui.setScreen(null);
        });
    }

    // removed() is where the sign text is sent, however the screen gets closed
    @WrapWithCondition(method = "removed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;send(Lnet/minecraft/network/protocol/Packet;)V"))
    private boolean skipSignUpdate(ClientPacketListener connection, Packet<?> packet) {
        return !this.closeWithoutPacket;
    }
}
