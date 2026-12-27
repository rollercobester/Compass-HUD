package qoby.compass_hud.settings;

import qoby.compass_hud.hud.HudCanvas;

/**
 * Buttons and sliders. Minecraft's own changed in nearly every version, so menus draw theirs through
 * HudCanvas; each adapter only wraps them in a Screen and passes the mouse and what is typed.
 */
public abstract class Menu {
	/** What typed gets for these keys. */
	public static final int BACKSPACE = '\b';
	public static final int ENTER = '\r';

	private static final int CONTROL = 0xFF2B2B2B;
	private static final int OUTLINE = 0xFF000000;
	private static final int HOVERED = 0xFFFFFFFF;
	private static final int HANDLE = 0xFFC0C0C0;
	protected static final int TEXT = 0xFFFFFFFF;

	// GUI pixels. Everything has to fit in 320x240, the least Minecraft scales down to.
	protected static final int COLUMN = 200;
	protected static final int ROW = 20;
	protected static final int GAP = 4;

	protected HudCanvas canvas;
	/** Screen pixels per GUI pixel. */
	protected int scale;
	protected boolean clicked;
	protected boolean mouseDown;
	private int mouseX;
	private int mouseY;

	/** False until the button is up, so the click that opened the menu does not press anything. */
	private boolean ready;
	private Object dragged;
	private boolean closed;

	/** True once the screen should go back to its parent. */
	public final boolean closed() {
		return closed;
	}

	protected final void close() {
		closed = true;
	}

	/** Draws a frame and handles the mouse. Positions are in screen pixels, like the canvas. */
	public final void render(HudCanvas canvas, int mouseX, int mouseY, boolean down) {
		this.canvas = canvas;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		scale = Math.max(1, (int) Math.round(canvas.guiScale()));
		clicked = down && ready && !mouseDown;
		ready |= !down;
		mouseDown = down;
		if (!down) {
			dragged = null;
		}
		draw();
	}

	protected abstract void draw();

	/** A character, BACKSPACE or ENTER. Repeats while held. */
	public void typed(int character) {
	}

	/** True from the click on the slider until the button is up, wherever the mouse goes. */
	protected final boolean drags(Object slider, int x, int y, int width, int height) {
		if (clicked && hovers(x, y, width, height)) {
			dragged = slider;
		}
		return dragged == slider;
	}

	/** Where the mouse is along a slider: 0 at its left end and 1 at its right, or beyond. */
	protected final double mouseAlong(int x, int width) {
		return (mouseX - x - handle() / 2.0) / (width - handle());
	}

	protected final void slider(Object slider, String label, double position, int fill, int x, int y, int width, int height) {
		boolean active = dragged == slider || dragged == null && hovers(x, y, width, height);
		box(x, y, width, height, active);
		int handleX = x + (int) Math.round(position * (width - handle()));
		canvas.fill(x + scale, y + scale, Math.max(x + scale, handleX), y + height - scale, fill);
		canvas.fill(handleX, y, handleX + handle(), y + height, active ? HOVERED : HANDLE);
		centered(label, x, y, width, height);
	}

	private int handle() {
		return 4 * scale;
	}

	/** True when it is clicked. */
	protected final boolean button(String label, int x, int y, int width, int height) {
		boolean hovered = dragged == null && hovers(x, y, width, height);
		box(x, y, width, height, hovered);
		centered(label, x, y, width, height);
		return clicked && hovered;
	}

	protected final void box(int x, int y, int width, int height, boolean highlighted) {
		canvas.fill(x, y, x + width, y + height, highlighted ? HOVERED : OUTLINE);
		canvas.fill(x + scale, y + scale, x + width - scale, y + height - scale, CONTROL);
	}

	private void centered(String text, int x, int y, int width, int height) {
		int textWidth = (canvas.textWidth(text) - 1) * scale;
		canvas.text(text, x + (width - textWidth) / 2, textTop(y, height), scale, TEXT, true);
	}

	protected final int textTop(int y, int height) {
		return y + (height - 7 * scale) / 2;
	}

	private boolean hovers(int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
}
