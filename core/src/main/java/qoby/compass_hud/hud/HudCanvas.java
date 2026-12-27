package qoby.compass_hud.hud;

/**
 * The drawing calls the compass needs. Units are real screen pixels, not GUI pixels, so the
 * strip can roll smoothly at any GUI scale. Colors are ARGB.
 */
public interface HudCanvas {
	int width();

	int height();

	/** Screen pixels per GUI pixel. */
	double guiScale();

	void fill(int left, int top, int right, int bottom, int color);

	/** Width in font pixels, before any scaling. */
	int textWidth(String text);

	/** Draws text whose top left is at x, y, with each font pixel taking scale screen pixels. */
	void text(String text, int x, int y, int scale, int color, boolean shadow);
}
