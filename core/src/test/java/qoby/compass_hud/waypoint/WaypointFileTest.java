package qoby.compass_hud.waypoint;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WaypointFileTest {
	private static final String OVERWORLD = "minecraft:overworld";

	@TempDir
	Path folder;

	private WaypointFile world() {
		return WaypointFile.ofWorld(folder.toFile());
	}

	private Waypoints join(WaypointFile file) {
		Waypoints waypoints = new Waypoints();
		waypoints.enter(new Object(), () -> file);
		return waypoints;
	}

	@Test
	void waypointsAreThereAfterARestart() {
		Waypoints waypoints = join(world());
		for (int side = 0; side < 6; side++) {
			waypoints.place(Target.side(-20, 65.5, 7, side), OVERWORLD);
		}
		waypoints.place(Target.air(-2.1, 200.7, 3), "minecraft:the_nether");

		List<Waypoint> loaded = world().load();
		assertEquals(7, loaded.size());
		for (int side = 0; side < 6; side++) {
			assertTrue(loaded.get(side).place.isSameSide(Target.side(-20, 65.5, 7, side)), "side " + side);
		}
		Waypoint first = loaded.get(0);
		assertEquals(Target.side(-20, 65.5, 7, 0).y, first.place.y);
		assertEquals(0xFF5C5C, first.rgb);
		assertEquals(OVERWORLD, first.dimension);
		assertNull(loaded.get(6).place.sideName());
		assertEquals(200.5, loaded.get(6).place.y);
		assertEquals("minecraft:the_nether", loaded.get(6).dimension);
	}

	@Test
	void editsAreSavedOnceTheMenuCloses() {
		Waypoints waypoints = join(world());
		waypoints.place(Target.side(20, 65.5, 0.5, 4), OVERWORLD);
		waypoints.saveEdits();
		Waypoint placed = waypoints.all().get(0);
		WaypointMenu menu = new WaypointMenu(placed, waypoints::edited, () -> waypoints.remove(placed));
		"H\u00f6me \u5bb6".codePoints().forEach(menu::typed);
		assertEquals("", world().load().get(0).name);
		waypoints.saveEdits();
		assertEquals("H\u00f6me \u5bb6", world().load().get(0).name);

		waypoints.remove(placed);
		assertTrue(world().load().isEmpty());
	}

	@Test
	void leavingSavesEditsAndEachWorldHasItsOwn() throws Exception {
		Path other = Files.createDirectory(folder.resolve("other"));
		Waypoints waypoints = join(world());
		waypoints.place(Target.side(20, 65.5, 0.5, 4), OVERWORLD);
		waypoints.all().get(0).name = "Home";
		waypoints.edited();
		waypoints.enter(new Object(), () -> WaypointFile.ofWorld(other.toFile()));
		assertTrue(waypoints.all().isEmpty());
		waypoints.enter(new Object(), this::world);
		assertEquals("Home", waypoints.all().get(0).name);
	}

	@Test
	void aDeletedWorldIsNotBroughtBack() throws Exception {
		Path gone = folder.resolve("gone");
		join(WaypointFile.ofWorld(gone.toFile())).place(Target.air(0, 0, 0), OVERWORLD);
		assertFalse(Files.exists(gone));
	}

	@Test
	void aBrokenFileIsKeptForRepair() throws Exception {
		Path file = folder.resolve("compass-hud-waypoints.json");
		for (String broken : new String[]{"{\"waypoints\": [{", "{\"waypoints\": [{\"dimension\": \"a\", \"color\": \"red\"}]}", "[]"}) {
			Files.write(file, broken.getBytes(StandardCharsets.UTF_8));
			Waypoints waypoints = join(world());
			waypoints.place(Target.air(0, 0, 0), OVERWORLD);
			assertEquals(1, world().load().size());
			Path kept = folder.resolve("compass-hud-waypoints.json.broken");
			assertEquals(broken, new String(Files.readAllBytes(kept), StandardCharsets.UTF_8));
		}
	}

	@Test
	void serversAreToldApart() {
		assertEquals("play.example.com", WaypointFile.fileName(" Play.Example.com:25565", "A"));
		assertNotEquals(WaypointFile.fileName("a.com:25566", "A"), WaypointFile.fileName("a.com:25567", "A"));
		// A LAN game has another port each time, and is told apart by its name.
		String lan = WaypointFile.fileName("192.168.1.5:54321", "Coby - World");
		assertEquals(lan, WaypointFile.fileName("192.168.1.7:61234", "Coby - World"));
		assertNotEquals(lan, WaypointFile.fileName("192.168.1.5:54321", "Coby - Other"));
		assertNotEquals(WaypointFile.fileName("192.168.1.5:25566", "A"), WaypointFile.fileName("192.168.1.6:25566", "A"));
		assertTrue(WaypointFile.fileName("[::1]:25566", "A").matches("[a-z0-9._-]+"));

		WaypointFile server = WaypointFile.ofServer(folder.toFile(), "a.com", "A");
		join(server).place(Target.air(0, 0, 0), OVERWORLD);
		assertEquals(1, WaypointFile.ofServer(folder.toFile(), "A.com:25565", "B").load().size());
	}

	@Test
	void dimensionsHaveTheSameNameInEveryVersion() {
		assertEquals(OVERWORLD, Dimension.numbered(0));
		assertEquals(OVERWORLD, Dimension.of("ResourceKey[minecraft:dimension / minecraft:overworld]"));
		assertEquals("7", Dimension.numbered(7));
	}
}
