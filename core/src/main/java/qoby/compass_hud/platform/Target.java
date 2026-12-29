package qoby.compass_hud.platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** One adapter in the jar. The build writes the list, with one adapter for each loader. */
public final class Target {
	public final String id;
	public final List<String> mixins;
	private final List<String> loaders;

	private Target(String id, List<String> loaders, List<String> mixins) {
		this.id = id;
		this.loaders = loaders;
		this.mixins = mixins;
	}

	/** The adapter for the running loader. */
	public static Target current() {
		return select(load(), Platform.current().id);
	}

	static Target select(List<Target> targets, String loader) {
		for (Target target : targets) {
			if (target.loaders.contains(loader)) {
				return target;
			}
		}
		throw new IllegalStateException("This jar is not for " + loader);
	}

	static List<Target> parse(BufferedReader reader) throws IOException {
		List<Target> targets = new ArrayList<>();
		String line;
		while ((line = reader.readLine()) != null) {
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			String[] parts = line.split("\\|", -1);
			targets.add(new Target(parts[0], split(parts[1]), split(parts[2])));
		}
		return targets;
	}

	private static List<Target> load() {
		InputStream in = Target.class.getResourceAsStream("/compass_hud.targets");
		if (in == null) {
			throw new IllegalStateException("compass_hud.targets is missing from the jar");
		}
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			return parse(reader);
		} catch (IOException e) {
			throw new IllegalStateException("Unable to read compass_hud.targets", e);
		}
	}

	private static List<String> split(String list) {
		return list.isEmpty() ? Collections.<String>emptyList() : Arrays.asList(list.split(","));
	}
}
