package dev.theonlytazz.idlecinematics.client;

import net.minecraft.client.gui.screens.Screen;

/** Build-time fallback when the standalone STICK developer JAR is absent. */
final class StickIdleOptions {
    private StickIdleOptions() { }

    static Screen create(Screen parent) {
        return new IdleSettingsScreen(parent);
    }
}
