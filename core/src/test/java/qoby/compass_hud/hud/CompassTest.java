package qoby.compass_hud.hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompassTest {
	private static final List<Marker> NO_MARKERS = Collections.emptyList();

	/** 1920 pixels at GUI scale 4, so sizes are doubled: the strip is 640 wide, 8 pixels per degree, centered on 960. */
	private static class Recorder implements HudCanvas {
		final List<String> texts = new ArrayList<>();
		final List<Integer> textCenters = new ArrayList<>();
		final List<Integer> alphas = new ArrayList<>();
		final List<int[]> fills = new ArrayList<>();
		final List<Integer> scales = new ArrayList<>();
		int width = 1920;
		double guiScale = 4;

		@Override
		public int width() {
			return width;
		}

		@Override
		public int height() {
			return 1080;
		}

		@Override
		public double guiScale() {
			return guiScale;
		}

		@Override
		public void fill(int left, int top, int right, int bottom, int color) {
			if ((color & 0xFFFFFF) != 0xFFFFFF) {
				return; // A shadow.
			}
			fills.add(new int[]{left, top, right, bottom, color >>> 24});
		}

		@Override
		public int textWidth(String text) {
			return text.replaceAll("\u00a7.", "").length() * 6;
		}

		@Override
		public void text(String text, int x, int y, int scale, int color, boolean shadow) {
			texts.add(text);
			scales.add(scale);
			textCenters.add((int) Math.round(x + (textWidth(text) - 1) * scale / 2.0));
			alphas.add(color >>> 24);
		}
	}

	private static CompassConfig config() {
		CompassConfig config = new CompassConfig();
		config.width = 1.0 / 3;
		return config;
	}

	private static Recorder render(double heading) {
		return render(heading, 1920);
	}

	private static Recorder render(double heading, int width) {
		Recorder recorder = new Recorder();
		recorder.width = width;
		CompassConfig config = config();
		Compass.render(recorder, heading, config, NO_MARKERS);
		return recorder;
	}

	private static int centerOf(Recorder recorder, String text) {
		assertTrue(recorder.texts.contains(text), text + " missing from " + recorder.texts);
		return recorder.textCenters.get(recorder.texts.indexOf(text));
	}

	@Test
	void eachDirectionIsCenteredWhenFaced() {
		String[] names = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
		for (int i = 0; i < 8; i++) {
			assertEquals(960, centerOf(render(i * 45), names[i]), 1);
			assertTrue(!render(i * 45).texts.contains(String.valueOf(i * 45)));
		}
	}

	@Test
	void headingsIncreaseToTheRightAndWrapAtNorth() {
		Recorder recorder = render(0);
		assertEquals(960 + 80, centerOf(recorder, "10"), 1);
		assertEquals(960 - 80, centerOf(recorder, "350"), 1);
		assertTrue(!recorder.texts.contains("0") && !recorder.texts.contains("360"));
	}

	@Test
	void anyYawIsAccepted() {
		assertEquals(render(350).texts, render(-10).texts);
		assertEquals(render(350).texts, render(350 + 720).texts);
	}

	@Test
	void stripFadesAndStaysInsideAThirdOfTheScreen() {
		Recorder recorder = render(45);
		int middle = recorder.alphas.get(recorder.texts.indexOf("50"));
		int edge = recorder.alphas.get(recorder.texts.indexOf("80"));
		assertEquals(255, middle);
		assertTrue(edge < middle / 2, "edge alpha " + edge);
		for (int[] fill : recorder.fills) {
			assertTrue(fill[0] >= 640 && fill[2] <= 1280);
		}
	}

	@Test
	void textShrinksInsteadOfTouchingOrHiding() {
		int[][] windows = {{854, 480}, {1280, 720}, {1366, 768}, {1920, 1080}, {2560, 1440}, {3440, 1440}, {3840, 2160}};
		for (int[] window : windows) {
			int largest = Math.min(window[0] / 320, window[1] / 240);
			for (int guiScale = 1; guiScale <= largest; guiScale++) {
				for (double size = 1; size <= 2; size += 0.5) {
					for (double width : new double[]{0.3, 0.4, 1}) {
						Recorder recorder = new Recorder();
						recorder.width = window[0];
						recorder.guiScale = guiScale;
						CompassConfig config = new CompassConfig();
						config.size = size;
						config.width = width;
						Compass.render(recorder, 135, config, NO_MARKERS);
						assertTextsFit(recorder, window[0] + " wide, GUI scale " + guiScale + ", size " + size + ", width " + width);
					}
				}
			}
		}
	}

	private static void assertTextsFit(Recorder recorder, String where) {
		assertTrue(recorder.texts.containsAll(java.util.Arrays.asList("110", "120", "130", "SE", "140", "150", "160")), where);
		for (int i = 0; i < recorder.texts.size(); i++) {
			for (int j = 0; j < i; j++) {
				int distance = Math.abs(recorder.textCenters.get(i) - recorder.textCenters.get(j));
				assertTrue(distance > halfWidth(recorder, i) + halfWidth(recorder, j),
						recorder.texts.get(i) + " touches " + recorder.texts.get(j) + ": " + where);
			}
		}
	}

	@Test
	void textIsFullSizeByDefault() {
		Recorder recorder = new Recorder();
		Compass.render(recorder, 135, new CompassConfig(), NO_MARKERS);
		assertEquals(2, recorder.scales.get(recorder.texts.indexOf("SE")));
		assertEquals(2, recorder.scales.get(recorder.texts.indexOf("130")));
	}

	private static double halfWidth(Recorder recorder, int text) {
		return (recorder.textWidth(recorder.texts.get(text)) - 1) * recorder.scales.get(text) / 2.0;
	}

	@Test
	void numbersNextToADirectionShowInAFullWindow() {
		assertTrue(render(135).texts.containsAll(java.util.Arrays.asList("130", "SE", "140")));
	}

	@Test
	void ticksAreVerticallyCenteredOnEachOther() {
		for (int[] fill : render(45).fills) {
			// Not the center tick, or the triangle at NE.
			if (fill[1] > 0 && fill[2] - fill[0] == 2 && Math.abs(fill[0] - 960) > 8) {
				assertEquals(15, (fill[1] + fill[3]) / 2.0, 1);
			}
		}
	}

	@Test
	void sizesAreHalfTheGuiScaleRoundedUp() {
		int[] expected = {1, 1, 2, 2, 3, 3};
		for (int guiScale = 1; guiScale <= expected.length; guiScale++) {
			Recorder recorder = new Recorder();
			recorder.width = 3840;
			recorder.guiScale = guiScale;
			Compass.render(recorder, 0, config(), NO_MARKERS);
			assertEquals(expected[guiScale - 1], recorder.scales.get(recorder.texts.indexOf("N")), "GUI scale " + guiScale);
		}
	}

	@Test
	void everySizeLooksDifferentAtEveryGuiScale() {
		int[][] expected = {{1, 2, 3}, {1, 2, 3}, {2, 3, 4}, {2, 3, 4}, {3, 5, 6}, {3, 5, 6}, {4, 6, 8}, {4, 6, 8}};
		Recorder canvas = new Recorder();
		CompassConfig config = config();
		for (int guiScale = 1; guiScale <= expected.length; guiScale++) {
			canvas.guiScale = guiScale;
			for (int step = 0; step < 3; step++) {
				config.size = 1 + step * 0.5;
				assertEquals(expected[guiScale - 1][step], Compass.unit(canvas, config), config.size + " at GUI scale " + guiScale);
			}
		}
	}

	@Test
	void centerTickStaysAtTheTopMiddleWithoutTouchingTheStrip() {
		for (double heading : new double[]{0, 3.7, 45, 90}) {
			List<int[]> fills = render(heading).fills;
			int[] tick = fills.get(0);
			assertEquals(0, tick[1]);
			assertEquals(960, (tick[0] + tick[2]) / 2.0);
			for (int[] fill : fills.subList(1, fills.size())) {
				assertTrue(fill[1] > tick[3], "strip touches the center tick at " + heading);
			}
		}
	}

	@Test
	void distanceFromTopMovesEverything() {
		CompassConfig config = config();
		config.distanceFromTop = 10;
		Recorder moved = new Recorder();
		Compass.render(moved, 45, config, NO_MARKERS);
		List<int[]> before = render(45).fills;
		for (int i = 0; i < before.size(); i++) {
			assertEquals(before.get(i)[1] + 20, moved.fills.get(i)[1]);
		}
	}

	@Test
	void bossBarsMakeRoomForTheCompass() {
		CompassConfig config = config();
		Recorder canvas = new Recorder();
		// The compass is 21 units of 2 screen pixels tall, so 10.5 GUI pixels at GUI scale 4.
		assertEquals(11 + 3 - 2, Compass.bossBarShift(canvas, config));
		config.distanceFromTop = 10;
		assertEquals(16 + 3 - 2, Compass.bossBarShift(canvas, config));
		config.distanceFromTop = 500;
		assertEquals(0, Compass.bossBarShift(canvas, config));
		config.distanceFromTop = 0;
		config.enabled = false;
		assertEquals(0, Compass.bossBarShift(canvas, config));
	}

	@Test
	void badConfigValuesAreMadeDrawable() {
		CompassConfig config = config();
		config.size = Double.NaN;
		config.width = -3;
		config.distanceFromTop = -1;
		config.opacity = 50;
		config.validate();
		Compass.render(new Recorder(), 12, config, NO_MARKERS);
	}

	@Test
	void triangleIsMadeOfFontPixelsAndPointsAtTheLetter() {
		int[] widths = {14, 10, 6, 2};
		int row = 0;
		for (int[] fill : render(0).fills) {
			if (fill[1] > 6 && Math.abs((fill[0] + fill[2]) / 2 - 960) < 8) {
				assertEquals(widths[row++], fill[2] - fill[0]);
				assertEquals(2, fill[3] - fill[1]);
				assertEquals(960, (fill[0] + fill[2]) / 2);
			}
		}
		assertEquals(4, row);
	}

	@Test
	void markersSitAtTheirBearingAcrossNorth() {
		int red = 0xFF0000;
		List<int[]> drawn = new ArrayList<>();
		Recorder recorder = new Recorder() {
			@Override
			public void fill(int left, int top, int right, int bottom, int color) {
				if ((color & 0xFFFFFF) == red) {
					drawn.add(new int[]{left, right});
				}
			}
		};
		Compass.render(recorder, 355, config(), Collections.singletonList(new Marker(5, red)));
		assertTrue(!drawn.isEmpty());
		for (int[] row : drawn) {
			assertEquals(960 + 80, (row[0] + row[1]) / 2.0);
		}
		drawn.clear();
		// Behind the player and off the strip.
		Compass.render(recorder, 355, config(), Collections.singletonList(new Marker(-140, red)));
		assertTrue(drawn.isEmpty());
	}
}
