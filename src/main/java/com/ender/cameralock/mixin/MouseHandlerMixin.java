package com.ender.cameralock.mixin;

import com.ender.cameralock.CameraLockHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Blocks mouse look while the camera lock is active: the lock handler overwrites
 * the player rotation instead.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void cameralock$blockTurn(CallbackInfo ci) {
        if (CameraLockHandler.isLocked()) {
            CameraLockHandler.applyLock(0.0, 0.0);
            ci.cancel();
        }
    }
}
