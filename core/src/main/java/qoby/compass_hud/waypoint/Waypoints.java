package qoby.compass_hud.waypoint;

import qoby.compass_hud.hud.Compass;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.Glyph;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.hud.Marker;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The player's waypoints. Each world and server has its own, and nothing is sent to the server.
 * The icons in the world stay faint until looked at, so they do not get in the way.
 */
public final class Waypoints {
	/** How far from the middle of the icon still counts as aiming at it, in the units Compass uses. */
	private static final double AIM_RADIUS = Glyph.WIDTH / 2.0 + 6;

	/** From the middle of the icon to the top of its name, in the same units. */
	private static final int NAME_BELOW = 6;

	// Distances are in blocks and angles in degrees.
	/** Where dimming with distance start and end. */
	private static final double NEAR = 16;
	private static final double FAR = 256;
	private static final double FAR_OPACITY = 0.6;

	/** The icon is gone by the time the player stands on the waypoint. */
	private static final double GONE = 1;
	private static final double ARRIVING = 4.5;

	private static final double AIMED_ANGLE = 4;
	private static final double ASIDE_ANGLE = 30;
	private static final double AIMED_OPACITY = 0.9;
	private static final double ASIDE_OPACITY = 0.2;

	private final List<Waypoint> waypoints = new ArrayList<>();
	private WeakReference<Object> session = new WeakReference<>(null);
	/** Null if there is no telling which server this is. */
	private WaypointFile file;
	private boolean edited;

	/**
	 * Switches to the waypoints of the world or server the player is in.
	 *
	 * @param session another object each time the player joins one
	 * @param file only asked for then
	 */
	public void enter(Object session, Supplier<WaypointFile> file) {
		if (this.session.get() != session) {
			saveEdits();
			this.session = new WeakReference<>(session);
			this.file = file.get();
			waypoints.clear();
			if (this.file != null) {
				waypoints.addAll(this.file.load());
			}
		}
	}

	public void place(Target target, String dimension) {
		waypoints.add(new Waypoint(target, dimension, Colors.unused(waypoints)));
		save();
	}

	public void remove(Waypoint waypoint) {
		waypoints.remove(waypoint);
		save();
	}

	List<Waypoint> all() {
		return waypoints;
	}

	/** Called for every letter and every step of a slider, so these wait for saveEdits(). */
	public void edited() {
		edited = true;
	}

	/** Called once the menu is closed. */
	public void saveEdits() {
		if (edited) {
			save();
		}
	}

	private void save() {
		edited = false;
		if (file != null) {
			file.save(waypoints);
		}
	}

	/**
	 * The waypoint the player is aiming at, or null.
	 *
	 * @param target what the player is looking at
	 */
	public Waypoint aimedAt(HudCanvas canvas, View view, Target target, String dimension, CompassConfig config) {
		int unit = Compass.unit(canvas, config);
		Waypoint aimed = null;
		double closest = Double.MAX_VALUE;
		for (Waypoint waypoint : in(dimension)) {
			View.Projected at = project(canvas, view, waypoint);
			boolean sameSide = waypoint.place.isSameSide(target);
			double off = sameSide ? 0 : at.offCenter;
			if ((sameSide || at.visible && off <= AIM_RADIUS * unit) && off < closest) {
				aimed = waypoint;
				closest = off;
			}
		}
		return aimed;
	}

	/** What the compass should show. */
	public List<Marker> markers(View view, String dimension) {
		List<Marker> markers = new ArrayList<>();
		for (Waypoint waypoint : in(dimension)) {
			markers.add(new Marker(view.bearing(waypoint.place.x, waypoint.place.z), waypoint.rgb));
		}
		return markers;
	}

	/** Draws the icons over the world. */
	public void render(HudCanvas canvas, View view, String dimension, CompassConfig config) {
		int unit = Compass.unit(canvas, config);
		for (Waypoint waypoint : in(dimension)) {
			View.Projected at = project(canvas, view, waypoint);
			if (at.visible) {
				int color = (int) Math.round(255 * opacity(at) * config.opacity) << 24 | waypoint.rgb;
				// Whole pixels, so the icon and the name move as one.
				double x = Math.round(at.x);
				double y = Math.round(at.y);
				Glyph.DIAMOND.draw(canvas, x, y, unit, color);
				if (!waypoint.name.isEmpty()) {
					Glyph.label(canvas, waypoint.name, x, (int) y + NAME_BELOW * unit, unit, color);
				}
			}
		}
	}

	private List<Waypoint> in(String dimension) {
		List<Waypoint> here = new ArrayList<>();
		for (Waypoint waypoint : waypoints) {
			if (waypoint.dimension.equals(dimension)) {
				here.add(waypoint);
			}
		}
		return here;
	}

	private static View.Projected project(HudCanvas canvas, View view, Waypoint waypoint) {
		return view.project(waypoint.place.x, waypoint.place.y, waypoint.place.z, canvas.width(), canvas.height());
	}

	static double opacity(View.Projected at) {
		return between(at.angle, AIMED_ANGLE, ASIDE_ANGLE, AIMED_OPACITY, ASIDE_OPACITY)
				* between(at.distance, NEAR, FAR, 1, FAR_OPACITY)
				* between(at.distance, GONE, ARRIVING, 0, 1);
	}

	/** Eases from atStart to atEnd as value goes from start to end, and stays there outside of them. */
	private static double between(double value, double start, double end, double atStart, double atEnd) {
		double t = Math.max(0, Math.min(1, (value - start) / (end - start)));
		return atStart + (atEnd - atStart) * t * t * (3 - 2 * t);
	}
}
