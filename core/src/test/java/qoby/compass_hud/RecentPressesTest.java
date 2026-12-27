package qoby.compass_hud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecentPressesTest {
	private final RecentPresses presses = new RecentPresses();

	@Test
	void eachPressCountsOnce() {
		presses.add("key.mouse.middle");
		assertFalse(presses.take("key.mouse.4"));
		assertTrue(presses.take("key.mouse.middle"));
		assertFalse(presses.take("key.mouse.middle"));
	}

	@Test
	void pressesWhileTheHudIsHiddenAreForgotten() throws InterruptedException {
		presses.add("key.mouse.middle");
		Thread.sleep(300);
		assertFalse(presses.take("key.mouse.middle"));
	}
}
