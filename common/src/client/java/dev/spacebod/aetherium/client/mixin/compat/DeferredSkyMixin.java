package dev.spacebod.aetherium.client.mixin.compat;

import dev.spacebod.aetherium.shaders.engine.ShaderPackEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A sky drawn after the terrain uses pipelines of its own, which no pack program replaces; while a pack draws the world
 * the sky stays before the terrain, in vanilla's pipelines.
 */
@Pseudo
@Mixin(targets = "org.polyfrost.polydium.client.perf.SkyFarPlane", remap = false)
abstract class DeferredSkyMixin {
	@Inject(method = "canDefer", at = @At("HEAD"), cancellable = true, require = 0)
	private static void aetherium$skyBeforeTerrainUnderPack(CallbackInfoReturnable<Boolean> cir) {
		if (ShaderPackEngine.get().worldActive()) {
			cir.setReturnValue(false);
		}
	}
}
