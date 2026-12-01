package dev.spacebod.aetherium.client.mixin.shaders;

import com.mojang.renderpearl.api.commands.RenderPass;
import dev.spacebod.aetherium.shaders.engine.EntityPhases;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The translucent entity phases go with the solid entities, before the deferred passes ({@link EntityPhases}). Drawn from
 * inside the solid phase, into the pass it was given: around it, another mod may have closed the level's pass and opened
 * a new one for the features.
 */
@Mixin(FeatureRenderDispatcher.PreparedFrame.class)
abstract class PreparedFrameMixin {
	@Inject(method = "executeSolid", at = @At("TAIL"))
	private void aetherium$entitiesTogether(RenderPass renderPass, CallbackInfo ci) {
		EntityPhases.afterSolid((FeatureRenderDispatcher.PreparedFrame) (Object) this, renderPass);
	}
}
