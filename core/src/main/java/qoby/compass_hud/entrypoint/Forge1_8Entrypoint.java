package qoby.compass_hud.entrypoint;

import net.minecraftforge.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/** Forge 1.8 - 1.8.9. */
@Mod(
		modid = CompassHud.MOD_ID,
		useMetadata = true,
		clientSideOnly = true,
		acceptedMinecraftVersions = "[1.8,1.9)",
		acceptableRemoteVersions = "*",
		guiFactory = "qoby.compass_hud.entrypoint.Forge1_8GuiFactory"
)
public class Forge1_8Entrypoint {
	public Forge1_8Entrypoint() {
		CompassHud.start();
	}
}
