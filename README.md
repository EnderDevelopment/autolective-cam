# Camera Lock Mod

A client-side Fabric mod for Minecraft 1.21.11 that adds a configurable Mouse Button 5 keybind which selects the consenting player closest to your crosshair area, targets the upper part of their bounding box, and smoothly locks your camera onto them for exactly 3 seconds. Consent is handled simply and transparently: any player who is sneaking is treated as having opted out and is skipped entirely, so the lock can only ever attach to players who are not signalling an opt-out. While the lock is active your mouse look input is suppressed and the camera auto-tracks the target, and the lock ends early if the target leaves, changes world, or moves too far away. The mod is fully client-side, sends no packets, and requires no server-side installation.

## Features

- Binds **Mouse Button 5** (rebindable under the Gameplay controls category as "Lock Camera").
- On press, selects the closest player within 32 blocks who is not sneaking (sneaking = opt-out / no consent).
- Locks the camera to the **top of the target's bounding box** for **3 seconds** (60 ticks). Mouse look is suppressed while locked; the camera auto-tracks the target's upper body.
- Lock ends early if the target is removed, changes world/dimension, or moves more than 64 blocks away.
- On-screen action bar messages on lock and release, plus feedback when no consenting player is nearby.
- Lock state is cleared automatically on disconnect or leaving a world.

## Install

1. Install the Fabric Loader for Minecraft 1.21.11 (0.20.1 or newer).
2. Install Fabric API into your `mods` folder.
3. Drop the mod JAR into your `mods` folder.
4. Launch the game with the Fabric profile.

## Use

1. Join a multiplayer world (or a world with other players) — the mod only targets other players, never yourself.
2. Press **Mouse Button 5** to lock onto the nearest player within 32 blocks who is not sneaking. You will see "Camera locked onto \<name\> for 3 seconds" in the action bar.
3. Your camera now tracks the top of their bounding box; your mouse look is disabled for the duration.
4. After 3 seconds the lock releases automatically and "Camera lock released" is shown. If no consenting (non-sneaking) player is nearby, you will see "No consenting player nearby" instead.

## Build

The compiled and tested JAR is produced by the platform build and available in Export.

## Notes

- This is a client-side only mod; it does not modify gameplay or send any data to servers.
- Players who do not wish to be targeted can simply sneak, and the mod will skip them.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/58663692-5cb4-46d6-934b-ef3c08ee99d9?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=58663692-5cb4-46d6-934b-ef3c08ee99d9
