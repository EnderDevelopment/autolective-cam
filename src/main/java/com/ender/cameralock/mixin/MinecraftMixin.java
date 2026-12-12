package com.ender.cameralock.mixin;

import com.ender.cameralock.CameraLockHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clears the lock when the client disconnects or leaves the world.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "clearClientState", at = @At("HEAD"))
    private void cameralock$clearLock(CallbackInfo ci) {
        CameraLockHandler.clearState();
    }
}
