package net.dzultra.ui_utils_reworked.mixin;

import net.dzultra.ui_utils_reworked.gui.UiUtilsWidgets;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.LecternMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// book screens are not container screens; BookViewScreen also covers LecternScreen
@Mixin({BookViewScreen.class, BookEditScreen.class})
abstract class BookScreenMixin extends Screen {
    private BookScreenMixin() {
        super(Component.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addWidgets(CallbackInfo ci) {
        UiUtilsWidgets.addBookWidgets(this);
    }

    // a lectern is the only book gui backed by a container
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void drawContainerInfo(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (this.minecraft.player != null && this.minecraft.player.containerMenu instanceof LecternMenu) {
            UiUtilsWidgets.drawLecternContainerInfo(graphics, this.font);
        }
    }
}
