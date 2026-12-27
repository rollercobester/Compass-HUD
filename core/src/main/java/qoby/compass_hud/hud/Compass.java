package qoby.compass_hud.hud;

import java.util.List;

/** Draws the rolling strip. Knows nothing about Minecraft; see HudCanvas. */
public final class Compass {
	private static final String[] CARDINALS = {"N", "E", "S", "W"};
	private static final int RGB = 0xFFFFFF;
	/** Degrees across the strip. */
	private static final double VISIBLE_DEGREES = 80;
	/** Fraction of the strip that fades out at each end. */
	private static final double FADE = 0.25;
	private static final int SMALL_TICK_DEGREES = 5;
	private static final int LARGE_TICK_DEGREES = 10;

	// Sizes, in units. See unit below.
	private static final double SMALL_TICK_HEIGHT = 3;
	private static final double LARGE_TICK_HEIGHT = 7;
	private static final double TICK_WIDTH = 1;
	private static final double CENTER_TICK_HEIGHT = 3;
	private static final double CENTER_TICK_WIDTH = 2;
	private static final double TEXT_GAP = 2;
	/** Text sizes. Rounded to whole screen pixels to stay sharp. */
	private static final double NUMBER_SCALE = 0.75;
	private static final double CARDINAL_SCALE = 1;

	/** Minecraft draws text this transparent as fully opaque. */
	static final int MIN_ALPHA = 8;
	/** In font pixels, with the shadow. */
	private static final int TEXT_HEIGHT = 8;
	/** Three digits of six pixels each, plus a gap to the next number. */
	private static final int NUMBER_WIDTH = 21;
	private static final double CENTER_TICK_GAP = 1;

	/** Where Minecraft's first boss bar starts, and the room to leave above it. In GUI pixels. */
	private static final int BOSS_BARS_TOP = 2;
	private static final int BOSS_BARS_GAP = 3;

	private final HudCanvas canvas;
	private final CompassConfig config;
	private final double heading;
	private final double center;
	private final double halfWidth;
	/** Screen pixels per unit. */
	private final int unit;
	private final double pixelsPerDegree;
	private final double centerTickTop;
	private final double middle;
	private final int textTop;

	private Compass(HudCanvas canvas, double heading, CompassConfig config) {
		this.canvas = canvas;
		this.config = config;
		this.heading = heading;
		unit = unit(canvas, config);
		center = canvas.width() / 2.0;
		halfWidth = canvas.width() * config.width / 2;
		pixelsPerDegree = halfWidth * 2 / VISIBLE_DEGREES;
		double tallest = Math.max(SMALL_TICK_HEIGHT, LARGE_TICK_HEIGHT);
		centerTickTop = scaled(config.distanceFromTop);
		double top = centerTickTop + scaled(CENTER_TICK_HEIGHT + CENTER_TICK_GAP);
		middle = top + scaled(tallest / 2);
		textTop = (int) Math.round(top + scaled(tallest + TEXT_GAP));
	}

	/** Screen pixels per unit, which all sizes are in. */
	public static int unit(HudCanvas canvas, CompassConfig config) {
		// Less a hair, so rounding noise does not add a whole pixel.
		return Math.max(1, (int) Math.ceil(canvas.guiScale() / 2 * config.size - 1e-6));
	}

	/**
	 * @param heading degrees clockwise from north, any range
	 */
	public static void render(HudCanvas canvas, double heading, CompassConfig config, List<Marker> markers) {
		if (config.enabled) {
			new Compass(canvas, ((heading % 360) + 360) % 360, config).render(markers);
		}
	}

	/** How many GUI pixels boss bars have to move down to end up below the compass. */
	public static int bossBarShift(HudCanvas canvas, CompassConfig config) {
		Compass compass = new Compass(canvas, 0, config);
		// A compass this far down is out of their way: the game never starts one below a third of the screen.
		if (!config.enabled || compass.centerTickTop > canvas.height() / 3.0) {
			return 0;
		}
		double bottom = compass.textTop + TEXT_HEIGHT * compass.textScale(CARDINAL_SCALE);
		return Math.max(0, (int) Math.ceil(bottom / canvas.guiScale()) + BOSS_BARS_GAP - BOSS_BARS_TOP);
	}

