package qoby.compass_hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import qoby.compass_hud.hud.CompassConfig;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** config/compass-hud.json. Edits show up in the running game within a second. */
public final class ConfigFile {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final long CHECK_INTERVAL_NANOS = 1_000_000_000L;

	private final File file;
	private CompassConfig config = new CompassConfig();
	private long lastModified;
	private long lastCheck;

	public ConfigFile(File file) {
		this.file = file;
		if (file.exists()) {
			load();
		} else {
			save();
		}
		lastCheck = System.nanoTime();
	}

	public CompassConfig get() {
		long now = System.nanoTime();
		if (now - lastCheck >= CHECK_INTERVAL_NANOS) {
			lastCheck = now;
			if (file.lastModified() != lastModified && file.exists()) {
				load();
			}
		}
		return config;
	}

	private void load() {
		lastModified = file.lastModified();
		try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
			CompassConfig loaded = GSON.fromJson(reader, CompassConfig.class);
			if (loaded != null) {
				loaded.validate();
				config = loaded;
			}
		} catch (IOException | JsonParseException e) {
			// Keep the last good settings and leave the file alone so the typo can be fixed.
			CompassHud.LOGGER.error("Unable to read {}: {}", file, e.getMessage());
		}
	}

	/** Back to the defaults, on disk too. */
	public void reset() {
		config = new CompassConfig();
		save();
	}

	/** Writes changes made to what get() returned. */
	public void save() {
		try {
			Files.createDirectories(file.toPath().getParent());
			try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
				GSON.toJson(config, writer);
			}
			lastModified = file.lastModified();
		} catch (IOException e) {
			CompassHud.LOGGER.error("Unable to write {}: {}", file, e.getMessage());
		}
	}
}
