package qoby.compass_hud.entrypoint;

import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.ModContainer;
import qoby.compass_hud.CompassHud;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Makes the modmenu entrypoint for whichever Mod Menu is installed. Its API was renamed along the
 * way, so no single class could implement every version's; this builds one on the spot instead.
 */
public final class ModMenuAdapter implements LanguageAdapter {
	@Override
	public <T> T create(ModContainer mod, String value, Class<T> type) {
		// 1.16 and 1.17 ask for an empty parent interface, then check for the real one.
		Class<?> api = type;
		try {
			Class<?> current = Class.forName("com.terraformersmc.modmenu.api.ModMenuApi", false, type.getClassLoader());
			if (type.isAssignableFrom(current)) {
				api = current;
			}
		} catch (ClassNotFoundException e) {
			// An old Mod Menu: its own type is the real one.
		}
		return type.cast(proxy(api, ModMenuAdapter::answer));
	}

	private static Object answer(Object proxy, Method method, Object[] args) {
		Class<?> wanted = method.getReturnType();
		if (wanted == String.class) {
			return CompassHud.MOD_ID;
		}
		if (wanted == Function.class) {
			Function<Object, Object> factory = CompassHud::settingsScreen;
			return factory;
		}
		if (wanted == Optional.class) {
			Object parent = args[0];
			Supplier<Object> screen = () -> CompassHud.settingsScreen(parent);
			return Optional.of(screen);
		}
		if (wanted.getSimpleName().equals("ConfigScreenFactory")) {
			return proxy(wanted, (factory, create, parent) -> CompassHud.settingsScreen(parent[0]));
		}
		return wanted == java.util.Map.class ? Collections.emptyMap() : null;
	}

	private static Object proxy(Class<?> type, InvocationHandler handler) {
		return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) ->
				method.getDeclaringClass() == Object.class
						? ModListButton.objectMethod(proxy, method.getName(), args)
						: handler.invoke(proxy, method, args));
	}
}
