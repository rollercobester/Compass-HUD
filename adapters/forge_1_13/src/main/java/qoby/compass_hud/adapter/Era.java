package qoby.compass_hud.adapter;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.eventbus.api.Event;
import org.lwjgl.opengl.GL11;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.waypoint.Target;
import qoby.compass_hud.waypoint.View;

import java.io.File;
import java.lang.reflect.Method;

/** 1.13.2 - 1.15.2. The camera and line of sight changed in 1.14, so 1.13.2's are looked up by their runtime names. */
final class Era {
	static final boolean BEFORE_1_14 = !has(HitResult.class, "func_216347_e");
	private static final boolean HAS_POSE_STACK = has(RenderWorldLastEvent.class, "getMatrixStack");

	private Era() {
	}

	private static boolean has(Class<?> type, String method) {
		for (Method candidate : type.getMethods()) {
			if (candidate.getName().equals(method)) {
				return true;
			}
		}
		return false;
	}

	// These two return classes that were renamed in 1.14, but are called the same themselves.

	static Object screen() {
		try {
			return Minecraft.class.getField("field_71462_r").get(Minecraft.getInstance());
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to find the open screen", e);
		}
	}

	static Object connection() {
		try {
			return Minecraft.class.getMethod("func_147114_u").invoke(Minecraft.getInstance());
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to find the connection", e);
		}
	}

	/** It moved in one of the Forge versions for 1.14. */
	@SuppressWarnings("unchecked")
	static Class<Event> tickEvent() {
		for (String place : new String[]{"event", "fml.common.gameevent"}) {
			try {
				return (Class<Event>) Class.forName("net.minecraftforge." + place + ".TickEvent$ClientTickEvent");
			} catch (ClassNotFoundException e) {
				// Try the next.
			}
		}
		throw new IllegalStateException("Unable to tell when the game ticks");
	}

	static String dimension() {
		return DimensionType.getName(Minecraft.getInstance().getCameraEntity().level.getDimension().getType()).toString();
	}

	static File worldFolder(MinecraftServer server) {
		return new File(Minecraft.getInstance().gameDirectory, "saves/" + server.getLevelIdName());
	}

	/** Before 1.15 the camera is in OpenGL with the projection, relative to its entity until 1.14. */
	static void capture(float partialTick) {
		float[] projection = new float[16];
		float[] modelView = new float[16];
		GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, projection);
		GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, modelView);
		Minecraft minecraft = Minecraft.getInstance();
		if (BEFORE_1_14) {
			Entity entity = minecraft.getCameraEntity();
			CompassHud.worldDrawn(new View(
					entity.xOld + (entity.x - entity.xOld) * partialTick,
					entity.yOld + (entity.y - entity.yOld) * partialTick,
					entity.zOld + (entity.z - entity.zOld) * partialTick, projection, modelView));
			return;
		}
		Camera camera = minecraft.gameRenderer.getMainCamera();
		Vec3 at = camera.getPosition();
		CompassHud.worldDrawn(HAS_POSE_STACK
				? View.facing(at.x, at.y, at.z, projection, camera.getYRot(), camera.getXRot())
				: new View(at.x, at.y, at.z, projection, modelView));
	}

	/** Null from 1.14, where Game does this. */
	static Target lookingAt(float partialTick) {
		if (!BEFORE_1_14) {
			return null;
		}
		Minecraft minecraft = Minecraft.getInstance();
		Entity entity = minecraft.getCameraEntity();
		double distance = minecraft.gameRenderer.getRenderDistance();
		try {
			Class<?> fluids = Class.forName("net.minecraft.util.math.RayTraceFluidMode");
			Object hit = Entity.class.getMethod("func_174822_a", double.class, float.class, fluids)
					.invoke(entity, distance, partialTick, fluids.getEnumConstants()[0]);
			// With nothing in sight this can also be the last block of air it went through.
			if (hit == null || !"BLOCK".equals(((Enum<?>) HitResult.class.getField("field_72313_a").get(hit)).name())) {
				Vec3 end = entity.getEyePosition(partialTick).add(entity.getViewVector(partialTick).scale(distance));
				return Target.air(end.x, end.y, end.z);
			}
			Vec3 at = (Vec3) HitResult.class.getField("field_72307_f").get(hit);
			Enum<?> side = (Enum<?>) HitResult.class.getField("field_178784_b").get(hit);
			return Target.side(at.x, at.y, at.z, side.ordinal());
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to find what the player is looking at", e);
		}
	}
}
