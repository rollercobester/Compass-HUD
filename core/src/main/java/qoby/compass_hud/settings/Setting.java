package qoby.compass_hud.settings;

import qoby.compass_hud.hud.CompassConfig;

import java.util.Arrays;
import java.util.List;

/** One row of the settings screen: a slider over a range of values, or an on/off button. */
final class Setting {
	interface Getter {
		double get(CompassConfig config);
	}

	interface Setter {
		void set(CompassConfig config, double value);
	}

	/** Side by side. */
	static final List<Setting> TOGGLES = Arrays.asList(
			new Setting("Compass", null, 0, 1, 1, c -> c.enabled ? 1 : 0, (c, v) -> c.enabled = v > 0),
			new Setting("Waypoints", null, 0, 1, 1, c -> c.waypoints ? 1 : 0, (c, v) -> c.waypoints = v > 0));

	static final List<Setting> SLIDERS = Arrays.asList(
			new Setting("Size", "%", 100, 200, 50, c -> c.size * 100, (c, v) -> c.size = v / 100),
			new Setting("Width", "% of screen", 30, 100, 1, c -> c.width * 100, (c, v) -> c.width = v / 100),
			new Setting("Distance from top", "", 0, 30, 1, c -> c.distanceFromTop, (c, v) -> c.distanceFromTop = v),
			new Setting("Opacity", "%", 10, 100, 1, c -> c.opacity * 100, (c, v) -> c.opacity = v / 100));

	private final String name;
	/** After the value, or null for an on/off button. */
	private final String unit;
	private final double min;
	private final double max;
	private final double step;
	private final Getter getter;
	private final Setter setter;

	private Setting(String name, String unit, double min, double max, double step, Getter getter, Setter setter) {
		this.name = name;
		this.unit = unit;
		this.min = min;
		this.max = max;
		this.step = step;
		this.getter = getter;
		this.setter = setter;
	}

	boolean isToggle() {
		return unit == null;
	}

	String label(CompassConfig config) {
		double value = getter.get(config);
		return name + ": " + (isToggle() ? value > 0 ? "On" : "Off" : Math.round(value) + unit);
	}

	/** Where the slider's handle is, from 0 to 1. */
	double position(CompassConfig config) {
		return clamp((getter.get(config) - min) / (max - min));
	}

	/** Moves the slider, snapping to its step. */
	void setPosition(CompassConfig config, double position) {
		setter.set(config, min + Math.round(clamp(position) * (max - min) / step) * step);
	}

	void flip(CompassConfig config) {
		setter.set(config, getter.get(config) > 0 ? 0 : 1);
	}

	private static double clamp(double value) {
		return Math.max(0, Math.min(1, value));
	}
}
