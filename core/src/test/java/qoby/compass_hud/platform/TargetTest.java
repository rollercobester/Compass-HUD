package qoby.compass_hud.platform;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TargetTest {
	private static Target pick(String loader) throws IOException {
		List<Target> targets = Target.parse(new BufferedReader(new StringReader(
				"# comment\na|forge|\nb|fabric|BossBarMixin,GuiMixin\n")));
		return Target.select(targets, loader);
	}

	@Test
	void picksTheRunningLoadersTarget() throws IOException {
		assertEquals("a", pick("forge").id);
		assertEquals(Collections.emptyList(), pick("forge").mixins);
		assertEquals("b", pick("fabric").id);
		assertEquals(Arrays.asList("BossBarMixin", "GuiMixin"), pick("fabric").mixins);
	}

	@Test
	void failsForLoadersTheJarIsNotFor() {
		assertThrows(IllegalStateException.class, () -> pick("neoforge"));
	}
}
