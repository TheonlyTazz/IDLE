package dev.theonlytazz.idlecinematics.client;

import dev.stick.template.TemplateEngine;
import dev.stick.tool.BindingLint;
import dev.stick.tool.UiLint;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class StickOptionsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets");

    @Test void boundedStepsHandlePersistedOffGridValuesAndEdges() {
        assertEquals(55, StickIdleOptions.adjust(52.5, 0, 100, 5, 1));
        assertEquals(50, StickIdleOptions.adjust(52.5, 0, 100, 5, -1));
        assertEquals(61, StickIdleOptions.adjust(60, 5, 300, 1, 1));
        assertEquals(0.7, StickIdleOptions.adjust(0.6, 0.6, 1.6, 0.1, 1), 1e-8);
        assertEquals(0.6, StickIdleOptions.adjust(0.6, 0.6, 1.6, 0.1, -1), 1e-8);
        assertEquals(260, StickIdleOptions.adjust(260, 10, 260, 5, 1));
    }

    @Test void packagedTemplatesAndStylesLint() throws IOException {
        assertEquals(0, UiLint.lint(ASSETS, System.out, System.err));
    }

    @Test void requiredActionsAndModelsResolveAcrossSampleScreens() {
        check("options", "section reset cancel save", Set.of(), sample("home", Map.of(
                "sections", List.of(Map.of("id", "GENERAL", "title", "General", "hint", "Timer")))));
        var number = Map.ofEntries(Map.entry("id", "timeout"), Map.entry("label", "Idle timeout"),
                Map.entry("value", "60s"), Map.entry("number", true), Map.entry("down", true), Map.entry("up", true),
                Map.entry("decrease", "timeout:down"), Map.entry("increase", "timeout:up"),
                Map.entry("lowerLabel", "Decrease timeout"), Map.entry("raiseLabel", "Increase timeout"));
        var toggle = Map.of("id", "enabled", "label", "Enabled", "value", "On", "number", false,
                "checked", true, "valueLabel", "Enabled: On");
        check("options-section", "change reset back", Set.of(),
                sample("controls", Map.of("heading", "General", "history", false, "options", List.of(number, toggle))),
                sample("history-empty", Map.of("heading", "History", "history", true, "sessions", List.of())),
                sample("history-full", Map.of("heading", "History", "history", true, "sessions", List.of("Today · 00:01:00"))));
        check("options-scenes", "previous next group toggle reset back", Set.of("query"),
                sample("empty", Map.of("query", "zzz", "rows", List.of(), "groups", List.of(), "previous", false, "next", false, "page", "0")),
                sample("matches", Map.of("query", "day", "rows", List.of(Map.of(
                                "id", "idlecinematics:day", "title", "Day", "group", "Celestial", "checked", true)),
                        "groups", List.of(Map.of("id", "celestial", "label", "Celestial", "caption", "All Celestial scenes", "checked", false)),
                        "previous", false, "next", true, "page", "1")));
        check("options-confirm", "cancel reset", Set.of(), sample("confirm", Map.of("heading", "Reset?", "message", "Only the draft.")));
    }

    private static BindingLint.Sample sample(String name, Map<String, ?> model) {
        return new BindingLint.Sample(name, model);
    }

    private static void check(String template, String actions, Set<String> inputs, BindingLint.Sample... samples) {
        var engine = new TemplateEngine(id -> {
            String[] parts = id.split(":", 2);
            try {
                return Files.readString(ASSETS.resolve(parts[0]).resolve("stick").resolve(parts[1] + ".stick"));
            } catch (IOException e) { throw new UncheckedIOException(e); }
        });
        var report = BindingLint.check(engine, "idlecinematics:" + template,
                new BindingLint.Bindings(Set.of(actions.split(" ")), inputs, Set.of(), Set.of()), List.of(samples));
        assertTrue(report.ok(), () -> report.problems().toString());
    }
}
