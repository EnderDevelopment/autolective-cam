package com.ender.cameralock;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Camera Lock mod. Entry point: registers the keybind handler that runs on the client.
 */
public class CameraLockMod implements ModInitializer {
    public static final String MOD_ID = "cameralock";
    public static final Logger LOGGER = LoggerFactory.getLogger("CameraLock");

    @Override
    public void onInitialize() {
        LOGGER.info("Camera Lock initializing");
        CameraLockHandler.register();
    }
}
