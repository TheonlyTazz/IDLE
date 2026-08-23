package dev.theonlytazz.idlecinematics.client.history;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

final class AfkSessionHistoryTest {
    @Test void prependsCompletedSessionsAndKeepsOnlyTheNewestFifty() {
        List<AfkSessionHistory.Session> existing = new ArrayList<>();
        for (int index = 0; index < 50; index++) existing.add(new AfkSessionHistory.Session(index, index + 1));
        AfkSessionHistory.Session newest = new AfkSessionHistory.Session(100, 45);

        List<AfkSessionHistory.Session> result = AfkSessionHistory.appendBounded(existing, newest);

        assertEquals(50, result.size());
        assertEquals(newest, result.getFirst());
        assertEquals(48, result.getLast().startedAtEpochMs());
    }
}
