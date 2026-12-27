package qoby.compass_hud.waypoint;

import qoby.compass_hud.settings.Menu;

/**
 * Changes or deletes one waypoint. It sits below the middle of the screen with nothing behind it, so
 * the waypoint stays in view and shows each change right away.
 */
public final class WaypointMenu extends Menu {
	private static final int MAX_NAME_LENGTH = 32;
	private static final int PLACEHOLDER = 0xFF808080;

	// GUI pixels.
	private static final int BELOW_MIDDLE = 28;
	private static final int COLOR_ROW = 12;
	private static final int COLOR_GAP = 2;
	private static final int PADDING = 6;

	private static final long BLINK_MILLIS = 500;

	private enum Channel {
		RED("Red", 16, 0xFF8A3A3A),
		GREEN("Green", 8, 0xFF357A3C),
		BLUE("Blue", 0, 0xFF3A569A);

		final String label;
		final int shift;
		final int fill;

		Channel(String label, int shift, int fill) {
			this.label = label;
			this.shift = shift;
			this.fill = fill;
		}
	}

	private final Waypoint waypoint;
	private final Runnable edited;
	private final Runnable delete;

	public WaypointMenu(Waypoint waypoint, Runnable edited, Runnable delete) {
		this.waypoint = waypoint;
		this.edited = edited;
		this.delete = delete;
	}

	@Override
	public void typed(int character) {
		String name = waypoint.name;
		if (character == ENTER) {
			close();
		} else if (character == BACKSPACE) {
			if (!name.isEmpty()) {
				waypoint.name = name.substring(0, name.offsetByCodePoints(name.length(), -1));
				edited.run();
			}
		} else if (character >= ' ' && character != 127 && character != '\u00a7'
				&& name.codePointCount(0, name.length()) < MAX_NAME_LENGTH) {
			// The paragraph sign is left out because Minecraft takes it for the start of a color code.
			waypoint.name = name + new String(Character.toChars(character));
			edited.run();
		}
	}

	@Override
	protected void draw() {
		int width = COLUMN * scale;
		int rowHeight = ROW * scale;
		int x = (canvas.width() - width) / 2;
		int y = canvas.height() / 2 + BELOW_MIDDLE * scale;
		nameField(x, y, width, rowHeight);
		y += (ROW + GAP) * scale;
		for (Channel channel : Channel.values()) {
			color(channel, x, y, width, COLOR_ROW * scale);
			y += (COLOR_ROW + COLOR_GAP) * scale;
		}
		y += (GAP - COLOR_GAP) * scale;
		int half = (width - GAP * scale) / 2;
		if (button("Delete", x, y, half, rowHeight)) {
			delete.run();
			close();
		}
		if (button("Done", x + width - half, y, half, rowHeight)) {
			close();
		}
	}

	/** Always takes what is typed, since there is nothing else to type into. */
	private void nameField(int x, int y, int width, int height) {
		box(x, y, width, height, true);
		String shown = waypoint.name;
		int room = width / scale - 2 * PADDING;
		while (canvas.textWidth(shown) > room) {
			shown = shown.substring(shown.offsetByCodePoints(0, 1));
		}
		int left = x + PADDING * scale;
		int top = textTop(y, height);
		if (shown.isEmpty()) {
			canvas.text("Name", left + 2 * scale, top, scale, PLACEHOLDER, true);
		} else {
			canvas.text(shown, left, top, scale, TEXT, true);
		}
		if (System.currentTimeMillis() / BLINK_MILLIS % 2 == 0) {
			int caret = left + canvas.textWidth(shown) * scale;
			canvas.fill(caret, top - scale, caret + scale, top + 8 * scale, TEXT);
		}
	}

	private void color(Channel channel, int x, int y, int width, int height) {
		if (drags(channel, x, y, width, height)) {
			int value = (int) Math.round(255 * Math.max(0, Math.min(1, mouseAlong(x, width))));
			waypoint.rgb = waypoint.rgb & ~(0xFF << channel.shift) | value << channel.shift;
			edited.run();
		}
		int value = waypoint.rgb >> channel.shift & 0xFF;
		slider(channel, channel.label + ": " + value, value / 255.0, channel.fill, x, y, width, height);
	}
}
