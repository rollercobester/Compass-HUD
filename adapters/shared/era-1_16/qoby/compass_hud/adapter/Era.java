package qoby.compass_hud.adapter;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import qoby.compass_hud.waypoint.Dimension;

import java.io.File;

/** 1.16 - 1.21.5. */
final class Era {
	private Era() {
	}

	static String dimension() {
		return Dimension.of(Minecraft.getInstance().level.dimension());
	}

	static File worldFolder(MinecraftServer server) {
		return server.getWorldPath(LevelResource.ROOT).toFile();
	}

	static Vec3 cameraPosition() {
		return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
	}
}
