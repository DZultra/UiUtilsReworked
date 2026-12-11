package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.gui.ChatBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// with the recipe book open, the chat key focuses its search box before the focused widget gets the key
@Mixin(AbstractRecipeBookScreen.class)
abstract class AbstractRecipeBookScreenMixin extends Screen {
    private AbstractRecipeBookScreenMixin() {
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
}
