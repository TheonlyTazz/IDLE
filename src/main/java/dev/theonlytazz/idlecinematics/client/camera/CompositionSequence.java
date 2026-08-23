package dev.theonlytazz.idlecinematics.client.camera;

import dev.theonlytazz.idlecinematics.api.CameraMotion;
import dev.theonlytazz.idlecinematics.api.CinematicRigState;
import java.util.List;
import java.util.Objects;

/** Reusable normalized composition keyframes for bounded, multi-stage camera moves. */
public final class CompositionSequence implements CameraMotion {
    private final List<Keyframe> keyframes;

    public CompositionSequence(List<Keyframe> keyframes) {
        Objects.requireNonNull(keyframes, "keyframes");
        if (keyframes.size() < 2) throw new IllegalArgumentException("A composition sequence needs at least two keyframes");
        double previous = -1.0;
        for (Keyframe keyframe : keyframes) {
            if (keyframe.progress() <= previous) throw new IllegalArgumentException("Keyframe progress must be strictly increasing");
            previous = keyframe.progress();
        }
        if (keyframes.getFirst().progress() != 0.0 || keyframes.getLast().progress() != 1.0)
            throw new IllegalArgumentException("Composition sequences must span progress 0 through 1");
        this.keyframes = List.copyOf(keyframes);
    }

    @Override public CinematicRigState sample(double progress, double elapsedSeconds) {
        double bounded = Math.max(0.0, Math.min(1.0, Double.isFinite(progress) ? progress : 0.0));
        for (int index = 1; index < keyframes.size(); index++) {
            Keyframe end = keyframes.get(index);
            if (bounded <= end.progress()) {
                Keyframe start = keyframes.get(index - 1);
                double local = (bounded - start.progress()) / (end.progress() - start.progress());
                double eased = local * local * (3.0 - 2.0 * local);
                return RigTransitions.blend(start.state(), end.state(), eased);
            }
        }
        return keyframes.getLast().state();
    }

    public record Keyframe(double progress, CinematicRigState state) {
        public Keyframe {
            if (!Double.isFinite(progress) || progress < 0.0 || progress > 1.0)
                throw new IllegalArgumentException("Keyframe progress must be finite and between 0 and 1");
            Objects.requireNonNull(state, "state");
        }
    }
}
