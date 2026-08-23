package dev.theonlytazz.idlecinematics.core;

import java.util.HashSet;
import java.util.Set;

/** Tracks physical press/release state independently from one-shot input events and toggle bindings. */
public final class HeldInputState {
    private final Set<Integer> keys = new HashSet<>();
    private final Set<Integer> mouseButtons = new HashSet<>();

    public void pressKey(int key, boolean ignoredControl) {
        if (key >= 0 && !ignoredControl) keys.add(key);
    }

    public void releaseKey(int key) { keys.remove(key); }

    public void pressMouseButton(int button, boolean ignoredControl) {
        if (button >= 0 && !ignoredControl) mouseButtons.add(button);
    }

    public void releaseMouseButton(int button) { mouseButtons.remove(button); }

    public boolean anyHeld() { return !keys.isEmpty() || !mouseButtons.isEmpty(); }

    public void clear() {
        keys.clear();
        mouseButtons.clear();
    }
}
