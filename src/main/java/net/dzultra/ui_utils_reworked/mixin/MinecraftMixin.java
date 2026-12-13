package net.dzultra.ui_utils_reworked.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.dzultra.ui_utils_reworked.util.ContainerReach;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Shadow
    public @Nullable HitResult hitResult;

    @Shadow
    public @Nullable LocalPlayer player;

    // only swapped during the right click, so attacking, mining and pick block never go through walls
    @WrapMethod(method = "startUseItem")
    private void useContainerThroughWall(Operation<Void> original) {
        HitResult container = ContainerReach.target((Minecraft) (Object) this);
        if (container == null || this.player == null) {
            original.call();
            return;
        }
        HitResult crosshair = this.hitResult;
        this.hitResult = container;
        try {
            ContainerReach.use(this.player, container, original::call);
        } finally {
            this.hitResult = crosshair;
        }
    }
}
