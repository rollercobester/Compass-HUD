package qoby.compass_hud.waypoint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.HudCanvas;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointsTest {
	private static final int UP = 1;
	private static final int NORTH = 2;
	private static final int WEST = 4;
	private static final int EAST = 5;

	/** Remembers the middle and opacity of what was drawn in each color. */
	private static final class Screen implements HudCanvas {
		final Map<Integer, double[]> icons = new LinkedHashMap<>();
		final Map<String, double[]> names = new LinkedHashMap<>();

		@Override
		public int width() {
			return 1920;
		}

		@Override
		public int height() {
			return 1080;
		}

		@Override
		public double guiScale() {
			return 4;
		}

		@Override
		public void fill(int left, int top, int right, int bottom, int color) {
			assertTrue(left <= right && top < bottom);
			boolean shadow = (color & 0xC0C0C0) == 0;
			if (!shadow) {
				double[] icon = icons.computeIfAbsent(color & 0xFFFFFF, c -> new double[]{0, top, 0, color >>> 24});
				icon[0] = (left + right) / 2.0;
				icon[2] = bottom;
			}
		}

		@Override
		public int textWidth(String text) {
			return text.length() * 6;
		}

		@Override
		public void text(String text, int x, int y, int scale, int color, boolean shadow) {
			names.put(text, new double[]{x + (textWidth(text) - 1) * scale / 2.0, y, color & 0xFFFFFF, color >>> 24});
		}
	}

	private final CompassConfig config = new CompassConfig();
	private final Object session = new Object();
	private Waypoints waypoints;

	@BeforeEach
	void join() {
		waypoints = new Waypoints();
		waypoints.enter(session, () -> null);
	}

	private static View look(double yaw, double pitch) {
		return view(0.5, 65.5, 0.5, yaw, pitch);
	}

	private boolean press(View view, double x, double y, double z) {
		return press(view, Target.side(x, y, z, WEST));
	}

	/** Places a waypoint, or deletes the one that is aimed at. True if it placed one. */
	private boolean press(View view, Target target) {
		Waypoint aimed = waypoints.aimedAt(new Screen(), view, target, "overworld", config);
		if (aimed != null) {
			waypoints.remove(aimed);
			return false;
		}
		waypoints.place(target, "overworld");
		return true;
	}

	private Map<Integer, double[]> draw(View view, String dimension) {
		Screen screen = new Screen();
		waypoints.render(screen, view, dimension, config);
		return screen.icons;
	}

	private double[] only(View view) {
		Map<Integer, double[]> icons = draw(view, "overworld");
		assertEquals(1, icons.size());
		return icons.values().iterator().next();
	}

	@Test
	void theSideHitIsMarkedAtItsMiddle() {
		// The west side of the block at 20, 65, 0, hit off its middle.
		Target side = Target.side(20, 65.9, 0.2, WEST);
		assertEquals(20, side.blockX);
		assertEquals(20, side.x);
		assertEquals(65.5, side.y);
		assertEquals(0.5, side.z);
		// The top of a slab, and the east side seen from the other direction.
		Target slab = Target.side(20.1, 65.5, 0.2, UP);
		assertEquals(65, slab.blockY);
		assertEquals(20.5, slab.x);
		assertEquals(65.5, slab.y);
		assertEquals(20, Target.side(21, 65.5, 0.5, EAST).blockX);
		// Below zero, and in the air.
		assertEquals(-3, Target.side(-2, 65.5, 0.5, EAST).blockX);
		assertEquals(-2.5, Target.air(-2.1, 65.2, 0.5).x);
	}

	@Test
	void everySideOfABlockHoldsItsOwnWaypoint() {
		View corner = view(17, 68, -2.5, -45, 35);
		Target[] sides = {Target.side(20, 65.5, 0.5, WEST), Target.side(20.5, 66, 0.5, UP), Target.side(20.5, 65.5, 0, NORTH)};
		for (Target side : sides) {
			assertTrue(press(corner, side));
		}
		assertEquals(3, draw(corner, "overworld").size());
		// Another spot on the same side clears only that side's.
		assertFalse(press(corner, Target.side(20.9, 66, 0.9, UP)));
		assertEquals(2, draw(corner, "overworld").size());
	}

	@Test
	void iconsAreOnTheRightSideOfTheScreen() {
		press(look(-90, 0), 100.5, 65.5, 0.5);
		// Facing north-east, east is to the right. Looking up, it is below the middle.
		assertTrue(only(look(-120, 0))[0] > 1300);
		assertTrue(only(look(-60, 0))[0] < 620);
		assertTrue(only(look(-90, -20))[1] > 700);
		assertTrue(only(look(-90, 20))[1] < 380);
		// At the edge of a 70 degree view.
		assertEquals(1080, only(look(-90, -34.99))[2], 12);
		assertTrue(draw(look(90, 0), "overworld").isEmpty());
	}

	@Test
	void compassBearingMatchesTheIcon() {
		press(look(-90, 0), 100.5, 65.5, 0.5);
		assertEquals(90, look(0, 0).bearing(100.5, 0.5), 1e-9);
		assertEquals(0, look(0, 0).bearing(0.5, -100), 1e-9);
		assertEquals(1, waypoints.markers(look(0, 0), "overworld").size());
		assertEquals(0, waypoints.markers(look(0, 0), "nether").size());
	}

	@Test
	void aimingAtAnIconClearsItEvenThroughAWall() {
		press(look(-90, 0), 100, 65.5, 0.5);
		// A block two metres away is in front of it, and the aim is a little off.
		assertFalse(press(look(-90.8, 0), 2, 65.5, 0.5));
		assertTrue(draw(look(-90, 0), "overworld").isEmpty());
	}

	@Test
	void lookingElsewherePlacesAnother() {
		press(look(-90, 0), 100, 65.5, 0.5);
		assertTrue(press(look(-95, 0), 100, 65.5, 9.2));
		assertEquals(2, draw(look(-92, 0), "overworld").size());
	}

	@Test
	void everyWaypointHasItsOwnColor() {
		Set<Integer> colors = new HashSet<>();
		for (int i = 0; i < 60; i++) {
			press(look(i * 6, 0), -200 * Math.sin(Math.toRadians(i * 6)), 65.5, 200 * Math.cos(Math.toRadians(i * 6)));
		}
		for (int yaw = 0; yaw < 360; yaw += 5) {
			colors.addAll(draw(look(yaw, 0), "overworld").keySet());
		}
		assertEquals(60, colors.size());
	}

	@Test
	void iconsAreFaintUnlessLookedAtAndGoneOnArrival() {
		press(look(-90, 0), 30, 65.5, 0.5);
		double aimed = only(look(-90, 0))[3];
		double aside = only(look(-130, 0))[3];
		assertTrue(aimed > 200, "aimed " + aimed);
		assertTrue(aside > 20 && aside < 70, "aside " + aside);
		assertTrue(draw(view(29.5, 65.5, 0.5, -90, 0), "overworld").isEmpty());

		assertFalse(press(look(-90, 0), 30, 65.5, 0.5));
		press(look(-90, 0), 400, 65.5, 0.5);
		assertTrue(only(look(-90, 0))[3] < aimed);
	}

	@Test
	void namesSitBelowTheirIconAndFadeWithIt() {
		Target side = Target.side(30, 65.5, 0.5, WEST);
		press(look(-90, 0), side);
		waypoints.aimedAt(new Screen(), look(-90, 0), side, "overworld", config).name = "Home";
		for (double yaw : new double[]{-90, -97, -110.3}) {
			Screen screen = new Screen();
			waypoints.render(screen, look(yaw, 0), "overworld", config);
			double[] name = screen.names.get("Home");
			double[] icon = screen.icons.get((int) name[2]);
			assertEquals(icon[0], name[0], 1);
			assertTrue(name[1] > icon[2] && name[1] < icon[2] + 10);
			assertEquals(icon[3], name[3]);
		}
		// Too faint to draw. Minecraft would make the text solid instead.
		Screen arrived = new Screen();
		waypoints.render(arrived, view(29.5, 65.5, 0.5, -90, 0), "overworld", config);
		assertTrue(arrived.names.isEmpty());
	}

	@Test
	void iconsAreTheSameSizeAtAnyDistance() {
		for (int distance : new int[]{3, 6, 16, 100, 400}) {
			join();
			press(look(-90, 0), distance, 65.5, 0.5);
			double[] icon = only(look(-90, 0));
			assertEquals(14, icon[2] - icon[1], "at " + distance);
		}
	}

	@Test
	void waypointsStayInTheirDimensionAndSession() {
		press(look(-90, 0), 30, 65.5, 0.5);
		assertTrue(draw(look(-90, 0), "nether").isEmpty());
		waypoints.enter(session, () -> null);
		assertEquals(1, draw(look(-90, 0), "overworld").size());
		waypoints.enter(new Object(), () -> null);
		assertTrue(draw(look(-90, 0), "overworld").isEmpty());
	}

	/** What gluPerspective makes, for a 16 by 9 screen. */
	private static float[] projection(double fov) {
		float zoom = (float) (1 / Math.tan(Math.toRadians(fov / 2)));
		return new float[]{zoom * 9 / 16, 0, 0, 0, 0, zoom, 0, 0, 0, 0, -1, -1, 0, 0, -0.1f, 0};
	}

	private static View view(double x, double y, double z, double yaw, double pitch) {
		return View.facing(x, y, z, projection(70), yaw, pitch);
	}

	@Test
	void iconsMoveWithTheWorldWhileWalking() {
		// The game puts swaying into the projection. Here it shifts everything right by a tenth of a block.
		float[] swayed = projection(70);
		swayed[12] = swayed[0] * 0.1f;
		double pixels = 540 / Math.tan(Math.toRadians(35));
		View.Projected at = View.facing(0.5, 65.5, 0.5, swayed, -90, 0).project(10.5, 65.5, 0.5, 1920, 1080);
		assertEquals(960 + 0.1 / 10 * pixels, at.x, 0.01);
		assertEquals(540, at.y, 0.01);
	}

	@Test
	void aCameraInTheModelViewIsFound() {
		// Facing north from 1.62 above the entity's feet, like versions before 1.14.
		View view = new View(5, 64, 5, projection(70), new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, -1.62f, 0, 1});
		View.Projected at = view.project(5, 65.62, -5, 1920, 1080);
		assertEquals(960, at.x, 1e-3);
		assertEquals(540, at.y, 1e-3);
		assertEquals(10, at.distance, 1e-3);
		assertEquals(0, view.bearing(5, -5), 1e-9);
	}
}
