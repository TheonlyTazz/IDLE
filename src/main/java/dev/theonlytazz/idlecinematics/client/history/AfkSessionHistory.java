package dev.theonlytazz.idlecinematics.client.history;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Durable AFK usage data, deliberately separate from user preferences and crash recovery. */
public final class AfkSessionHistory {
    private static final Logger LOGGER = LoggerFactory.getLogger("Idle Cinematics");
    private static final Gson GSON = new Gson();
    private static final Type LIST_TYPE = new TypeToken<List<Session>>() {}.getType();
    private static final Path HISTORY_PATH = FMLPaths.CONFIGDIR.get().resolve("idlecinematics-session-history.json");
    private static final int MAX_SESSIONS = 50;
    private static long startedAtEpochMs = -1L;

    private AfkSessionHistory() {}

    public static void start() { startedAtEpochMs = Instant.now().toEpochMilli(); }

    public static void finish(long activeTicks) {
        if (startedAtEpochMs < 0L) return;
        long started = startedAtEpochMs;
        startedAtEpochMs = -1L;
        long durationSeconds = Math.max(activeTicks / 20L, (Instant.now().toEpochMilli() - started) / 1000L);
        if (durationSeconds < 1L) return;
        write(appendBounded(read(), new Session(started, durationSeconds)));
    }

    public static List<Session> read() {
        if (!Files.isRegularFile(HISTORY_PATH)) return List.of();
        try {
            List<Session> sessions = GSON.fromJson(Files.readString(HISTORY_PATH), LIST_TYPE);
            return sessions == null ? List.of() : List.copyOf(sessions);
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not read cinematic session history: {}", exception.getMessage());
            return List.of();
        }
    }

    private static void write(List<Session> sessions) {
        try {
            Files.createDirectories(HISTORY_PATH.getParent());
            Path temporary = HISTORY_PATH.resolveSibling(HISTORY_PATH.getFileName() + ".tmp");
            Files.writeString(temporary, GSON.toJson(sessions, LIST_TYPE));
            try { Files.move(temporary, HISTORY_PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporary, HISTORY_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not save cinematic session history: {}", exception.getMessage());
        }
    }

    static List<Session> appendBounded(List<Session> existing, Session completed) {
        List<Session> sessions = new ArrayList<>(existing);
        sessions.addFirst(completed);
        if (sessions.size() > MAX_SESSIONS) sessions.subList(MAX_SESSIONS, sessions.size()).clear();
        return List.copyOf(sessions);
    }

    public record Session(long startedAtEpochMs, long durationSeconds) {}
}
