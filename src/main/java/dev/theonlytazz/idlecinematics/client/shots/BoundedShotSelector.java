package dev.theonlytazz.idlecinematics.client.shots;

import java.util.Objects;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class BoundedShotSelector {
    private BoundedShotSelector() {}

    public static <T> T choose(int attempts, Supplier<T> candidates, Predicate<T> validator, Supplier<T> fallback) {
        Objects.requireNonNull(candidates, "candidates"); Objects.requireNonNull(validator, "validator"); Objects.requireNonNull(fallback, "fallback");
        for (int index = 0; index < Math.max(0, attempts); index++) {
            T candidate = candidates.get();
            if (validator.test(candidate)) return candidate;
        }
        return fallback.get();
    }

    public static <T, R> Selection<T, R> chooseDetailed(int attempts, Supplier<T> candidates,
                                                        Function<T, Validation<R>> validator, Supplier<T> fallback) {
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(validator, "validator");
        Objects.requireNonNull(fallback, "fallback");
        Map<R, Integer> rejectionCounts = new LinkedHashMap<>();
        int boundedAttempts = Math.max(0, attempts);
        for (int index = 0; index < boundedAttempts; index++) {
            T candidate = candidates.get();
            Validation<R> validation = Objects.requireNonNull(validator.apply(candidate), "validation");
            if (validation.accepted()) return new Selection<>(candidate, index + 1, false, rejectionCounts);
            for (R reason : validation.reasons()) rejectionCounts.merge(reason, 1, Integer::sum);
        }
        return new Selection<>(fallback.get(), boundedAttempts, true, rejectionCounts);
    }

    public record Validation<R>(boolean accepted, Set<R> reasons) {
        public Validation { reasons = Set.copyOf(reasons); }
        public static <R> Validation<R> accept() { return new Validation<>(true, Set.of()); }
        public static <R> Validation<R> rejected(Set<R> reasons) {
            if (reasons.isEmpty()) throw new IllegalArgumentException("A rejected candidate needs a reason");
            return new Validation<>(false, reasons);
        }
    }

    public record Selection<T, R>(T value, int attempts, boolean fallbackUsed, Map<R, Integer> rejectionCounts) {
        public Selection { rejectionCounts = Map.copyOf(rejectionCounts); }
    }
}
