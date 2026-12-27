package qoby.compass_hud.adapter;

import org.lwjgl.opengl.GL11;
import qoby.compass_hud.hud.HudCanvas;

/**
 * Before 1.16 there is no matrix stack to pass around. Minecraft's own wrappers for this moved
 * and were renamed between 1.7 and 1.15, but plain OpenGL is the same on all of them.
 */
abstract class LegacyCanvas implements HudCanvas {
	private final int width;
	private final int height;
	private final double guiScale;

	LegacyCanvas(int width, int height, double guiScale) {
		this.width = width;
		this.height = height;
		this.guiScale = guiScale;
	}

	abstract void drawText(String text, int color, boolean shadow);

	/** Call around a frame's drawing to switch from GUI pixels to screen pixels. */
	void begin() {
		GL11.glPushMatrix();
		GL11.glScaled(1 / guiScale, 1 / guiScale, 1);
	}

	void end() {
		GL11.glPopMatrix();
	}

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
		// Minecraft caches GL state, so everything changed here has to be put back.
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f((color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, (color >>> 24) / 255f);
		GL11.glBegin(GL11.GL_QUADS);
		GL11.glVertex2f(left, bottom);
		GL11.glVertex2f(right, bottom);
		GL11.glVertex2f(right, top);
		GL11.glVertex2f(left, top);
		GL11.glEnd();
		GL11.glPopAttrib();
	}

	@Override
	public void text(String text, int x, int y, int scale, int color, boolean shadow) {
		boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 0);
		GL11.glScalef(scale, scale, 1);
		drawText(text, color, shadow);
		GL11.glPopMatrix();
		if (!blend) {
			GL11.glDisable(GL11.GL_BLEND);
		}
	}
}
