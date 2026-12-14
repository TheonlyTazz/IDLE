package dev.theonlytazz.idlecinematics.client;

import dev.stick.template.TemplateEngine;
import dev.stick.tool.BindingLint;
import dev.stick.tool.UiLint;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class StickOptionsTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets");

    @Test void optionsWindowCanMoveAndResize() {
        var window = StickIdleOptions.WINDOW;
        assertTrue(window.movable());
        assertTrue(window.resizable());
        assertTrue(window.minWidth() < window.width());
        assertTrue(window.minHeight() < window.height());
    }

    @Test void sliderValuesAreCheckedBeforeWritingTheDraft() {
        var min = new BigDecimal("5");
        var max = new BigDecimal("300");
        var step = BigDecimal.ONE;
        assertEquals(5, StickIdleOptions.exactRangeValue("5", min, max, step));
        assertEquals(27, StickIdleOptions.exactRangeValue("27", min, max, step));
        assertEquals(300, StickIdleOptions.exactRangeValue("300", min, max, step));
        assertThrows(IllegalArgumentException.class, () -> StickIdleOptions.exactRangeValue("301", min, max, step));
        assertThrows(IllegalArgumentException.class, () -> StickIdleOptions.exactRangeValue("27.5", min, max, step));
        assertThrows(IllegalArgumentException.class, () -> StickIdleOptions.exactRangeValue("NaN", min, max, step));
        assertEquals(1.1, StickIdleOptions.exactRangeValue("1.1", new BigDecimal("0.1"),
                new BigDecimal("4"), new BigDecimal("0.1")));
    }

    @Test void packagedTemplatesAndStylesLint() throws IOException {
        assertEquals(0, UiLint.lint(ASSETS, System.out, System.err));
    }

    @Test void requiredActionsAndModelsResolveAcrossSampleScreens() {
        check("options", "section reset cancel save", Set.of(), sample("home", Map.of(
                "sections", List.of(Map.of("id", "GENERAL", "title", "General", "hint", "Timer")))));
        var number = Map.of("id", "timeout", "label", "Idle timeout", "number", true, "range",
                Map.of("min", "5", "max", "300", "step", "1", "value", "25", "suffix", "s", "help", "Drag"));
        var toggle = Map.of("id", "enabled", "label", "Enabled", "value", "On", "number", false,
                "checked", true, "valueLabel", "Enabled: On");
        check("options-section", "change reset back", Set.of("timeout"),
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
