package qoby.compass_hud.waypoint;

/** Names dimensions the same way in every version, so a world keeps its waypoints when it is updated. */
public final class Dimension {
	private Dimension() {
	}

	/** Before 1.13 they only had numbers. */
	public static String numbered(int id) {
		switch (id) {
			case 0:
				return "minecraft:overworld";
			case -1:
				return "minecraft:the_nether";
			case 1:
				return "minecraft:the_end";
			default:
				return Integer.toString(id);
		}
	}

	/** @param key prints as "ResourceKey[minecraft:dimension / minecraft:overworld]". Its methods were renamed, that was not. */
	public static String of(Object key) {
		String text = key.toString();
		int start = text.indexOf(" / ");
		return start >= 0 && text.endsWith("]") ? text.substring(start + 3, text.length() - 1) : text;
	}
}
