package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.init.SoundEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import qoby.compass_hud.CompassHud;
import qoby.compass_hud.GameAdapter;
import qoby.compass_hud.Internals;
import qoby.compass_hud.ModKey;
import qoby.compass_hud.settings.Menu;
import qoby.compass_hud.waypoint.Dimension;
import qoby.compass_hud.waypoint.Target;
import qoby.compass_hud.waypoint.View;

import java.io.File;
import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.Map;

/** 1.9 - 1.12.2. */
public final class Adapter implements GameAdapter {
	/** Minecraft gives up on a line of sight after 200 blocks, counting each axis, so long ones go in parts. */
	private static final double SIGHT_PART = 64;

	private final FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
	private final Map<ModKey, KeyBinding> keys = new EnumMap<>(ModKey.class);

	public Adapter() {
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public File gameDirectory() {
		return Minecraft.getMinecraft().gameDir;
	}

	@Override
	public Object settingsScreen(Object parent) {
		return new SettingsScreen((GuiScreen) parent);
	}

	@Override
	public void openMenu(Menu menu) {
		Minecraft.getMinecraft().displayGuiScreen(new OverlayScreen(menu));
	}

	@SubscribeEvent
	public void onRender(RenderGameOverlayEvent.Post event) {
		Minecraft minecraft = Minecraft.getMinecraft();
		Entity camera = minecraft.getRenderViewEntity();
		if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || camera == null || minecraft.gameSettings.hideGUI) {
			return;
		}
		float yaw = camera.prevRotationYaw + (camera.rotationYaw - camera.prevRotationYaw) * event.getPartialTicks();
		Canvas canvas = new Canvas(minecraft, event.getResolution().getScaleFactor());
		canvas.begin();
		CompassHud.render(canvas, yaw, event.getPartialTicks());
		canvas.end();
	}

	/** OpenGL still has the matrices the world was drawn with, relative to the entity the camera belongs to. */
	@SubscribeEvent
	public void onWorldDrawn(RenderWorldLastEvent event) {
		Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
		float part = event.getPartialTicks();
		CompassHud.worldDrawn(new View(
				entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * part,
				entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * part,
				entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * part,
				read(GL11.GL_PROJECTION_MATRIX), read(GL11.GL_MODELVIEW_MATRIX)));
	}

	private float[] read(int matrix) {
		buffer.clear();
		GL11.glGetFloat(matrix, buffer);
		float[] values = new float[16];
		buffer.get(values);
		return values;
	}

	@SubscribeEvent
	public void onMouse(InputEvent.MouseInputEvent event) {
		Keys.onMouseEvent();
	}

	@SubscribeEvent
	public void onKeyboard(InputEvent.KeyInputEvent event) {
		Keys.onKeyboardEvent();
	}

	/** Boss bars make room for the compass. Runs last, when nothing can cancel them anymore. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void beforeBossBars(RenderGameOverlayEvent.Pre event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
			GL11.glPushMatrix();
			GL11.glTranslatef(0, CompassHud.bossBarShift(), 0);
		}
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void afterBossBars(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.BOSSHEALTH) {
			GL11.glPopMatrix();
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		CompassHud.tick();
	}

	@Override
	public String controlsKey(ModKey key) {
		if (keys.isEmpty()) {
			for (ModKey each : ModKey.values()) {
				int code = each.middleMouse ? Keys.MIDDLE_BUTTON : Keyboard.KEY_NONE;
				keys.put(each, new KeyBinding(each.label, code, Internals.SECTION));
				Internals.addToControls(Minecraft.getMinecraft().gameSettings, keys.get(each));
			}
			KeyBinding.resetKeyBindingArrayAndHash();
		}
		return Keys.name(keys.get(key).getKeyCode());
	}

	@Override
	public void setControlsKey(ModKey key, String name) {
		keys.get(key).setKeyCode(Keys.code(name));
	}

	@Override
	public boolean isScreenOpen() {
		return Minecraft.getMinecraft().currentScreen != null;
	}

	@Override
	public Object session() {
		return Minecraft.getMinecraft().getConnection();
	}

	@Override
	public File worldFolder() {
		MinecraftServer server = Minecraft.getMinecraft().getIntegratedServer();
		return server == null ? null : new File(gameDirectory(), "saves/" + server.getFolderName());
	}

	@Override
	public String serverAddress() {
		ServerData server = Minecraft.getMinecraft().getCurrentServerData();
		return server == null ? null : server.serverIP;
	}

	@Override
	public String serverName() {
		return Minecraft.getMinecraft().getCurrentServerData().serverName;
	}

	@Override
	public String dimension() {
		return Dimension.numbered(Minecraft.getMinecraft().world.provider.getDimension());
	}

	@Override
	public Target lookingAt(float partialTick) {
		Minecraft minecraft = Minecraft.getMinecraft();
		Entity camera = minecraft.getRenderViewEntity();
		Vec3d eyes = camera.getPositionEyes(partialTick);
		Vec3d look = camera.getLook(partialTick);
		double distance = minecraft.gameSettings.renderDistanceChunks * 16;
		for (double from = 0; from < distance; from += SIGHT_PART) {
			RayTraceResult hit = minecraft.world.rayTraceBlocks(along(eyes, look, from),
					along(eyes, look, Math.min(distance, from + SIGHT_PART)), false, false, false);
			if (hit != null) {
				Vec3d at = hit.hitVec;
				return Target.side(at.x, at.y, at.z, hit.sideHit.ordinal());
			}
		}
		Vec3d end = along(eyes, look, distance);
		return Target.air(end.x, end.y, end.z);
	}

	private static Vec3d along(Vec3d from, Vec3d direction, double distance) {
		return from.add(direction.x * distance, direction.y * distance, direction.z * distance);
	}

	@Override
	public void playWaypointSound(boolean placed) {
		PositionedSoundRecord sound = placed
				? PositionedSoundRecord.getMasterRecord(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1)
				: PositionedSoundRecord.getMasterRecord(SoundEvents.ENTITY_ITEM_PICKUP, 0.6f);
		Minecraft.getMinecraft().getSoundHandler().playSound(sound);
	}

	@Override
	public boolean isDown(String key) {
		return Keys.isDown(key);
	}

	@Override
	public String anyDown() {
		return Keys.anyDown();
	}
}
