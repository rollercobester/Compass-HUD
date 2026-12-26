package qoby.compass_hud.hud;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompassTest {
	/** 1920 pixels at GUI scale 4, so sizes are doubled: the strip is 640 wide, 8 pixels per degree, centered on 960. */
	private static final class Recorder implements HudCanvas {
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

	private static Recorder render(double heading) {
		return render(heading, 1920);
	}

	private static Recorder render(double heading, int width) {
		Recorder recorder = new Recorder();
		recorder.width = width;
		CompassConfig config = new CompassConfig();
		Compass.render(recorder, heading, config);
		return recorder;
	}

	private static int centerOf(Recorder recorder, String text) {
		assertTrue(recorder.texts.contains(text), text + " missing from " + recorder.texts);
		return recorder.textCenters.get(recorder.texts.indexOf(text));
	}

	@Test
	void eachCardinalIsCenteredWhenFaced() {
		String[] names = {"N", "E", "S", "W"};
		for (int i = 0; i < 4; i++) {
			assertEquals(960, centerOf(render(i * 90), names[i]), 1);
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
	void numbersShrinkInsteadOfTouchingInSmallWindows() {
		assertEquals(2, render(135).scales.get(0));
		for (int width : new int[]{640, 854, 1280, 1920}) {
			Recorder recorder = render(135, width);
			for (int i = 1; i < recorder.texts.size(); i++) {
				int distance = recorder.textCenters.get(i) - recorder.textCenters.get(i - 1);
				int textWidth = 17 * recorder.scales.get(i);
				assertTrue(distance > textWidth, "numbers touch at width " + width);
			}
		}
	}

	@Test
	void ticksAreVerticallyCenteredOnEachOther() {
		// Facing 45, nothing but plain ticks is in view.
		for (int[] fill : render(45).fills) {
			if (fill[1] > 0) {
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
			Compass.render(recorder, 0, new CompassConfig());
			assertEquals(expected[guiScale - 1], recorder.scales.get(recorder.texts.indexOf("N")), "GUI scale " + guiScale);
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
		CompassConfig config = new CompassConfig();
		config.distanceFromTop = 10;
		Recorder moved = new Recorder();
		Compass.render(moved, 45, config);
		List<int[]> before = render(45).fills;
		for (int i = 0; i < before.size(); i++) {
			assertEquals(before.get(i)[1] + 20, moved.fills.get(i)[1]);
		}
	}

	@Test
	void badConfigValuesAreMadeDrawable() {
		CompassConfig config = new CompassConfig();
		config.size = Double.NaN;
		config.width = -3;
		config.distanceFromTop = -1;
		config.opacity = 50;
		config.validate();
		Compass.render(new Recorder(), 12, config);
	}
}
