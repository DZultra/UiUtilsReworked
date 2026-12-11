package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.gui.ChatBox;
import net.dzultra.ui_utils_reworked.gui.UiUtilsWidgets;
import net.dzultra.ui_utils_reworked.util.CursorItemDrop;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// keyboard input for the chat box needs no hook here: since 26.4 keyPressed passes keys straight to a focused text field
// (isInputCaptured) before checking the inventory, hotbar and drop keys
@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin extends Screen {
    @Shadow
    private boolean skipNextRelease;

    @Unique
    private boolean keepCursorItem;

    private AbstractContainerScreenMixin() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addWidgets(CallbackInfo ci) {
        UiUtilsWidgets.addContainerWidgets(this);
    }

    // vanilla only moves focus when another widget is clicked, so clicking a slot would leave the chat box focused
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void unfocusChatBox(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (this.getFocused() instanceof ChatBox chatBox && !chatBox.isMouseOver(event.x(), event.y())) {
            this.setFocused(null);
        }
    }

    // decided before the widgets get the click, see CursorItemDrop
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void checkCursorItem(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        this.keepCursorItem = CursorItemDrop.keepsItem(this, event.x(), event.y());
    }

    // right after the widgets got the click: skip the slot handling and the release, which would drop the item
    @Inject(method = "mouseClicked", cancellable = true, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot()Lnet/minecraft/client/gui/components/inventory/SlotWidget;"))
    private void keepCursorItem(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (this.keepCursorItem) {
            this.keepCursorItem = false;
            this.skipNextRelease = true;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void drawContainerInfo(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        UiUtilsWidgets.drawContainerInfo(graphics, this.font);
    }
}
