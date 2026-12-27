package qoby.compass_hud.adapter;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.waypoint.View;

import java.io.File;
import java.util.Arrays;

/** 1.14 - 1.15.2. */
public final class Era {
	/** 1.15 passes a matrix around instead of keeping the camera in OpenGL. */
	private static final boolean CAMERA_IN_OPENGL = Arrays.stream(GameRenderer.class.getMethods())
			.anyMatch(method -> Arrays.equals(method.getParameterTypes(), new Class<?>[]{float.class, long.class}));

	private Era() {
	}

	static String dimension() {
		return DimensionType.getName(Minecraft.getInstance().level.getDimension().getType()).toString();
	}

	static File worldFolder(MinecraftServer server) {
		return new File(Minecraft.getInstance().gameDirectory, "saves/" + server.getLevelIdName());
	}

	public static void capture() {
		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		Vec3 at = camera.getPosition();
		float[] projection = new float[16];
		GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, projection);
		if (CAMERA_IN_OPENGL) {
			float[] modelView = new float[16];
			GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, modelView);
			CompassHud.worldDrawn(new View(at.x, at.y, at.z, projection, modelView));
		} else {
			CompassHud.worldDrawn(View.facing(at.x, at.y, at.z, projection, camera.getYRot(), camera.getXRot()));
		}
	}
}
