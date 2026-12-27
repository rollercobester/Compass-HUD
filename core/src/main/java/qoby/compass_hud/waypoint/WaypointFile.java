package qoby.compass_hud.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import qoby.compass_hud.CompassHud;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Where the waypoints of one world or server are kept. A world's are in its own folder, so they are
 * copied and deleted with it. Servers have a file each in the game directory.
 */
public final class WaypointFile {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String DEFAULT_PORT = ":25565";
	/** Systems hand out ports from here up, so a game opened to LAN has another one each time. */
	private static final int FIRST_RANDOM_PORT = 32768;

	private static final class Contents {
		List<Entry> waypoints = new ArrayList<>();
	}

	private static final class Entry {
		String name;
		String color;
		String dimension;
		double x;
		double y;
		double z;
		/** Of the block, or missing in the air. */
		String side;
	}

	private final Path path;
	/** Not made if missing: it is a world that was deleted. */
	private final Path world;

	private WaypointFile(Path path, Path world) {
		this.path = path;
		this.world = world;
	}

	public static WaypointFile ofWorld(File folder) {
		Path world = folder.toPath().toAbsolutePath().normalize();
		return new WaypointFile(world.resolve("compass-hud-waypoints.json"), world);
	}

	/** @param name what the server list calls it, which for a LAN game is the host and their world */
	public static WaypointFile ofServer(File gameDirectory, String address, String name) {
		return new WaypointFile(gameDirectory.toPath().resolve("compass-hud/servers")
				.resolve(fileName(address, name) + ".json"), null);
	}

	static String fileName(String address, String name) {
		String id = address.trim().toLowerCase(Locale.ROOT);
		if (id.endsWith(DEFAULT_PORT)) {
			id = id.substring(0, id.length() - DEFAULT_PORT.length());
		}
		if (name != null && isLanGame(id)) {
			id = "lan " + name;
		}
		String safe = id.replaceAll("[^A-Za-z0-9._-]", "_");
		if (safe.length() > 80) {
			safe = safe.substring(0, 80);
		}
		// Keeps apart the ones that only differ in what was replaced.
		return safe.equals(id) ? id : safe + "-" + Integer.toHexString(id.hashCode());
	}

	private static boolean isLanGame(String address) {
		if (!address.matches("(10|127|169\\.254|192\\.168|172\\.(1[6-9]|2\\d|3[01]))\\.[\\d.]+:\\d{1,5}")) {
			return false;
		}
		return Integer.parseInt(address.substring(address.indexOf(':') + 1)) >= FIRST_RANDOM_PORT;
	}

	List<Waypoint> load() {
		List<Waypoint> waypoints = new ArrayList<>();
		if (!Files.exists(path)) {
			return waypoints;
		}
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			Contents contents = GSON.fromJson(reader, Contents.class);
			if (contents != null && contents.waypoints != null) {
				for (Entry entry : contents.waypoints) {
					if (entry != null && entry.dimension != null) {
						waypoints.add(read(entry));
					}
				}
			}
			return waypoints;
		} catch (IOException | JsonParseException | IllegalArgumentException e) {
			CompassHud.LOGGER.error("Unable to read {}: {}", path, e.getMessage());
			setAside();
			return new ArrayList<>();
		}
	}

	/** So that saving does not replace a file that could still be repaired by hand. */
	private void setAside() {
		try {
			Files.move(path, path.resolveSibling(path.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			CompassHud.LOGGER.error("Unable to rename {}: {}", path, e.getMessage());
		}
	}

	void save(List<Waypoint> waypoints) {
		if (world != null && !Files.isDirectory(world)) {
			return;
		}
		Contents contents = new Contents();
		for (Waypoint waypoint : waypoints) {
			contents.waypoints.add(write(waypoint));
		}
		Path unfinished = path.resolveSibling(path.getFileName() + ".tmp");
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(unfinished, StandardCharsets.UTF_8)) {
				GSON.toJson(contents, writer);
			}
			Files.move(unfinished, path, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			CompassHud.LOGGER.error("Unable to write {}: {}", path, e.getMessage());
		}
	}

	private static Waypoint read(Entry entry) {
		Target place = entry.side == null
				? Target.air(entry.x, entry.y, entry.z)
				: Target.side(entry.x, entry.y, entry.z, Target.SIDES.indexOf(entry.side));
		int rgb = entry.color == null ? 0xFFFFFF : Integer.parseInt(entry.color.replace("#", ""), 16) & 0xFFFFFF;
		Waypoint waypoint = new Waypoint(place, entry.dimension, rgb);
		waypoint.name = entry.name == null ? "" : entry.name;
		return waypoint;
	}

	private static Entry write(Waypoint waypoint) {
		Entry entry = new Entry();
		entry.name = waypoint.name;
		entry.color = String.format("#%06X", waypoint.rgb);
		entry.dimension = waypoint.dimension;
		entry.x = waypoint.place.x;
		entry.y = waypoint.place.y;
		entry.z = waypoint.place.z;
		entry.side = waypoint.place.sideName();
		return entry;
	}
}
