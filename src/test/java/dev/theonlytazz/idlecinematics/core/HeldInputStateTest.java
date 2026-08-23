package dev.theonlytazz.idlecinematics.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class HeldInputStateTest {
    @Test void remainsHeldUntilTheMatchingRelease() {
        HeldInputState input = new HeldInputState();
        input.pressKey(87, false);
        assertTrue(input.anyHeld());
        input.pressKey(87, false);
        assertTrue(input.anyHeld());
        input.releaseKey(87);
        assertFalse(input.anyHeld());
    }

    @Test void tracksMouseButtonsAndIgnoresIdleControls() {
        HeldInputState input = new HeldInputState();
        input.pressKey(120, true);
        input.pressMouseButton(8, true);
        assertFalse(input.anyHeld());
        input.pressMouseButton(0, false);
        assertTrue(input.anyHeld());
        input.clear();
        assertFalse(input.anyHeld());
    }

    @Test void heldInputPreventsIdleUntilItIsReleased() {
        HeldInputState input = new HeldInputState();
        ActivityState activity = new ActivityState();
        input.pressKey(87, false);
        for (int tick = 0; tick < 100; tick++) {
            if (input.anyHeld()) activity.activity();
            else fail("Input was released unexpectedly");
        }
        assertEquals(ActivityState.Mode.WATCHING, activity.mode());

        input.releaseKey(87);
        for (int tick = 0; tick < 4; tick++)
            assertEquals(ActivityState.Transition.NONE, activity.tick(true, true, 5, 0));
        assertEquals(ActivityState.Transition.ENTER, activity.tick(true, true, 5, 0));
    }
}
