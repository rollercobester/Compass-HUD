package qoby.compass_hud.adapter;

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.waypoint.View;

/** 1.20.5 - 1.21.11: both matrices the world is drawn with are handed to LevelRenderer. */
public final class WorldView {
	private static float[] modelView;
	private static float[] projection;

	private WorldView() {
	}

	public static void modelView(Matrix4f matrix) {
		modelView = matrix.get(new float[16]);
		publish();
	}

	public static void projection(Matrix4f matrix) {
		projection = matrix.get(new float[16]);
		publish();
	}

	private static void publish() {
		if (modelView != null && projection != null) {
			Vec3 at = Era.cameraPosition();
			CompassHud.worldDrawn(new View(at.x, at.y, at.z, projection, modelView));
			modelView = null;
			projection = null;
		}
	}
}
