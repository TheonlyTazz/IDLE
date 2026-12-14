package dev.theonlytazz.idlecinematics.client;

import dev.stick.client.StickUi;
import dev.theonlytazz.idlecinematics.api.CinematicPreset;
import dev.theonlytazz.idlecinematics.client.history.AfkSessionHistory;
import dev.theonlytazz.idlecinematics.client.shots.ShotRegistry;
import dev.theonlytazz.idlecinematics.config.ClientConfig;
import dev.theonlytazz.idlecinematics.config.ClientSettingsDraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.*;

/** STICK is a view dependency only. IDLE retains ownership of its config and shared draft. */
final class StickIdleOptions {
    private static final String NS = "idlecinematics:";
    private static final int PAGE_SIZE = 8;
    private static final StickUi.WindowOptions WINDOW = new StickUi.WindowOptions(
            306, 236, 210, 124, false, false, StickUi.WindowTheme.INVENTORY);
    private final Screen parent;
    private final ClientSettingsDraft draft = ClientSettingsDraft.snapshot();
    private Screen hub;

    private StickIdleOptions(Screen parent) { this.parent = parent; }

    static Screen create(Screen parent) {
        var options = new StickIdleOptions(parent);
        options.hub = options.screen("options", "idlecinematics.settings.title", parent, options::hubData, Map.of(),
                Map.of("section", options::open,
                       "reset", arg -> options.confirm(null, options.hub),
                       "cancel", arg -> client().setScreen(parent),
                       "save", arg -> {
                           options.draft.apply();
                           ClientRuntime.onSettingsApplied();
                           client().setScreen(parent);
                       }));
        return options.hub;
    }

    private static Minecraft client() { return Minecraft.getInstance(); }
    private static String tr(String key) { return Component.translatable(key).getString(); }
    private static String ui(String key) { return tr("idlecinematics.stick." + key); }
    private static String setting(String key) { return tr("idlecinematics.settings." + key); }

    private Screen screen(String template, String title, Screen back, Supplier<Map<String, ?>> data,
                          Map<String, Consumer<String>> inputs, Map<String, Consumer<String>> actions) {
        return IdleOptions.track(StickUi.window(new StickUi.Definition(Component.translatable(title),
                NS + template, NS + "options"), new StickUi.Controller(data, inputs, actions), back, WINDOW));
    }

    private Map<String, ?> hubData() {
        var sections = Arrays.stream(SettingsSection.values()).map(section -> Map.of(
                "id", section.name(), "title", section.title().getString(),
                "hint", ui("section." + section.name().toLowerCase(Locale.ROOT)))).toList();
        return Map.of("sections", sections);
    }

    private void open(String id) {
        if (client().screen != hub) return;
        for (var section : SettingsSection.values()) {
            if (section.name().equals(id)) {
                if (section == SettingsSection.SCENES) openScenes();
                else openSection(section);
                return;
            }
        }
    }

    private void confirm(SettingsSection section, Screen back) {
        var title = section == null
                ? Component.translatable("idlecinematics.settings.reset_all_confirm_title")
                : Component.translatable("idlecinematics.settings.reset_section_confirm_title", section.title());
        var message = section == null ? setting("reset_all_confirm_message") : setting("reset_section_confirm_message");
        if (section == SettingsSection.SCENES) message += " " + ui("reset_scenes_note");
        String explanation = message;
        var controller = new StickUi.Controller(() -> Map.of("heading", title.getString(), "message", explanation),
                Map.of(), Map.of("cancel", arg -> StickUi.close(client().screen), "reset", arg -> {
                    reset(section);
                    StickUi.close(client().screen);
                }));
        if (StickUi.openModal(new StickUi.Definition(title, NS + "options-confirm", NS + "options"),
                controller, new StickUi.WindowOptions(250, 116, 190, 100, false, false, StickUi.WindowTheme.INVENTORY))) {
            IdleOptions.track(client().screen);
        } else {
            // Keep the same draft behavior if the host cannot stack a modal.
            client().setScreen(new IdleResetConfirmScreen(confirmed -> {
                if (confirmed) reset(section);
                client().setScreen(back);
            }, title, Component.literal(explanation)));
        }
    }

