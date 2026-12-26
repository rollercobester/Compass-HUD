package qoby.compass_hud.platform;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TargetTest {
	private static String pick(String loader, String minecraft) throws IOException {
		List<Target> targets = Target.parse(new BufferedReader(new StringReader(
				"# comment\na|forge|1.8|\nb|forge|1.13|\nc|forge,neoforge|1.21|GuiMixin\nd|fabric|1.14|\ne|fabric,forge,neoforge|26.1|GuiMixin\n")));
		Target target = Target.select(targets, loader, minecraft);
		return target == null ? null : target.id;
	}

	@Test
	void picksTheNewestTargetThatIsNotTooNew() throws IOException {
		assertEquals("a", pick("forge", "1.8"));
		assertEquals("a", pick("forge", "1.12.2"));
		assertEquals("b", pick("forge", "1.20.4"));
		assertEquals("c", pick("neoforge", "1.21.11"));
		assertEquals("d", pick("fabric", "1.21-rc1"));
		assertEquals("e", pick("fabric", "26.4.1"));
	}

	@Test
	void noTargetForLoadersThatStartLater() throws IOException {
		assertNull(pick("fabric", "1.12.2"));
		assertNull(pick("neoforge", "1.20.1"));
	}
}
