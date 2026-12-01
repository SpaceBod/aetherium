package dev.spacebod.aetherium.client.mixin.shaders;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import dev.spacebod.aetherium.shaders.engine.ShaderPackEngine;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Aetherium Shaders: inside a gbuffer pass, every vanilla pipeline is swapped for the pack program assigned to it
 * (or for itself widened to the pack's attachments), and a pack program gets its uniform block and samplers once bound.
 *
 * <p>One vanilla pipeline can become different programs from one draw to the next (block entities, shadow-only casters),
 * so the swap has to come before anything that skips binding the pipeline already bound: such a check must compare the
 * swapped pipelines. The priority puts this wrapper outside another mod's wrapper around the same method.
 */
@Mixin(value = FrontendRenderPass.class, priority = 1500)
abstract class PipelineSwapMixin {
	@WrapMethod(method = "setPipeline")
	private void aetherium$swapPipeline(CompiledRenderPipeline pipeline, Operation<Void> original) {
		ShaderPackEngine engine = ShaderPackEngine.get();
		CompiledRenderPipeline swapped = engine.substitute(pipeline);
		original.call(swapped);
		// Also when the bind itself was skipped: the engine keeps track of what each bind may write.
		engine.afterSetPipeline((RenderPass) (Object) this, swapped);
	}
}