    private void reset(SettingsSection section) {
        if (section == null) { draft.resetDefaults(); return; }
        switch (section) {
            case GENERAL -> draft.resetGeneralDefaults();
            case CAMERA -> draft.resetCameraDefaults();
            case SCENES -> draft.resetSceneDefaults();
            case HUD -> draft.resetHudDefaults();
            case PROFILES -> draft.resetProfileDefaults();
            case DEBUG -> draft.resetDebugDefaults();
            case HISTORY -> { }
        }
    }

    private record Numeric(DoubleSupplier value, BigDecimal min, BigDecimal max, BigDecimal step,
                           DoubleConsumer setter, String suffix) {
        void write(String raw) {
            double accepted = exactRangeValue(raw, min, max, step);
            setter.accept(accepted);
        }

        Map<String, String> view() {
            return Map.of("min", min.toPlainString(), "max", max.toPlainString(), "step", step.toPlainString(),
                    "value", BigDecimal.valueOf(value.getAsDouble()).setScale(6, RoundingMode.HALF_UP)
                            .stripTrailingZeros().toPlainString(), "suffix", suffix, "help", ui("slider_help"));
        }
    }

    private record Option(String key, Supplier<String> value, BooleanSupplier checked, Runnable change,
                          Numeric numeric) {
        Map<String, ?> view() {
            String name = setting(key), displayed = value.get();
            if (numeric != null) return Map.of("id", key, "label", name, "number", true, "range", numeric.view());
            return Map.of("id", key, "label", name, "value", displayed,
                    "checked", checked.getAsBoolean(), "number", false, "valueLabel", name + ": " + displayed);
        }
    }

    private final class Section {
        final Map<String, Option> options = new LinkedHashMap<>();
        Section(SettingsSection section) {
            switch (section) {
                case GENERAL -> {
                    toggle("enabled", () -> draft.enabled, value -> draft.enabled = value);
                    slider("timeout", () -> draft.timeoutSeconds, 5, 300, 1, value -> draft.timeoutSeconds = (int) value, "s");
                    toggle("countdown", () -> draft.countdownEnabled, value -> draft.countdownEnabled = value);
                    slider("countdown_seconds", () -> draft.countdownSeconds, 0, 10, 1, value -> draft.countdownSeconds = (int) value, "s");
                    toggle("focus_regain", () -> draft.exitOnFocusRegain, value -> draft.exitOnFocusRegain = value);
                    toggle("warning_sound", () -> draft.warningSound, value -> draft.warningSound = value);
                    slider("warning_volume", () -> draft.warningVolume * 100, 0, 100, 5, value -> draft.warningVolume = value / 100, "%");
                }
                case CAMERA -> {
                    choice("shot_mode", () -> draft.shotMode, ClientConfig.ShotMode.values(), value -> draft.shotMode = value);
                    slider("shot_duration", () -> draft.shotDurationSeconds, 5, 30, 1, value -> draft.shotDurationSeconds = (int) value, "s");
                    slider("speed", () -> draft.panSpeed, 0.1, 4, 0.1, value -> draft.panSpeed = value, "x");
                    slider("distance", () -> draft.cameraDistance, 0.6, 1.6, 0.1, value -> draft.cameraDistance = value, "x");
                    toggle("smoothing", () -> draft.smoothTransitions, value -> draft.smoothTransitions = value);
                    slider("transition", () -> draft.transitionIntensity, 0, 2, 0.1, value -> draft.transitionIntensity = value, "x");
                }
                case SCENES -> { /* Scene picker has a separate view. */ }
                case HUD -> {
                    toggle("hide_hud", () -> draft.hideHud, value -> draft.hideHud = value);
                    toggle("timer_title", () -> draft.showTimerTitle, value -> draft.showTimerTitle = value);
                    toggle("timer", () -> draft.showTimer, value -> draft.showTimer = value);
                    slider("hud_scale", () -> draft.hudScale, 0.5, 2, 0.1, value -> draft.hudScale = value, "x");
                    choice("hud_anchor", () -> draft.hudAnchor, ClientConfig.HudAnchor.values(), value -> draft.hudAnchor = value);
                }
                case DEBUG -> toggle("debug_preset", () -> draft.debug, value -> draft.debug = value);
                case PROFILES -> {
                    toggle("fps_profile", () -> draft.fpsCapEnabled, value -> draft.fpsCapEnabled = value);
                    slider("fps_cap", () -> draft.fpsCap, 10, 260, 5, value -> draft.fpsCap = (int) value, " fps");
                    toggle("maintain_rendering", () -> draft.maintainCinematicRendering,
                            value -> draft.maintainCinematicRendering = value);
                    toggle("render_distance_profile", () -> draft.renderDistanceEnabled, value -> draft.renderDistanceEnabled = value);
                    slider("render_distance", () -> draft.renderDistance, 2, 64, 1, value -> draft.renderDistance = (int) value, " chunks");
                    toggle("fov_profile", () -> draft.fovEnabled, value -> draft.fovEnabled = value);
                    slider("fov", () -> draft.fov, 30, 110, 1, value -> draft.fov = (int) value, "°");
                    toggle("audio_profile", () -> draft.audioEnabled, value -> draft.audioEnabled = value);
                    slider("volume", () -> draft.masterVolume * 100, 0, 100, 5, value -> draft.masterVolume = value / 100, "%");
                    choice("analysis_quality", () -> draft.analysisQuality, ClientConfig.AnalysisQuality.values(), value -> draft.analysisQuality = value);
                }
                case HISTORY -> { /* Read-only session data is rendered below. */ }
            }
        }

