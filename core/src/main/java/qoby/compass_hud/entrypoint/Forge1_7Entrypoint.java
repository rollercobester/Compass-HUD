package qoby.compass_hud.entrypoint;

import cpw.mods.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/** Forge for 1.7.10, before its classes moved. */
@Mod(
		modid = CompassHud.MOD_ID,
		useMetadata = true,
		acceptedMinecraftVersions = "[1.7.10]",
		acceptableRemoteVersions = "*",
		guiFactory = "qoby.compass_hud.entrypoint.Forge1_7GuiFactory"
)
public class Forge1_7Entrypoint {
	public Forge1_7Entrypoint() {
		CompassHud.start();
	}
}
