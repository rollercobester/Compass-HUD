package qoby.compass_hud.settings;

import qoby.compass_hud.ConfigFile;
import qoby.compass_hud.hud.Compass;
import qoby.compass_hud.hud.CompassConfig;
import qoby.compass_hud.hud.HudCanvas;

/**
 * The settings screen. Minecraft's own buttons and sliders changed in nearly every version, so
 * this draws its own through HudCanvas; each adapter only wraps it in a Screen and passes the mouse.
 */
public final class SettingsMenu {
	private static final int BACKDROP = 0xC0101010;
	private static final int CONTROL = 0xFF2B2B2B;
	private static final int FILLED = 0xFF4A5A6A;
	private static final int OUTLINE = 0xFF000000;
	private static final int HOVERED = 0xFFFFFFFF;
	private static final int HANDLE = 0xFFC0C0C0;
	private static final int TEXT = 0xFFFFFFFF;

	// GUI pixels. Everything has to fit in 320x240, the least Minecraft scales down to.
	private static final int COLUMN = 200;
	private static final int ROW = 20;
	private static final int GAP = 4;
	/** Down from the middle, to leave room for the compass. */
	private static final int SHIFT = 12;

	private final ConfigFile file;
	private final double heading;

	private HudCanvas canvas;
	private CompassConfig config;
	private int scale;
	private int mouseX;
	private int mouseY;
	private boolean clicked;

	/** False until the button is up, so the click that opened the screen does not press anything. */
	private boolean ready;
	private boolean wasDown;
	private Setting dragged;
	private boolean changed;
	private boolean closed;

	/** @param heading what the preview faces */
	public SettingsMenu(ConfigFile file, double heading) {
		this.file = file;
		this.heading = heading;
	}

	/** True once Done is pressed. The screen should go back to its parent on its next tick. */
	public boolean closed() {
		return closed;
	}

	/** Draws a frame and handles the mouse. Positions are in screen pixels, like the canvas. */
	public void render(HudCanvas canvas, int height, int mouseX, int mouseY, boolean down) {
		this.canvas = canvas;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		config = file.get();
		scale = Math.max(1, (int) Math.round(canvas.guiScale()));
		clicked = down && ready && !wasDown;
		ready |= !down;
		wasDown = down;
		if (!down) {
			dragged = null;
			if (changed) {
				changed = false;
				file.save();
			}
		}

		canvas.fill(0, 0, canvas.width(), height, BACKDROP);

		int width = COLUMN * scale;
		int rowHeight = ROW * scale;
		int pitch = (ROW + GAP) * scale;
		int x = (canvas.width() - width) / 2;
		int y = (height - pitch * (Setting.ALL.size() + 1)) / 2 + SHIFT * scale;
		for (Setting setting : Setting.ALL) {
			if (!setting.isToggle()) {
				slider(setting, x, y, width, rowHeight);
			} else if (button(setting.label(config), x, y, width, rowHeight)) {
				setting.flip(config);
				changed = true;
			}
			y += pitch;
		}
		int half = (width - GAP * scale) / 2;
		if (button("Reset", x, y, half, rowHeight)) {
			file.reset();
			config = file.get();
		}
		if (button("Done", x + width - half, y, half, rowHeight)) {
			closed = true;
		}
		Compass.render(canvas, heading, config);
	}

	private void slider(Setting setting, int x, int y, int width, int height) {
		int handle = 4 * scale;
		if (clicked && hovers(x, y, width, height)) {
			dragged = setting;
		}
		if (dragged == setting) {
			setting.setPosition(config, (mouseX - x - handle / 2.0) / (width - handle));
			changed = true;
		}
		boolean active = dragged == setting || dragged == null && hovers(x, y, width, height);
		box(x, y, width, height, active);
		int handleX = x + (int) Math.round(setting.position(config) * (width - handle));
		canvas.fill(x + scale, y + scale, Math.max(x + scale, handleX), y + height - scale, FILLED);
		canvas.fill(handleX, y, handleX + handle, y + height, active ? HOVERED : HANDLE);
		centered(setting.label(config), x, y, width, height);
	}

	private boolean button(String label, int x, int y, int width, int height) {
		boolean hovered = dragged == null && hovers(x, y, width, height);
		box(x, y, width, height, hovered);
		centered(label, x, y, width, height);
		return clicked && hovered;
	}

	private void box(int x, int y, int width, int height, boolean highlighted) {
		canvas.fill(x, y, x + width, y + height, highlighted ? HOVERED : OUTLINE);
		canvas.fill(x + scale, y + scale, x + width - scale, y + height - scale, CONTROL);
	}

	private void centered(String text, int x, int y, int width, int height) {
		int textWidth = (canvas.textWidth(text) - 1) * scale;
		canvas.text(text, x + (width - textWidth) / 2, y + (height - 7 * scale) / 2, scale, TEXT, true);
	}

	private boolean hovers(int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
}