	private void render(List<Marker> markers) {
		centerTick();
		ticks(SMALL_TICK_DEGREES, SMALL_TICK_HEIGHT, false);
		ticks(LARGE_TICK_DEGREES, LARGE_TICK_HEIGHT, true);
		for (int angle = firstAngle(90); angle <= lastAngle(); angle += 90) {
			int color = colorAt(angle);
			if (color != 0) {
				Glyph.TRIANGLE.draw(canvas, screenX(angle), middle, unit, color);
				Glyph.label(canvas, CARDINALS[Math.floorMod(angle, 360) / 90], screenX(angle), textTop, textScale(CARDINAL_SCALE), color);
			}
		}
		for (Marker marker : markers) {
			marker(marker);
		}
	}

	/** Rolls and fades with the strip, on top of the ticks. */
	private void marker(Marker marker) {
		// The shortest way round, from -180 to 180.
		double aside = ((marker.bearing - heading) % 360 + 540) % 360 - 180;
		if (Math.abs(aside) <= VISIBLE_DEGREES / 2) {
			double x = center + aside * pixelsPerDegree;
			int alpha = (int) Math.round(255 * opacityAt(x));
			Glyph.DIAMOND.draw(canvas, x, middle, unit, alpha << 24 | marker.rgb);
		}
	}

	/** Stays put while the strip rolls under it. */
	private void centerTick() {
		int alpha = (int) Math.round(255 * config.opacity);
		if (alpha >= MIN_ALPHA) {
			double width = scaled(CENTER_TICK_WIDTH);
			rect(center - width / 2, centerTickTop, width, scaled(CENTER_TICK_HEIGHT), alpha << 24 | RGB);
		}
	}

	private void ticks(int step, double height, boolean large) {
		for (int angle = firstAngle(step); angle <= lastAngle(); angle += step) {
			boolean replaced = angle % 90 == 0 || (!large && angle % LARGE_TICK_DEGREES == 0);
			int color = colorAt(angle);
			if (replaced || color == 0) {
				continue;
			}
			double x = screenX(angle);
			rect(x - scaled(TICK_WIDTH) / 2, middle - scaled(height) / 2, scaled(TICK_WIDTH), scaled(height), color);
			if (large) {
				Glyph.label(canvas, String.valueOf(Math.floorMod(angle, 360)), x, textTop, numberScale(), color);
			}
		}
	}

	private int firstAngle(int step) {
		return (int) Math.ceil((heading - VISIBLE_DEGREES / 2) / step) * step;
	}

	private double lastAngle() {
		return heading + VISIBLE_DEGREES / 2;
	}

	private double screenX(int angle) {
		return center + (angle - heading) * pixelsPerDegree;
	}

	/** White, faded towards the ends of the strip. 0 if too faint to draw. */
	private int colorAt(int angle) {
		int alpha = (int) Math.round(255 * opacityAt(screenX(angle)));
		return alpha < MIN_ALPHA ? 0 : alpha << 24 | RGB;
	}

	private double opacityAt(double x) {
		double fromEnd = halfWidth - Math.abs(x - center);
		double fadeWidth = halfWidth * 2 * FADE;
		double t = fadeWidth <= 0 ? 1 : Math.max(0, Math.min(1, fromEnd / fadeWidth));
		return config.opacity * t * t * (3 - 2 * t);
	}

	/** Whole screen pixels per font pixel, so text stays sharp. */
	private int textScale(double size) {
		return Math.max(1, (int) Math.round(scaled(size)));
	}

	/** Shrinks the numbers in narrow windows, where they would run into each other. */
	private int numberScale() {
		int fits = (int) (LARGE_TICK_DEGREES * pixelsPerDegree / NUMBER_WIDTH);
		return Math.min(textScale(NUMBER_SCALE), Math.max(1, fits));
	}

	private void rect(double x, double y, double width, double height, int color) {
		int left = (int) Math.round(x);
		int top = (int) Math.round(y);
		int right = left + Math.max(1, (int) Math.round(width));
		int bottom = top + Math.max(1, (int) Math.round(height));
		canvas.fill(left + unit, top + unit, right + unit, bottom + unit, Glyph.darken(color));
		canvas.fill(left, top, right, bottom, color);
	}

	private double scaled(double size) {
		return size * unit;
	}
}
