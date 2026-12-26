package qoby.compass_hud.entrypoint;

import net.neoforged.fml.common.Mod;
import qoby.compass_hud.CompassHud;

@Mod(CompassHud.MOD_ID)
public class NeoForgeEntrypoint {
	public NeoForgeEntrypoint() {
		if (CompassHud.start()) {
			ModListButton.register("net.neoforged");
		}
	}
}
