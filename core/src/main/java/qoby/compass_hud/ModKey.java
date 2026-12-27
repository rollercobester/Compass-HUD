package qoby.compass_hud;

import qoby.compass_hud.hud.CompassConfig;

import java.util.function.BiConsumer;
import java.util.function.Function;

/** The keys the mod adds, in both Controls and the mod's settings. */
public enum ModKey {
	WAYPOINT("Place or edit waypoint", true, c -> c.waypointKey, (c, name) -> c.waypointKey = name),
	TOGGLE_COMPASS("Toggle compass", false, c -> c.toggleCompassKey, (c, name) -> c.toggleCompassKey = name),
	TOGGLE_WAYPOINTS("Toggle waypoints", false, c -> c.toggleWaypointsKey, (c, name) -> c.toggleWaypointsKey = name);

	/** Shown as it is: without Fabric API, Fabric does not load a mod's translations. */
	public final String label;
	/** The middle mouse button to begin with. The others are not set. */
	public final boolean middleMouse;
	private final Function<CompassConfig, String> getter;
	private final BiConsumer<CompassConfig, String> setter;

	ModKey(String label, boolean middleMouse, Function<CompassConfig, String> getter, BiConsumer<CompassConfig, String> setter) {
		this.label = label;
		this.middleMouse = middleMouse;
		this.getter = getter;
		this.setter = setter;
	}

	public String in(CompassConfig config) {
		return getter.apply(config);
	}

	public void set(CompassConfig config, String name) {
		setter.accept(config, name);
	}
}
