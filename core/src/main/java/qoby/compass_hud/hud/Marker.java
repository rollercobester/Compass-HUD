package qoby.compass_hud.hud;

/** A waypoint on the compass. */
public final class Marker {
	/** Degrees clockwise from north, any range. */
	final double bearing;
	final int rgb;

	public Marker(double bearing, int rgb) {
		this.bearing = bearing;
		this.rgb = rgb;
	}
}
