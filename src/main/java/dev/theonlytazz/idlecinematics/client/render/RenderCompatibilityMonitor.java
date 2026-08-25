package dev.theonlytazz.idlecinematics.client.render;

import net.neoforged.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Tracks optional integration health without making another mod part of IDLE's core lifecycle. */
public final class RenderCompatibilityMonitor {
    private static final Logger LOGGER = LoggerFactory.getLogger("Idle Cinematics");
    private static final int WARNING_DELAY_TICKS = 40;
    private static boolean dynamicFpsHookObserved;
    private static boolean warned;
    private static int requestedTicks;

    private RenderCompatibilityMonitor() {}

    public static void observeDynamicFpsHook() {
        dynamicFpsHookObserved = true;
        requestedTicks = 0;
    }

    public static void tick(boolean continuityRequested) {
        if (!continuityRequested || !dynamicFpsPresent() || dynamicFpsHookObserved) {
            requestedTicks = 0;
            return;
        }
        requestedTicks++;
        if (!warned && requestedTicks >= WARNING_DELAY_TICKS) {
            warned = true;
            LOGGER.warn("Dynamic FPS is present but IDLE's optional render-continuity bridge did not activate; "
                    + "cinematics will continue with vanilla compatibility only");
        }
    }

    public static boolean dynamicFpsPresent() { return ModList.get().isLoaded("dynamic_fps"); }
    public static boolean dynamicFpsBridgeActive() { return dynamicFpsPresent() && dynamicFpsHookObserved; }
}
