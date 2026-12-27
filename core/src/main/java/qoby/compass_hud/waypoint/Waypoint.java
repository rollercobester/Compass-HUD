package qoby.compass_hud.waypoint;

/** One marked side of a block, or a spot in the air. */
public final class Waypoint {
	final Target place;
	final String dimension;
	int rgb;
	/** Empty if it has none. */
	String name = "";

	Waypoint(Target place, String dimension, int rgb) {
		this.place = place;
		this.dimension = dimension;
		this.rgb = rgb;
	}
}