        void toggle(String key, BooleanSupplier getter, Consumer<Boolean> setter) {
            options.put(key, new Option(key, () -> Component.translatable(getter.getAsBoolean()
                    ? "options.on" : "options.off").getString(), getter, () -> setter.accept(!getter.getAsBoolean()), null));
        }

        void slider(String key, DoubleSupplier getter, double min, double max, double step,
                    DoubleConsumer setter, String suffix) {
            var numeric = new Numeric(getter, BigDecimal.valueOf(min), BigDecimal.valueOf(max),
                    BigDecimal.valueOf(step), setter, suffix);
            options.put(key, new Option(key, () -> "", () -> false, null, numeric));
        }

        <E extends Enum<E>> void choice(String key, Supplier<E> getter, E[] values, Consumer<E> setter) {
            options.put(key, new Option(key, () -> {
                String id = getter.get().name().toLowerCase(Locale.ROOT);
                return key.equals("hud_anchor") ? SceneSelectionScreen.titleCase(id) : tr("idlecinematics." + key + "." + id);
            }, () -> false, () -> setter.accept(values[(getter.get().ordinal() + 1) % values.length]), null));
        }

        void change(String arg) {
            var option = options.get(arg);
            if (option != null && option.change() != null) option.change().run();
        }

        Map<String, Consumer<String>> inputs() {
            Map<String, Consumer<String>> writers = new LinkedHashMap<>();
            for (var option : options.values())
                if (option.numeric() != null) writers.put(option.key(), option.numeric()::write);
            return Map.copyOf(writers);
        }
    }

    private static final java.util.regex.Pattern DECIMAL = java.util.regex.Pattern.compile("-?[0-9]{1,9}(?:\\.[0-9]{1,6})?");

    // Validate at the draft boundary independently of the client widget.
    static double exactRangeValue(String raw, BigDecimal min, BigDecimal max, BigDecimal step) {
        if (raw == null || raw.length() > 17 || !DECIMAL.matcher(raw).matches())
            throw new IllegalArgumentException("Invalid slider value");
        var value = new BigDecimal(raw);
        if (value.compareTo(min) < 0 || value.compareTo(max) > 0
                || value.subtract(min).remainder(step).signum() != 0)
            throw new IllegalArgumentException("Slider value is outside the configured steps");
        return value.doubleValue();
    }

