package qoby.compass_hud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PackMetadataTest {
	/** 26.x crashes at startup if a pack covering several formats goes below 15. */
	@Test
	void packFormatsAreAcceptedByNewMinecraft() throws IOException {
		try (Reader reader = new InputStreamReader(
				CompassHud.class.getResourceAsStream("/pack.mcmeta"), StandardCharsets.UTF_8)) {
			JsonObject pack = new JsonParser().parse(reader).getAsJsonObject().getAsJsonObject("pack");
			int min = pack.get("min_format").getAsInt();
			assertTrue(min >= 15);
			assertEquals(min, pack.get("pack_format").getAsInt());
			assertEquals(min, pack.getAsJsonArray("supported_formats").get(0).getAsInt());
		}
	}
}
