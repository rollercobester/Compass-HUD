package qoby.compass_hud.waypoint;

import java.util.Collection;

/** Hands out a color no other waypoint has. */
final class Colors {
	/** Easy to tell apart, in the order they are used. */
	private static final int[] FIRST = {
			0xFF5C5C, 0x5CB8FF, 0xFFD84D, 0x6BE36B, 0xD68CFF, 0xFFA04D, 0x4DE8D8, 0xFF8CC6
	};
	/** Steps around the color wheel that never land close to an earlier one. */
	private static final double GOLDEN = 0.618033988749895;

	private Colors() {
	}

	static int unused(Collection<Waypoint> waypoints) {
		for (int i = 0; ; i++) {
			int color = i < FIRST.length ? FIRST[i] : pastel(i * GOLDEN % 1);
			boolean used = false;
			for (Waypoint waypoint : waypoints) {
				used |= waypoint.rgb == color;
			}
			if (!used) {
				return color;
			}
		}
	}

	private static int pastel(double hue) {
		return channel(hue + 1 / 3.0) << 16 | channel(hue) << 8 | channel(hue + 2 / 3.0);
	}

	private static int channel(double hue) {
		double distance = Math.abs(hue % 1 * 6 - 3) - 1;
		return (int) Math.round(255 * (0.4 + 0.6 * Math.max(0, Math.min(1, distance))));
	}
}
