package qoby.compass_hud.waypoint;

/**
 * The camera the game drew the world with this frame, to find the place on the screen of something in
 * the world. It is made from the game's own matrices, so walking, sprinting, zooming and anything else
 * that moves the picture is already in it. Matrices are 4 by 4, column by column like OpenGL.
 */
public final class View {
	private static final double BEHIND = 0.05;

	/** What the matrices are relative to: the camera, or the entity it belongs to. */
	final double x;
	final double y;
	final double z;
	/** From a place in the world to one on the screen. */
	private final double[] toScreen = new double[16];
	/** How much half the screen's height is of what is one block away. */
	private final double zoom;
	/** The camera, relative to x, y and z. */
	private final double[] eye = new double[3];

	public View(double x, double y, double z, float[] projection, float[] modelView) {
		this.x = x;
		this.y = y;
		this.z = z;
		zoom = projection[5];
		for (int column = 0; column < 4; column++) {
			for (int row = 0; row < 4; row++) {
				for (int i = 0; i < 4; i++) {
					toScreen[column * 4 + row] += (double) projection[i * 4 + row] * modelView[column * 4 + i];
				}
			}
		}
		for (int i = 0; i < 3; i++) {
			for (int row = 0; row < 3; row++) {
				eye[i] -= modelView[i * 4 + row] * modelView[12 + row];
			}
		}
	}

	/**
	 * For versions that keep the camera's angles out of the matrix.
	 *
	 * @param yaw Minecraft's yaw, where 0 is south and 90 is west
	 * @param pitch where 90 is straight down
	 */
	public static View facing(double x, double y, double z, float[] projection, double yaw, double pitch) {
		double sinYaw = Math.sin(Math.toRadians(yaw));
		double cosYaw = Math.cos(Math.toRadians(yaw));
		double sinPitch = Math.sin(Math.toRadians(pitch));
		double cosPitch = Math.cos(Math.toRadians(pitch));
		return new View(x, y, z, projection, new float[]{
				(float) -cosYaw, (float) (-sinYaw * sinPitch), (float) (sinYaw * cosPitch), 0,
				0, (float) cosPitch, (float) sinPitch, 0,
				(float) -sinYaw, (float) (cosYaw * sinPitch), (float) (-cosYaw * cosPitch), 0,
				0, 0, 0, 1});
	}

	/** Degrees clockwise from north. */
	double bearing(double toX, double toZ) {
		return Math.toDegrees(Math.atan2(toX - x, z - toZ));
	}

	Projected project(double toX, double toY, double toZ, int width, int height) {
		double dx = toX - x;
		double dy = toY - y;
		double dz = toZ - z;
		double depth = row(3, dx, dy, dz);
		double fromCenterX = row(0, dx, dy, dz) / depth * width / 2;
		double fromCenterY = -row(1, dx, dy, dz) / depth * height / 2;
		double ex = dx - eye[0];
		double ey = dy - eye[1];
		double ez = dz - eye[2];
		return new Projected(fromCenterX, fromCenterY, Math.sqrt(ex * ex + ey * ey + ez * ez), zoom, depth > BEHIND,
				width, height);
	}

	private double row(int row, double dx, double dy, double dz) {
		return toScreen[row] * dx + toScreen[4 + row] * dy + toScreen[8 + row] * dz + toScreen[12 + row];
	}

	static final class Projected {
		final double x;
		final double y;
		/** In blocks. */
		final double distance;
		/** Degrees away from the middle of the screen. */
		final double angle;
		/** Screen pixels away from the middle of the screen. */
		final double offCenter;
		final boolean visible;

		private Projected(double fromCenterX, double fromCenterY, double distance, double zoom, boolean inFront,
				int width, int height) {
			x = width / 2.0 + fromCenterX;
			y = height / 2.0 + fromCenterY;
			this.distance = distance;
			offCenter = Math.sqrt(fromCenterX * fromCenterX + fromCenterY * fromCenterY);
			angle = Math.toDegrees(Math.atan(offCenter / (height / 2.0 * zoom)));
			visible = inFront && x >= 0 && x < width && y >= 0 && y < height;
		}
	}
}
