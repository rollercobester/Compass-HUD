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

/** One adapter in the jar. The build writes the list from gradle/targets.json. */
public final class Target {
	public final String id;
	public final List<String> mixins;
	private final List<String> loaders;
	private final String from;

	private Target(String id, List<String> loaders, String from, List<String> mixins) {
		this.id = id;
		this.loaders = loaders;
		this.from = from;
		this.mixins = mixins;
	}

	/** The adapter for the running game, or null if this loader has none that old. */
	public static Target current() {
		return select(load(), Platform.current().id, Platform.current().minecraftVersion());
	}

	static Target select(List<Target> targets, String loader, String minecraft) {
		Target best = null;
		for (Target target : targets) {
			if (target.loaders.contains(loader) && compare(target.from, minecraft) <= 0
					&& (best == null || compare(target.from, best.from) > 0)) {
				best = target;
			}
		}
		return best;
	}

	static List<Target> parse(BufferedReader reader) throws IOException {
		List<Target> targets = new ArrayList<>();
		String line;
		while ((line = reader.readLine()) != null) {
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			String[] parts = line.split("\\|", -1);
			targets.add(new Target(parts[0], split(parts[1]), parts[2], split(parts[3])));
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

	static int compare(String left, String right) {
		int[] a = numbers(left);
		int[] b = numbers(right);
		for (int i = 0; i < Math.max(a.length, b.length); i++) {
			int order = Integer.compare(i < a.length ? a[i] : 0, i < b.length ? b[i] : 0);
			if (order != 0) {
				return order;
			}
		}
		return 0;
	}

	/** 1.21.4 to {1, 21, 4}. Anything after the numbers, such as -rc1, is ignored. */
	private static int[] numbers(String version) {
		String[] parts = version.split("[^0-9.]", 2)[0].split("\\.");
		int[] numbers = new int[parts.length];
		for (int i = 0; i < parts.length; i++) {
			if (parts[i].isEmpty()) {
				throw new IllegalArgumentException("Bad Minecraft version: " + version);
			}
			numbers[i] = Integer.parseInt(parts[i]);
		}
		return numbers;
	}
}
