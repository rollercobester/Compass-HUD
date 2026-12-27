package qoby.compass_hud.adapter;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.GameAdapter;
import qoby.compass_hud.Internals;
import qoby.compass_hud.ModKey;
import qoby.compass_hud.settings.Menu;
import qoby.compass_hud.waypoint.Target;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

/** 1.14 - 1.21.11: everything these versions agree on. The rest is in Era. */
abstract class Game implements GameAdapter {
	private static final String KEY = "key.";

	private boolean listening;
	private final Map<ModKey, KeyMapping> keys = new EnumMap<>(ModKey.class);

	@Override
	public File gameDirectory() {
		return Minecraft.getInstance().gameDirectory;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new MenuScreen((Screen) parent, CompassHud.settings());
	}

	@Override
	public void openMenu(Menu menu) {
		OverlayScreen.open(menu);
	}

	/** Passes a character on to the mod's own screen, if that is open. */
	void typed(int character) {
		Screen screen = Minecraft.getInstance().screen;
		if (screen instanceof MenuScreen) {
			((MenuScreen) screen).menu.typed(character);
		}
	}

	@Override
	public boolean isScreenOpen() {
		return Minecraft.getInstance().screen != null;
	}

	@Override
	public boolean isLoading() {
		return Minecraft.getInstance().getOverlay() != null;
	}

	@Override
	public Object session() {
		return Minecraft.getInstance().getConnection();
	}

	@Override
	public File worldFolder() {
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		return server == null ? null : Era.worldFolder(server);
	}

	@Override
	public String serverAddress() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		return server == null ? null : server.ip;
	}

	@Override
	public String serverName() {
		return Minecraft.getInstance().getCurrentServer().name;
	}

	@Override
	public String dimension() {
		return Era.dimension();
	}

	@Override
	public Target lookingAt(float partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		HitResult hit = minecraft.getCameraEntity().pick(minecraft.gameRenderer.getRenderDistance(), partialTick, false);
		Vec3 end = hit.getLocation();
		return hit.getType() == HitResult.Type.BLOCK
				? Target.side(end.x, end.y, end.z, ((BlockHitResult) hit).getDirection().ordinal())
				: Target.air(end.x, end.y, end.z);
	}

	@Override
	public void playWaypointSound(boolean placed) {
		Minecraft.getInstance().getSoundManager().play(placed
				? SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1)
				: SimpleSoundInstance.forUI(SoundEvents.ITEM_PICKUP, 0.6f));
	}

	@Override
	public String controlsKey(ModKey key) {
		if (keys.isEmpty()) {
			for (ModKey each : ModKey.values()) {
				keys.put(each, Internals.newKey(KeyMapping.class, each,
						InputConstants.Type.MOUSE, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN));
				Internals.addToControls(Minecraft.getInstance().options, keys.get(each));
			}
			KeyMapping.resetMapping();
		}
		return keys.get(key).saveString();
	}

	@Override
	public void setControlsKey(ModKey key, String name) {
		try {
			keys.get(key).setKey(InputConstants.getKey(name));
		} catch (IllegalArgumentException e) {
			// Not a key on this version.
		}
	}

	@Override
	public boolean isDown(String name) {
		if (!listening) {
			listening = true;
			listen();
		}
		if (!name.startsWith(KEY)) {
			return false;
		}
		InputConstants.Key key;
		try {
			key = InputConstants.getKey(name);
		} catch (IllegalArgumentException e) {
			return false;
		}
		if (key.getType() == InputConstants.Type.MOUSE) {
			return isButtonDown(key.getValue());
		}
		return key.getType() == InputConstants.Type.KEYSYM && isKeyDown(key.getValue());
	}

	@Override
	public String anyDown() {
		for (int button = 0; button <= GLFW.GLFW_MOUSE_BUTTON_LAST; button++) {
			if (isButtonDown(button)) {
				return InputConstants.Type.MOUSE.getOrCreate(button).getName();
			}
		}
		for (int key = GLFW.GLFW_KEY_SPACE; key <= GLFW.GLFW_KEY_LAST; key++) {
			if (isKeyDown(key)) {
				return InputConstants.Type.KEYSYM.getOrCreate(key).getName();
			}
		}
		return null;
	}

	/** Hears about the keyboard and mouse before the game does, and passes everything on. */
	private void listen() {
		long window = GLFW.glfwGetCurrentContext();
		GLFWMouseButtonCallback[] mouse = new GLFWMouseButtonCallback[1];
		mouse[0] = GLFW.glfwSetMouseButtonCallback(window, (handle, button, action, modifiers) -> {
			if (action == GLFW.GLFW_PRESS) {
				CompassHud.pressed(InputConstants.Type.MOUSE.getOrCreate(button).getName());
			}
			if (mouse[0] != null) {
				mouse[0].invoke(handle, button, action, modifiers);
			}
		});
		GLFWKeyCallback[] keyboard = new GLFWKeyCallback[1];
		keyboard[0] = GLFW.glfwSetKeyCallback(window, (handle, key, scancode, action, modifiers) -> {
			if (action == GLFW.GLFW_PRESS) {
				// Keys without a name can still be chosen in Controls, by where they are.
				CompassHud.pressed((key == GLFW.GLFW_KEY_UNKNOWN
						? InputConstants.Type.SCANCODE.getOrCreate(scancode)
						: InputConstants.Type.KEYSYM.getOrCreate(key)).getName());
			}
			if (action != GLFW.GLFW_RELEASE) {
				if (key == GLFW.GLFW_KEY_BACKSPACE) {
					typed(Menu.BACKSPACE);
				} else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
					typed(Menu.ENTER);
				}
			}
			if (keyboard[0] != null) {
				keyboard[0].invoke(handle, key, scancode, action, modifiers);
			}
		});
		GLFWCharCallback[] text = new GLFWCharCallback[1];
		text[0] = GLFW.glfwSetCharCallback(window, (handle, character) -> {
			typed(character);
			if (text[0] != null) {
				text[0].invoke(handle, character);
			}
		});
	}

	private static boolean isButtonDown(int button) {
		return button >= 0 && button <= GLFW.GLFW_MOUSE_BUTTON_LAST
				&& GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), button) == GLFW.GLFW_PRESS;
	}

	private static boolean isKeyDown(int key) {
		return key >= GLFW.GLFW_KEY_SPACE && key <= GLFW.GLFW_KEY_LAST
				&& GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), key) == GLFW.GLFW_PRESS;
	}
}
