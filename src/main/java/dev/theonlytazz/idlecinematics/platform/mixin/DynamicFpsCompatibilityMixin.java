package dev.theonlytazz.idlecinematics.platform.mixin;

import dev.theonlytazz.idlecinematics.client.ClientRuntime;
import dev.theonlytazz.idlecinematics.client.render.RenderCompatibilityMonitor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Optional, fail-open bridge for Dynamic FPS, which currently exposes no public NeoForge suspension API. */
@Pseudo
@Mixin(targets = "dynamic_fps.impl.DynamicFPSMod", remap = false)
abstract class DynamicFpsCompatibilityMixin {
    @Inject(method = "checkForRender()Z", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void idlecinematics$renderCinematicFrame(CallbackInfoReturnable<Boolean> callback) {
        RenderCompatibilityMonitor.observeDynamicFpsHook();
        if (ClientRuntime.cinematicRenderDecision().maintainEveryFrame()) callback.setReturnValue(true);
    }

    @Inject(method = "targetFrameRate()I", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void idlecinematics$useCinematicLimit(CallbackInfoReturnable<Integer> callback) {
        RenderCompatibilityMonitor.observeDynamicFpsHook();
        var decision = ClientRuntime.cinematicRenderDecision();
        if (decision.maintainEveryFrame()) callback.setReturnValue(decision.effectiveFpsLimit());
    }
}
