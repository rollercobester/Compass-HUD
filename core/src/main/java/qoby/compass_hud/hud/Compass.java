package qoby.compass_hud.hud;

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
	private static final double TRIANGLE_WIDTH = 7;
	private static final double TRIANGLE_HEIGHT = 4;
	private static final double TEXT_GAP = 2;
	/** Text sizes. Rounded to whole screen pixels to stay sharp. */
	private static final double NUMBER_SCALE = 0.75;
	private static final double CARDINAL_SCALE = 1;

	/** Minecraft draws text this transparent as fully opaque. */
	private static final int MIN_ALPHA = 8;
	/** Three digits of six pixels each, plus a gap to the next number. */
	private static final int NUMBER_WIDTH = 21;
	private static final double CENTER_TICK_GAP = 1;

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
		// Less a hair, so rounding noise does not add a whole pixel.
		unit = Math.max(1, (int) Math.ceil(canvas.guiScale() / 2 * config.size - 1e-6));
		center = canvas.width() / 2.0;
		halfWidth = canvas.width() * config.width / 2;
		pixelsPerDegree = halfWidth * 2 / VISIBLE_DEGREES;
		double tallest = Math.max(TRIANGLE_HEIGHT, Math.max(SMALL_TICK_HEIGHT, LARGE_TICK_HEIGHT));
		centerTickTop = scaled(config.distanceFromTop);
		double top = config.distanceFromTop + CENTER_TICK_HEIGHT + CENTER_TICK_GAP;
		middle = scaled(top + tallest / 2);
		textTop = (int) Math.round(scaled(top + tallest + TEXT_GAP));
	}

	/**
	 * @param heading degrees clockwise from north, any range
	 */
	public static void render(HudCanvas canvas, double heading, CompassConfig config) {
		if (config.enabled) {
			new Compass(canvas, ((heading % 360) + 360) % 360, config).render();
		}
	}

	private void render() {
		centerTick();
		ticks(SMALL_TICK_DEGREES, SMALL_TICK_HEIGHT, false);
		ticks(LARGE_TICK_DEGREES, LARGE_TICK_HEIGHT, true);
		for (int angle = firstAngle(90); angle <= lastAngle(); angle += 90) {
			int color = colorAt(angle);
			if (color != 0) {
				triangle(screenX(angle), color);
				label(CARDINALS[Math.floorMod(angle, 360) / 90], screenX(angle), textScale(CARDINAL_SCALE), color);
			}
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
				label(String.valueOf(Math.floorMod(angle, 360)), x, numberScale(), color);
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

	/** The configured color, faded towards the ends of the strip. 0 if too faint to draw. */
	private int colorAt(int angle) {
		double fromEnd = halfWidth - Math.abs(screenX(angle) - center);
		double fadeWidth = halfWidth * 2 * FADE;
		double t = fadeWidth <= 0 ? 1 : Math.max(0, Math.min(1, fromEnd / fadeWidth));
		int alpha = (int) Math.round(255 * config.opacity * t * t * (3 - 2 * t));
		return alpha < MIN_ALPHA ? 0 : alpha << 24 | RGB;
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

	private void label(String text, double x, int scale, int color) {
		// Every glyph has a blank column after it; leave the last one out when centering.
		int width = (canvas.textWidth(text) - 1) * scale;
		canvas.text(text, (int) Math.round(x - width / 2.0), textTop, scale, color, true);
	}

	/** Points down, one screen pixel row at a time so it is smooth at every GUI scale. */
	private void triangle(double x, int color) {
		int rows = (int) Math.round(scaled(TRIANGLE_HEIGHT));
		int top = (int) Math.round(middle - rows / 2.0);
		int half = (int) Math.round(scaled(TRIANGLE_WIDTH) / 2);
		int left = (int) Math.round(x);
		int shadow = unit;
		for (int pass = 0; pass < 2; pass++) {
			int offset = pass == 0 ? shadow : 0;
			for (int row = 0; row < rows; row++) {
				int reach = (int) Math.round(half * (rows - row) / (double) rows);
				if (reach > 0) {
					canvas.fill(left - reach + offset, top + row + offset, left + reach + offset, top + row + 1 + offset,
							pass == 0 ? darken(color) : color);
				}
			}
		}
	}

	private void rect(double x, double y, double width, double height, int color) {
		int left = (int) Math.round(x);
		int top = (int) Math.round(y);
		int right = left + Math.max(1, (int) Math.round(width));
		int bottom = top + Math.max(1, (int) Math.round(height));
		canvas.fill(left + unit, top + unit, right + unit, bottom + unit, darken(color));
		canvas.fill(left, top, right, bottom, color);
	}

	/** The same shade Minecraft uses behind text. */
	private static int darken(int color) {
		return (color & 0xFCFCFC) >> 2 | color & 0xFF000000;
	}

	private double scaled(double size) {
		return size * unit;
	}
}
