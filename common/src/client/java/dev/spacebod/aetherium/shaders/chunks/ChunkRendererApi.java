package dev.spacebod.aetherium.shaders.chunks;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.CoordinateSectionVisitor;
import net.caffeinemc.mods.sodium.client.render.chunk.tree.RemovableMultiForest;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The chunk renderer calls whose signature differs between the versions the mod metadata accepts. Each is looked up by
 * its own shape, never by version number: they did not all change in the same release.
 */
public final class ChunkRendererApi {
	private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();

	/** (tree, visitor, viewport, distance, spherical); the older call has no last argument. */
	private static final MethodHandle TRAVERSE = either(RemovableMultiForest.class, "traverse",
			MethodType.methodType(void.class, CoordinateSectionVisitor.class, Viewport.class, float.class, boolean.class));

	/** (uniforms, matrices, fog, camera); the older call has no last argument. */
	private static final MethodHandle UPDATE = either(UniformBufferManager.class, "update",
			MethodType.methodType(void.class, ChunkRenderMatrices.class, FogParameters.class, CameraTransform.class));

	/**
	 * Whether a region's draw constants hold its origin relative to the camera's whole block only, the rest of the camera
	 * position being in the renderer's uniforms. Older versions, whose uniforms take no camera, put both in the constants.
	 */
	private static final boolean SPLIT_CAMERA = uniformsTakeCamera();

	private ChunkRendererApi() {
	}

	/** Walks the sections with geometry within {@code distance} blocks horizontally. */
	public static void traverse(RemovableMultiForest tree, CoordinateSectionVisitor visitor, Viewport viewport, float distance) {
		try {
			TRAVERSE.invokeExact(tree, visitor, viewport, distance, false);
		} catch (Throwable e) {
			throw rethrow(e);
		}
	}

	/** Writes this frame's terrain uniforms, unless they have been written already. */
	public static void update(UniformBufferManager uniforms, ChunkRenderMatrices matrices, FogParameters fog, CameraTransform camera) {
		try {
			UPDATE.invokeExact(uniforms, matrices, fog, camera);
		} catch (Throwable e) {
			throw rethrow(e);
		}
	}

	/**
	 * What to subtract from a position built on a region's draw constants to make it camera-relative: the part of the
	 * camera position the constants lack, in the renderer's own split (towards zero, not down). Zero when they lack none.
	 */
	public static Vector3f cameraOffset() {
		if (!SPLIT_CAMERA) {
			return new Vector3f();
		}
		Vec3 pos = Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState.pos;
		CameraTransform camera = new CameraTransform(pos.x, pos.y, pos.z);
		return new Vector3f(camera.fracX, camera.fracY, camera.fracZ);
	}

	private static boolean uniformsTakeCamera() {
		try {
			UniformBufferManager.class.getMethod("update", ChunkRenderMatrices.class, FogParameters.class, CameraTransform.class);
			return true;
		} catch (NoSuchMethodException e) {
			return false;
		}
	}

	/** The method with {@code type}, or else the one without its last parameter, adapted to be called with {@code type}. */
	private static MethodHandle either(Class<?> owner, String name, MethodType type) {
		int last = type.parameterCount() - 1;
		try {
			return LOOKUP.findVirtual(owner, name, type);
		} catch (NoSuchMethodException e) {
			try {
				MethodHandle older = LOOKUP.findVirtual(owner, name, type.dropParameterTypes(last, last + 1));
				// + 1: the handle's first parameter is the receiver.
				return MethodHandles.dropArguments(older, last + 1, type.parameterType(last));
			} catch (ReflectiveOperationException missing) {
				throw new IllegalStateException("unsupported chunk renderer version: " + owner.getName() + "." + name, missing);
			}
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	private static RuntimeException rethrow(Throwable e) {
		if (e instanceof Error error) {
			throw error;
		}
		return e instanceof RuntimeException runtime ? runtime : new IllegalStateException(e);
	}
}
