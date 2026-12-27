package qoby.compass_hud.entrypoint;

import cpw.mods.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/** Forge for 1.7.10, before its classes moved. Later versions do not know this annotation, and it does not know theirs. */
@Mod(
		modid = CompassHud.MOD_ID,
		useMetadata = true,
		acceptedMinecraftVersions = "[1.7.10]",
		acceptableRemoteVersions = "*",
		guiFactory = "qoby.compass_hud.entrypoint.OldForgeGuiFactory"
)
public class OldForgeEntrypoint {
	public OldForgeEntrypoint() {
		CompassHud.start();
	}
}
