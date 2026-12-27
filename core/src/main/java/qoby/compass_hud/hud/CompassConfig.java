package qoby.compass_hud.hud;

import qoby.compass_hud.Controls;

/** Everything in config/compass-hud.json. Kept short on purpose; the rest of the look is fixed in Compass. */
public final class CompassConfig {
	private static final String DEFAULT_WAYPOINT_KEY = "key.mouse.middle";

	/** The strip at the top. Waypoints still show in the world without it. */
	public boolean enabled = true;
	/** Shows waypoints, on the strip and in the world. Without them, waypointKey does nothing. */
	public boolean waypoints = true;
	/** Size of everything but the strip's width. 1, the smallest, is half of Minecraft's GUI scale. */
	public double size = 1;
	/** Fraction of the screen the strip spans. */
	public double width = 0.4;
	/** Gap above the center tick, in the same units as the sizes in Compass. */
	public double distanceFromTop = 0;
	public double opacity = 1;
	/** Places waypoints and opens their menu. See KeyInput for the names. */
	public String waypointKey = DEFAULT_WAYPOINT_KEY;
	public String toggleCompassKey = Controls.NOT_SET;
	public String toggleWaypointsKey = Controls.NOT_SET;

	/** Pulls hand-edited values back into a range that can be drawn. */
	public void validate() {
		size = clamp(size, 1, 8);
		width = clamp(width, 0.3, 1);
		distanceFromTop = clamp(distanceFromTop, 0, 1000);
		opacity = clamp(opacity, 0, 1);
		if (waypointKey == null) {
			waypointKey = DEFAULT_WAYPOINT_KEY;
		}
		if (toggleCompassKey == null) {
			toggleCompassKey = Controls.NOT_SET;
		}
		if (toggleWaypointsKey == null) {
			toggleWaypointsKey = Controls.NOT_SET;
		}
	}

	private static double clamp(double value, double min, double max) {
		// Written so NaN becomes min.
		return value >= min ? Math.min(value, max) : min;
	}
}
