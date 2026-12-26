package qoby.compass_hud.entrypoint;

import qoby.compass_hud.CompassHud;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * The Config button in the mod list of Forge 1.13+ and NeoForge. The class behind it moved in
 * most versions, so this looks for each. Without one there is just no button.
 */
final class ModListButton {
	private static final BiFunction<Object, Object, Object> SCREEN = (minecraft, parent) -> CompassHud.settingsScreen(parent);

	private ModListButton() {
	}

	static void register(String loaderPackage) {
		if (findAny(loaderPackage + ".fml.ModLoadingContext") == null) {
			// Forge 1.8 - 1.12.2 uses ForgeGuiFactory instead.
			return;
		}
		try {
			Class<?> oldPoints = findAny("net.minecraftforge.fml.ExtensionPoint");
			if (oldPoints != null) {
				// Forge 1.13 - 1.16. 1.13.2 still has the older screen class, which the adapter cannot extend.
				if (findAny("net.minecraft.client.gui.screen.Screen") != null) {
					Supplier<Object> factory = () -> SCREEN;
					register(loaderPackage, oldPoints, oldPoints.getField("CONFIGGUIFACTORY").get(null), factory);
				}
				return;
			}
			Class<?> point = findAny(
					"net.neoforged.neoforge.client.gui.IConfigScreenFactory",
					"net.neoforged.neoforge.client.ConfigScreenHandler$ConfigScreenFactory",
					"net.minecraftforge.client.ConfigScreenHandler$ConfigScreenFactory",
					"net.minecraftforge.client.ConfigGuiHandler$ConfigGuiFactory",
					"net.minecraftforge.fmlclient.ConfigGuiHandler$ConfigGuiFactory");
			if (point == null) {
				throw new ClassNotFoundException("no config screen extension point");
			}
			Object value = point.isInterface() ? proxy(point) : point.getConstructor(BiFunction.class).newInstance(SCREEN);
			Supplier<Object> factory = () -> value;
			register(loaderPackage, Class.class, point, factory);
		} catch (ReflectiveOperationException e) {
			CompassHud.LOGGER.warn("No settings button in the mod list", e);
		}
	}

	private static void register(String loaderPackage, Class<?> pointType, Object point, Supplier<Object> factory)
			throws ReflectiveOperationException {
		Class<?> owner = find(loaderPackage + ".fml.ModLoadingContext");
		Object mod;
		try {
			mod = owner.getMethod("get").invoke(null);
		} catch (NoSuchMethodException e) {
			// Forge 26.4 removed it, but by then the mod list could be asked from here.
			owner = find(loaderPackage + ".fml.ModContainer");
			mod = ((Optional<?>) find(loaderPackage + ".fml.ModList").getMethod("getModContainerById", String.class)
					.invoke(null, CompassHud.MOD_ID)).orElseThrow(() -> new ReflectiveOperationException("not in the mod list yet"));
		}
		owner.getMethod("registerExtensionPoint", pointType, Supplier.class).invoke(mod, point, factory);
	}

	/** NeoForge 1.20.5+. Its method's other parameter changed, but the parent screen is always last. */
	private static Object proxy(Class<?> factory) {
		InvocationHandler handler = (proxy, method, args) -> {
			if (method.getDeclaringClass() == Object.class) {
				return objectMethod(proxy, method.getName(), args);
			}
			return CompassHud.settingsScreen(args[args.length - 1]);
		};
		return Proxy.newProxyInstance(factory.getClassLoader(), new Class<?>[]{factory}, handler);
	}

	static Object objectMethod(Object proxy, String name, Object[] args) {
		switch (name) {
			case "equals":
				return proxy == args[0];
			case "hashCode":
				return System.identityHashCode(proxy);
			default:
				return "Compass HUD settings";
		}
	}

	private static Class<?> findAny(String... names) {
		for (String name : names) {
			try {
				return find(name);
			} catch (ClassNotFoundException e) {
				// Try the next one.
			}
		}
		return null;
	}

	private static Class<?> find(String name) throws ClassNotFoundException {
		return Class.forName(name, false, ModListButton.class.getClassLoader());
	}
}
