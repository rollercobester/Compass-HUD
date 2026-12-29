package qoby.compass_hud.platform;

/** Which loader is running. Loader classes differ, so this is all reflection. */
public enum Platform {
	FABRIC("fabric"),
	FORGE("forge"),
	NEOFORGE("neoforge");

	private static final Platform CURRENT = detect();

	public final String id;

	Platform(String id) {
		this.id = id;
	}

	public static Platform current() {
		return CURRENT;
	}

	private static Platform detect() {
		if (exists("net.fabricmc.loader.api.FabricLoader")) {
			return FABRIC;
		}
		return exists("net.neoforged.fml.loading.FMLLoader") ? NEOFORGE : FORGE;
	}

	public boolean isClient() {
		if (this == FABRIC) {
			// Only registered as a client entrypoint.
			return true;
		}
		try {
			String environment = this == NEOFORGE
					? "net.neoforged.fml.loading.FMLEnvironment"
					: "net.minecraftforge.fml.loading.FMLEnvironment";
			Object side;
			if (!exists(environment)) {
				// Forge until 1.12.2. Its classes were somewhere else on 1.7.10.
				String moved = "net.minecraftforge.fml.relauncher.FMLLaunchHandler";
				side = find(exists(moved) ? moved : "cpw.mods.fml.relauncher.FMLLaunchHandler").getMethod("side").invoke(null);
			} else {
				try {
					side = find(environment).getField("dist").get(null);
				} catch (NoSuchFieldException e) {
					side = find(environment).getMethod("getDist").invoke(null);
				}
			}
			return "CLIENT".equals(String.valueOf(side));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to tell client from server on " + id, e);
		}
	}

	private static boolean exists(String name) {
		try {
			find(name);
			return true;
		} catch (ClassNotFoundException e) {
			return false;
		}
	}

	private static Class<?> find(String name) throws ClassNotFoundException {
		return Class.forName(name, false, Platform.class.getClassLoader());
	}
}