    private void openSection(SettingsSection section) {
        var controls = new Section(section);
        boolean history = section == SettingsSection.HISTORY;
        var sessions = history ? AfkSessionHistory.read().stream().limit(10).map(session -> {
            String started = Instant.ofEpochMilli(session.startedAtEpochMs()).atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            long duration = session.durationSeconds();
            return String.format(Locale.ROOT, "%s  ·  %02d:%02d:%02d", started, duration / 3600,
                    duration / 60 % 60, duration % 60);
        }).toList() : List.of();
        var page = screen("options-section", "idlecinematics.settings.title", hub, () -> Map.of(
                "heading", section.title().getString(), "history", history, "sessions", sessions,
                "options", controls.options.values().stream().map(Option::view).toList()),
                controls.inputs(), Map.of("change", controls::change, "reset", arg -> {
                    if (!history) confirm(section, client().screen);
                }, "back", arg -> client().setScreen(hub)));
        client().setScreen(page);
    }

    private void openScenes() {
        SceneSelectionScreen.migrateLegacyPoolChoices(draft);
        var scenes = new Scenes();
        client().setScreen(screen("options-scenes", "idlecinematics.settings.scene_selection", hub, scenes::view,
                Map.of("query", scenes::search), Map.of("toggle", scenes::toggle, "group", scenes::toggleGroup,
                        "previous", arg -> scenes.page = Math.max(0, scenes.page - 1),
                        "next", arg -> { if ((scenes.page + 1) * PAGE_SIZE < scenes.matches().size()) scenes.page++; },
                        "reset", arg -> confirm(SettingsSection.SCENES, client().screen),
                        "back", arg -> client().setScreen(hub))));
    }

    private final class Scenes {
        final List<CinematicPreset> presets = List.copyOf(ShotRegistry.active().presets());
        final Map<String, List<String>> groups = new LinkedHashMap<>();
        String query = "";
        int page;

        Scenes() {
            for (var preset : presets) groups.computeIfAbsent(group(preset), key -> new ArrayList<>())
                    .add(preset.id().toString());
        }

        String group(CinematicPreset preset) { return SceneSelectionScreen.sceneGroup(preset.pool()); }
        List<CinematicPreset> matches() {
            return presets.stream().filter(preset -> SceneSelectionScreen.matchesSearch(preset, group(preset), query)).toList();
        }
        void search(String value) { query = value; page = 0; }

        void toggle(String id) {
            if (shown(matches()).stream().anyMatch(preset -> preset.id().toString().equals(id)))
                draft.setSceneEnabled(id, !draft.sceneEnabled(id));
        }

        void toggleGroup(String id) {
            var members = groups.get(id);
            if (members != null && shown(matches()).stream().anyMatch(preset -> group(preset).equals(id))) {
                boolean next = !members.stream().allMatch(draft::sceneEnabled);
                members.forEach(member -> draft.setSceneEnabled(member, next));
            }
        }

        List<CinematicPreset> shown(List<CinematicPreset> matches) {
            int from = Math.min(page * PAGE_SIZE, matches.size());
            return matches.subList(from, Math.min(from + PAGE_SIZE, matches.size()));
        }

        Map<String, ?> view() {
            var matches = matches();
            var shown = shown(matches);
            var activeGroups = shown.stream().map(this::group).distinct().map(id -> Map.of(
                    "id", id, "label", SceneSelectionScreen.titleCase(id),
                    "checked", groups.get(id).stream().allMatch(draft::sceneEnabled),
                    "caption", Component.translatable("idlecinematics.stick.group_toggle",
                            SceneSelectionScreen.titleCase(id)).getString())).toList();
            var rows = shown.stream().map(preset -> Map.of("id", preset.id().toString(),
                    "group", SceneSelectionScreen.titleCase(group(preset)),
                    "title", SceneSelectionScreen.sceneName(preset).getString(),
                    "checked", draft.sceneEnabled(preset.id().toString()))).toList();
            return Map.of("query", query, "rows", rows, "groups", activeGroups, "previous", page > 0,
                    "next", (page + 1) * PAGE_SIZE < matches.size(),
                    "page", Component.translatable("idlecinematics.stick.results", matches.isEmpty() ? 0 : page + 1,
                            (matches.size() + PAGE_SIZE - 1) / PAGE_SIZE, matches.size()).getString());
        }
    }
}
