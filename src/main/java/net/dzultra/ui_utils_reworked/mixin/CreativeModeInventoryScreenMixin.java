package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.gui.ChatBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// outside the search tab the creative inventory swallows text input and turns the chat key into "open search",
// and on the search tab number keys swap hotbar items, all before the focused widget sees the input
@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeModeInventoryScreenMixin extends Screen {
    private CreativeModeInventoryScreenMixin() {
        super(Component.empty());
    }

    // escape still reaches the screen so it closes the gui
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = ChatBox.typingIn(this);
        if (chatBox != null && !event.isEscape()) {
            cir.setReturnValue(chatBox.keyPressed(event));
        }
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void charTyped(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = ChatBox.typingIn(this);
        if (chatBox != null) {
            cir.setReturnValue(chatBox.charTyped(event));
        }
    }

    @Inject(method = "preeditUpdated", at = @At("HEAD"), cancellable = true)
    private void preeditUpdated(@Nullable PreeditEvent event, CallbackInfoReturnable<Boolean> cir) {
        ChatBox chatBox = ChatBox.typingIn(this);
        if (chatBox != null) {
            cir.setReturnValue(chatBox.preeditUpdated(event));
        }
    }
}
