package qoby.compass_hud;

import java.util.HashMap;
import java.util.Map;

/** Key presses that no frame has looked at yet. */
final class RecentPresses {
	/** Input is handled right before a frame is drawn. Anything older was pressed while the HUD was hidden. */
	private static final long LIFETIME_NANOS = 250_000_000L;

	private final Map<String, Long> times = new HashMap<>();

	void add(String key) {
		times.put(key, System.nanoTime());
	}

	/** True once for each press. */
	boolean take(String key) {
		Long time = times.remove(key);
		return time != null && System.nanoTime() - time < LIFETIME_NANOS;
	}
}
