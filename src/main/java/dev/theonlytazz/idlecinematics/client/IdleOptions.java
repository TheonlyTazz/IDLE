package dev.theonlytazz.idlecinematics.client;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModList;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** One client-thread entry point for the key binding and NeoForge's Mods screen. */
public final class IdleOptions {
    private static final Set<Screen> STICK_VIEWS = Collections.newSetFromMap(new WeakHashMap<>());

    private IdleOptions() { }

    public static Screen create(Screen parent) {
        if (ModList.get().isLoaded("stick")) return StickIdleOptions.create(parent);
        return new IdleSettingsScreen(parent);
    }

    static Screen track(Screen screen) {
        STICK_VIEWS.add(screen);
        return screen;
    }

    static boolean isSettings(Screen screen) {
        return screen instanceof IdleSettingsView || screen != null && STICK_VIEWS.contains(screen);
    }
}
