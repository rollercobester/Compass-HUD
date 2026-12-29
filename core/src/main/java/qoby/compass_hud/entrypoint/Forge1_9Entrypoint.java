package qoby.compass_hud.entrypoint;

import net.minecraftforge.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/** Forge 1.9 - 1.12.2. */
@Mod(
		modid = CompassHud.MOD_ID,
		useMetadata = true,
		clientSideOnly = true,
		acceptedMinecraftVersions = "[1.9,1.13)",
		acceptableRemoteVersions = "*",
		guiFactory = "qoby.compass_hud.entrypoint.Forge1_8GuiFactory"
)
public class Forge1_9Entrypoint {
	public Forge1_9Entrypoint() {
		CompassHud.start();
	}
}
