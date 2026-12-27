package qoby.compass_hud.settings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import qoby.compass_hud.ConfigFile;
import qoby.compass_hud.KeyInput;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.HudCanvas;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsMenuTest {
	/** Remembers where each label was drawn, so tests can click on it. */
	private static final class Screen implements HudCanvas {
		int width = 1920;
		int height = 1080;
		int guiScale = 4;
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
		}

		@Override
		public int textWidth(String text) {
			return text.replaceAll("\u00a7.", "").length() * 6;
		}

		@Override
		public void text(String text, int x, int y, int scale, int color, boolean shadow) {
			labels.put(text, new int[]{x, y, x + textWidth(text) * scale, y + 8 * scale});
		}

		int[] find(String prefix) {
			for (Map.Entry<String, int[]> label : labels.entrySet()) {
				if (label.getKey().startsWith(prefix)) {
					return label.getValue();
				}
			}
			throw new AssertionError(prefix + " missing from " + labels.keySet());
		}
	}

	@TempDir
	File directory;
	private File json;
	private ConfigFile file;
	private SettingsMenu menu;
	private final Screen screen = new Screen();
	private String held;
	private final KeyInput input = new KeyInput() {
		@Override
		public boolean isDown(String key) {
			return key.equals(held);
		}

		@Override
		public String anyDown() {
			return held;
		}
	};

	@BeforeEach
	void open() {
		json = new File(directory, "compass-hud.json");
		file = new ConfigFile(json);
		menu = new SettingsMenu(file, input, 0, Collections.emptyList());
		frame(0, 0, false);
	}

	private void frame(int x, int y, boolean down) {
		screen.labels.clear();
		menu.render(screen, x, y, down);
	}

	private void click(String label) {
		int[] at = screen.find(label);
		frame(at[0] + 1, at[1] + 1, true);
		frame(at[0] + 1, at[1] + 1, false);
	}

	private CompassConfig saved() {
		return new ConfigFile(json).get();
	}

	@Test
	void togglesAreSaved() {
		click("Compass:");
		assertFalse(file.get().enabled);
		assertFalse(saved().enabled);
		click("Compass:");
		assertTrue(saved().enabled);
	}

	@Test
	void slidersFollowTheMouseAndSaveOnRelease() {
		int[] at = screen.find("Opacity");
		frame(at[0], at[1], true);
		// Off the end, and off the row: still dragging the same slider.
		frame(0, 1000, true);
		assertEquals(0.1, file.get().opacity, 1e-9);
		assertEquals(1, saved().opacity);
		frame(1900, 0, true);
		assertEquals(1, file.get().opacity, 1e-9);
		frame(0, 1000, true);
		frame(0, 1000, false);
		assertEquals(0.1, saved().opacity, 1e-9);
	}

	@Test
	void sizeMovesInStepsThatAreVisible() {
		int[] at = screen.find("Size: 100%");
		int middle = screen.width / 2;
		frame(middle, at[1], true);
		frame(middle + 100, at[1], true);
		frame(middle + 100, at[1], false);
		assertEquals(1.5, saved().size);
	}

	@Test
	void theClickThatOpenedTheScreenDoesNothing() {
		menu = new SettingsMenu(file, input, 0, Collections.emptyList());
		int[] at = screen.find("Compass:");
		frame(at[0], at[1], true);
		frame(at[0], at[1], true);
		assertTrue(file.get().enabled);
		frame(at[0], at[1], false);
		click("Compass:");
		assertFalse(file.get().enabled);
	}

	@Test
	void resetAndDone() {
		click("Compass:");
		assertFalse(saved().enabled);
		click("Reset");
		assertTrue(saved().enabled);
		assertFalse(menu.closed());
		click("Done");
		assertTrue(menu.closed());
	}

	@Test
	void openingWithoutTouchingAnythingKeepsValuesTheSlidersCannotReach() {
		file.get().width = 0.3333;
		file.get().distanceFromTop = 500;
		file.save();
		frame(500, 500, false);
		assertEquals(0.3333, saved().width);
		assertEquals(500, saved().distanceFromTop);
	}

	@Test
	void everythingFitsOnTheSmallestScreen() {
		for (int[] size : new int[][]{{320, 240, 1}, {640, 480, 2}, {854, 480, 2}, {1280, 720, 3}, {1920, 1080, 4}, {3840, 2160, 8}}) {
			screen.width = size[0];
			screen.height = size[1];
			screen.guiScale = size[2];
			frame(0, 0, false);
			int columnWidth = 200 * size[2];
			screen.labels.forEach((label, at) -> {
				String where = label + " at " + size[0] + "x" + size[1];
				assertTrue(at[0] >= 0 && at[2] <= screen.width && at[3] <= screen.height, where);
				assertTrue(at[2] - at[0] <= columnWidth, where + " is wider than its row");
			});
		}
	}

	/** Clicks the row the way a real mouse does, where the button shows up as a held key too. */
	private void chooseKey(String key) {
		chooseKey("Waypoint key: ", key);
	}

	private void chooseKey(String row, String key) {
		int[] at = screen.find(row);
		held = "key.mouse.left";
		frame(at[0], at[1], true);
		frame(at[0], at[1], true);
		held = null;
		frame(at[0], at[1], false);
		screen.find(row + "press a key");
		held = key;
		frame(at[0], at[1], key.equals("key.mouse.left"));
		held = null;
		frame(at[0], at[1], false);
	}

	@Test
	void waypointKeyCanBeChanged() {
		screen.find("Waypoint key: Middle mouse");
		chooseKey("key.keyboard.left.alt");
		assertEquals("key.keyboard.left.alt", saved().waypointKey);
		screen.find("Waypoint key: Left alt");
		chooseKey("key.mouse.4");
		screen.find("Waypoint key: Mouse 4");
	}

	@Test
	void togglesHaveKeysToo() {
		screen.find("Toggle compass: Not set");
		chooseKey("Toggle waypoints: ", "key.keyboard.j");
		screen.find("Toggle waypoints: J");
		assertEquals("key.keyboard.j", saved().toggleWaypointsKey);
		assertEquals("key.keyboard.unknown", saved().toggleCompassKey);
		assertEquals("key.mouse.middle", saved().waypointKey);
		click("Waypoints: On");
		assertFalse(saved().waypoints);
		assertTrue(saved().enabled);
	}

	@Test
	void rowsStayBelowTheCompass() {
		screen.width = 320;
		screen.height = 240;
		screen.guiScale = 1;
		frame(0, 0, false);
		int compass = screen.find("N")[3];
		assertTrue(screen.find("Compass:")[1] - 7 > compass);
		assertTrue(screen.find("Done")[3] + 6 <= 240);
	}

	@Test
	void leftClickKeepsTheWaypointKey() {
		chooseKey("key.mouse.left");
		screen.find("Waypoint key: Middle mouse");
		assertEquals("key.mouse.middle", saved().waypointKey);
	}

	@Test
	void configFilesFromBeforeWaypointsGetTheDefaultKey() throws IOException {
		Files.write(json.toPath(), "{\"size\": 1.5, \"waypointKey\": null}".getBytes(StandardCharsets.UTF_8));
		assertEquals("key.mouse.middle", saved().waypointKey);
		Files.write(json.toPath(), "{\"size\": 1.5}".getBytes(StandardCharsets.UTF_8));
		assertEquals("key.mouse.middle", saved().waypointKey);
		assertEquals(1.5, saved().size);
	}
}
