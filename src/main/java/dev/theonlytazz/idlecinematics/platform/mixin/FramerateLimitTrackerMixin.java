package dev.theonlytazz.idlecinematics.platform.mixin;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import dev.theonlytazz.idlecinematics.client.ClientRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevents vanilla's inactive-window limiter from overriding an explicitly requested cinematic frame rate. */
@Mixin(FramerateLimitTracker.class)
abstract class FramerateLimitTrackerMixin {
    @Inject(method = "getThrottleReason", at = @At("HEAD"), cancellable = true)
    private void idlecinematics$maintainCinematicRendering(
            CallbackInfoReturnable<FramerateLimitTracker.FramerateThrottleReason> callback) {
        if (ClientRuntime.cinematicRenderDecision().maintainEveryFrame()) {
            callback.setReturnValue(FramerateLimitTracker.FramerateThrottleReason.NONE);
        }
    }
}
