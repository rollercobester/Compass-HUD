package qoby.compass_hud.waypoint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import qoby.compass_hud.hud.HudCanvas;
import qoby.compass_hud.settings.Menu;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointMenuTest {
	private static final class Screen implements HudCanvas {
		int width = 1920;
		int height = 1080;
		int guiScale = 4;
		int top = Integer.MAX_VALUE;
		int bottom;
		final Map<String, int[]> labels = new LinkedHashMap<>();

		@Override
		public int width() {
			return width;
		}

		@Override
		public int height() {
			return height;
		}

		@Override
		public double guiScale() {
			return guiScale;
		}

		@Override
		public void fill(int left, int top, int right, int bottom, int color) {
			this.top = Math.min(this.top, top);
			this.bottom = Math.max(this.bottom, bottom);
		}

		@Override
		public int textWidth(String text) {
			return text.length() * 6;
		}

		@Override
		public void text(String text, int x, int y, int scale, int color, boolean shadow) {
			labels.put(text, new int[]{x, y, x + textWidth(text) * scale});
		}
	}

	private final Screen screen = new Screen();
	private final Waypoint waypoint = new Waypoint(Target.air(0, 0, 0), "overworld", 0x102030);
	private int deleted;
	private WaypointMenu menu;

	@BeforeEach
	void open() {
		menu = new WaypointMenu(waypoint, () -> { }, () -> deleted++);
		frame(0, 0, false);
	}

	private void frame(int x, int y, boolean down) {
		screen.labels.clear();
		menu.render(screen, x, y, down);
	}

	private void click(String label) {
		int[] at = screen.labels.get(label);
		frame(at[0], at[1], true);
		frame(at[0], at[1], false);
	}

	private void type(String text) {
		text.codePoints().forEach(menu::typed);
	}

	@Test
	void theNameIsWhatWasTyped() {
		assertTrue(screen.labels.containsKey("Name"));
		type("My basf");
		menu.typed(Menu.BACKSPACE);
		type("e");
		assertEquals("My base", waypoint.name);
		frame(0, 0, false);
		assertTrue(screen.labels.containsKey("My base"));
		for (int i = 0; i < 10; i++) {
			menu.typed(Menu.BACKSPACE);
		}
		assertEquals("", waypoint.name);
	}

	@Test
	void namesOnlyTakeWhatMinecraftCanDraw() {
		type("a\u0001\t\u00a7\u007fb\uD83C\uDFE0");
		assertEquals("ab\uD83C\uDFE0", waypoint.name);
		menu.typed(Menu.BACKSPACE);
		assertEquals("ab", waypoint.name);
		type("0123456789012345678901234567890123456789");
		assertEquals(32, waypoint.name.length());
		frame(0, 0, false);
		// The end stays in view, inside the box.
		screen.labels.forEach((label, at) -> assertTrue(at[2] - at[0] <= 200 * 4, label));
		assertTrue(screen.labels.keySet().iterator().next().endsWith(waypoint.name.substring(20)));
	}

	@Test
	void slidersChangeOnlyTheirOwnColor() {
		int[] green = screen.labels.get("Green: 32");
		frame(green[0], green[1], true);
		frame(5000, 0, true);
		assertEquals(0x10FF30, waypoint.rgb);
		frame(-5000, 0, true);
		assertEquals(0x100030, waypoint.rgb);
		frame(-5000, 0, false);
		assertTrue(screen.labels.containsKey("Red: 16") && screen.labels.containsKey("Green: 0") && screen.labels.containsKey("Blue: 48"));
	}

	@Test
	void deleteDoneAndEnterClose() {
		click("Done");
		assertTrue(menu.closed());
		assertEquals(0, deleted);
		open();
		assertFalse(menu.closed());
		menu.typed(Menu.ENTER);
		assertTrue(menu.closed());
		open();
		click("Delete");
		assertTrue(menu.closed());
		assertEquals(1, deleted);
	}

	@Test
	void itFitsBelowTheCrosshairOnEveryScreen() {
		for (int[] size : new int[][]{{320, 240, 1}, {640, 480, 2}, {854, 480, 2}, {1280, 720, 3}, {1920, 1080, 4}, {3840, 2160, 8}}) {
			screen.width = size[0];
			screen.height = size[1];
			screen.guiScale = size[2];
			screen.top = Integer.MAX_VALUE;
			screen.bottom = 0;
			frame(0, 0, false);
			assertTrue(screen.top >= size[1] / 2 + 20 * size[2] && screen.bottom <= size[1], size[0] + "x" + size[1]);
		}
	}
}
