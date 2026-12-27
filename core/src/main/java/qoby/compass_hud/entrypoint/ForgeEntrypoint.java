package qoby.compass_hud.entrypoint;

import net.minecraftforge.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/**
 * Every Forge version from 1.8 on. 1.8 - 1.12.2 reads modid and 1.13+ reads value; each ignores the rest.
 * OldForgeEntrypoint is for 1.7.10. There must be only one class with this annotation, since every version scans the whole jar.
 */
@Mod(
		value = CompassHud.MOD_ID,
		modid = CompassHud.MOD_ID,
		useMetadata = true,
		clientSideOnly = true,
		acceptedMinecraftVersions = "[1.8,1.13)",
		acceptableRemoteVersions = "*",
		guiFactory = "qoby.compass_hud.entrypoint.ForgeGuiFactory"
)
public class ForgeEntrypoint {
	public ForgeEntrypoint() {
		if (CompassHud.start()) {
			ModListButton.register("net.minecraftforge");
		}
	}
}
