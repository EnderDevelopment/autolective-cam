package com.ender.cameralock;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

/**
 * Client-side handler: binds Mouse Button 5, finds the closest "consenting" player
 * (a player who is not sneaking, i.e. no sneak = signal of consent for this mod's
 * purposes), and locks the camera to the top of that player's bounding box for
 * 3 seconds (60 ticks).
 */
public final class CameraLockHandler {
    /** Lock duration in client ticks. */
    private static final int LOCK_DURATION_TICKS = 60;
    /** Consent check radius in blocks. */
    private static final double SEARCH_RADIUS = 32.0;

    private static KeyMapping lockKey;
    private static Entity lockedTarget;
    private static int ticksRemaining;
    private static boolean wasPressed;

    private CameraLockHandler() {
    }

    public static void register() {
        lockKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cameralock.lock",
                InputConstants.Type.MOUSE,
                GLFW.GLFW_MOUSE_BUTTON_5,
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(CameraLockHandler::onEndClientTick);
    }

    private static void onEndClientTick(Minecraft client) {
        boolean pressed = lockKey.isDown();

        // Fire once per press edge, and only when no screen (chat, inventory) is open.
        if (pressed && !wasPressed && client.player != null && client.level != null
                && client.screen == null && lockedTarget == null) {
            selectTarget(client);
        }
        wasPressed = pressed;

        if (lockedTarget != null) {
            ticksRemaining--;
            if (ticksRemaining <= 0 || !isValidTarget(client, lockedTarget)) {
                release(client);
            }
        }
    }

    private static void selectTarget(Minecraft client) {
        Vec3 eye = client.player.getEyePosition();
        double bestDistSq = SEARCH_RADIUS * SEARCH_RADIUS;
        Entity best = null;

        for (var candidate : client.level.players()) {
            if (candidate == client.player || candidate.isRemoved()) {
                continue;
            }
            // "Consenting": the other player is not sneaking. Sneaking is treated as
            // the opt-out signal for the camera lock.
            if (candidate.isShiftKeyDown()) {
                continue;
            }
            double distSq = candidate.position().distanceToSqr(eye);
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                best = candidate;
            }
        }

        if (best != null) {
            lockedTarget = best;
            ticksRemaining = LOCK_DURATION_TICKS;
            client.player.displayClientMessage(
                    Component.literal("Camera locked onto " + best.getName().getString()
                            + " for 3 seconds"), true);
        } else {
            client.player.displayClientMessage(
                    Component.literal("No consenting player nearby"), true);
        }
    }

    private static boolean isValidTarget(Minecraft client, Entity target) {
        return !target.isRemoved()
                && target.level() == client.level
                && target.position().distanceToSqr(client.player.position()) < 64.0 * 64.0;
    }

    private static void release(Minecraft client) {
        lockedTarget = null;
        ticksRemaining = 0;
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal("Camera lock released"), true);
        }
    }

    /**
     * Called from the camera mixin: while a lock is active, clamps the camera to
     * look at the top of the target's bounding box. Returns true if the camera
     * rotation was overwritten and the vanilla mouse handling should be skipped.
     */
    public static boolean isLocked() {
        return lockedTarget != null;
    }

    public static boolean applyLock(double movementX, double movementY) {
        Minecraft client = Minecraft.getInstance();
        if (lockedTarget == null || client.player == null) {
            return false;
        }
        Vec3 top = lockedTarget.getBoundingBox().getMaxPosition();
        Vec3 eye = client.player.getEyePosition();
        double dx = top.x - eye.x;
        double dy = top.y - eye.y;
        double dz = top.z - eye.z;
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, horiz)));

        // Clamp to vanilla pitch limits.
        pitch = Math.max(-90.0f, Math.min(90.0f, pitch));

        Player p = client.player;
        p.setYRot(yaw);
        p.setXRot(pitch);
        p.yRotO = yaw;
        p.xRotO = pitch;
        return true;
    }

    public static void clearState() {
        lockedTarget = null;
        ticksRemaining = 0;
        wasPressed = false;
    }
}
