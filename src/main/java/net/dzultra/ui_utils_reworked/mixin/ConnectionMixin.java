package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.util.UiPackets;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
abstract class ConnectionMixin {
    // every send overload ends up here, on the sending thread. The private sendPacket is not used because it can also
    // run later on the netty thread, for packets queued before the connection was ready
    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
            at = @At("HEAD"), cancellable = true)
    private void interceptUiPackets(Packet<?> packet, @Nullable ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
        if (UiPackets.intercept(packet)) {
            ci.cancel();
        }
    }
}
