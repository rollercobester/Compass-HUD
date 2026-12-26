package qoby.compass_hud.hud;

/** Everything in config/compass-hud.json. Kept short on purpose; the rest of the look is fixed in Compass. */
public final class CompassConfig {
	public boolean enabled = true;
	/** Size of everything but the strip's width. 1 is half of Minecraft's GUI scale. */
	public double size = 1;
	/** Fraction of the screen the strip spans. */
	public double width = 1.0 / 3.0;
	/** Gap above the center tick, in the same units as the sizes in Compass. */
	public double distanceFromTop = 0;
	public double opacity = 1;

	/** Pulls hand-edited values back into a range that can be drawn. */
	public void validate() {
		size = clamp(size, 0.1, 8);
		width = clamp(width, 0.05, 1);
		distanceFromTop = clamp(distanceFromTop, 0, 1000);
		opacity = clamp(opacity, 0, 1);
	}

	private static double clamp(double value, double min, double max) {
		// Written so NaN becomes min.
		return value >= min ? Math.min(value, max) : min;
	}
}
