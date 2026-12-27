package qoby.compass_hud.platform;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Field;

/** Which loader and Minecraft version is running. Loader classes differ, so most of it is reflection. */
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

	public String minecraftVersion() {
		try {
			switch (this) {
				case FABRIC:
					return FabricVersion.get();
				case NEOFORGE:
					return fmlVersion("net.neoforged.fml.loading.FMLLoader");
				default:
					return exists("net.minecraftforge.fml.loading.FMLLoader")
							? fmlVersion("net.minecraftforge.fml.loading.FMLLoader")
							: (String) find(oldForge("common.Loader")).getField("MC_VERSION").get(null);
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Unable to read the Minecraft version from " + id, e);
		}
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
				side = find(oldForge("relauncher.FMLLaunchHandler")).getMethod("side").invoke(null);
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

	private static String fmlVersion(String loaderName) throws ReflectiveOperationException {
		Class<?> loader = find(loaderName);
		Object info;
		try {
			info = loader.getMethod("versionInfo").invoke(null);
		} catch (NoSuchMethodException e) {
			Object instance;
			try {
				// NeoForge 1.21.9+
				instance = loader.getMethod("getCurrent").invoke(null);
			} catch (NoSuchMethodException old) {
				// Forge 1.13 - 1.16
				Field version = loader.getDeclaredField("mcVersion");
				version.setAccessible(true);
				return (String) version.get(null);
			}
			info = loader.getMethod("getVersionInfo").invoke(instance);
		}
		return (String) info.getClass().getMethod("mcVersion").invoke(info);
	}

	/** Forge until 1.12.2. Its classes were somewhere else on 1.7.10. */
	private static String oldForge(String name) {
		String moved = "net.minecraftforge.fml." + name;
		return exists(moved) ? moved : "cpw.mods.fml." + name;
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

	/** Kept apart so Forge never loads a class that mentions Fabric. */
	private static final class FabricVersion {
		static String get() {
			return FabricLoader.getInstance().getModContainer("minecraft")
					.orElseThrow(() -> new IllegalStateException("Fabric Loader has no minecraft mod"))
					.getMetadata().getVersion().getFriendlyString();
		}
	}
}
