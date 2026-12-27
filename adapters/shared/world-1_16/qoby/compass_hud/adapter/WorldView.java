package qoby.compass_hud.adapter;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.waypoint.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 1.16 - 1.20.6: the projection the world was drawn with has everything in it but the camera's place
 * and angles. It is kept in OpenGL until 1.16.5 and in RenderSystem from 1.17. The matrix class changed
 * in 1.19.3, so it is not named here.
 */
public final class WorldView {
	private static final Method PROJECTION = projectionGetter();

	private WorldView() {
	}

	/** Call while the world's projection is in use. */
	public static void capture() {
		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		Vec3 at = camera.getPosition();
		CompassHud.worldDrawn(View.facing(at.x, at.y, at.z, projection(), camera.getYRot(), camera.getXRot()));
	}

	private static float[] projection() {
		float[] values = new float[16];
		if (PROJECTION == null) {
			GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, values);
			return values;
		}
		try {
			Object matrix = PROJECTION.invoke(null);
			Method get = find(matrix.getClass(), "get", float[].class);
			if (get != null) {
				get.invoke(matrix, (Object) values);
				return values;
			}
			// Minecraft's own class: sixteen numbers, row by row.
			int i = 0;
			for (Field field : matrix.getClass().getDeclaredFields()) {
				if (field.getType() == float.class && !Modifier.isStatic(field.getModifiers())) {
					field.setAccessible(true);
					values[i % 4 * 4 + i / 4] = field.getFloat(matrix);
					i++;
				}
			}
			return values;
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to read the world's projection", e);
		}
	}

	/** Null until 1.16.5. Forge renames it from 1.17 to 1.19.2, and again until 1.19.4. */
	private static Method projectionGetter() {
		for (String name : new String[]{"getProjectionMatrix", "m_157192_", "m_253262_"}) {
			Method getter = find(RenderSystem.class, name);
			if (getter != null) {
				return getter;
			}
		}
		return null;
	}

	private static Method find(Class<?> type, String name, Class<?>... parameters) {
		try {
			return type.getMethod(name, parameters);
		} catch (NoSuchMethodException e) {
			return null;
		}
	}
}
