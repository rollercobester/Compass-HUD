package qoby.compass_hud.hud;

/**
 * Shapes drawn like letters: the same size of pixels and the same shadow. Minecraft's own font does
 * not have them in every version, and falls back to a font in another style.
 */
public enum Glyph {
	TRIANGLE(7, 5, 3, 1),
	DIAMOND(1, 3, 5, 7, 5, 3, 1);

	/** In font pixels. */
	public static final int WIDTH = 7;

	/** Font pixels in each row, from the top. Every row is centered. */
	private final int[] rows;

	Glyph(int... rows) {
		this.rows = rows;
	}

	/**
	 * Draws it centered on x, y.
	 *
	 * @param scale screen pixels per font pixel
	 * @param color ARGB
	 */
	public void draw(HudCanvas canvas, double x, double y, int scale, int color) {
		if (color >>> 24 < Compass.MIN_ALPHA) {
			return;
		}
		int left = (int) Math.round(x - WIDTH * scale / 2.0);
		int top = (int) Math.round(y - rows.length * scale / 2.0);
		fill(canvas, left + scale, top + scale, scale, darken(color));
		fill(canvas, left, top, scale, color);
	}

	/** Text centered on x, with its top at y. */
	public static void label(HudCanvas canvas, String text, double x, int y, int scale, int color) {
		if (color >>> 24 < Compass.MIN_ALPHA) {
			return;
		}
		// Every glyph has a blank column after it; leave the last one out when centering.
		int width = (canvas.textWidth(text) - 1) * scale;
		canvas.text(text, (int) Math.round(x - width / 2.0), y, scale, color, true);
	}

	private void fill(HudCanvas canvas, int left, int top, int scale, int color) {
		for (int row = 0; row < rows.length; row++) {
			int start = left + (WIDTH - rows[row]) / 2 * scale;
			canvas.fill(start, top + row * scale, start + rows[row] * scale, top + (row + 1) * scale, color);
		}
	}

	/** The same shade Minecraft uses behind text. */
	static int darken(int color) {
		return (color & 0xFCFCFC) >> 2 | color & 0xFF000000;
	}
}
