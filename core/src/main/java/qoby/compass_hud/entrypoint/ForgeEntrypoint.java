package qoby.compass_hud.entrypoint;

import net.minecraftforge.fml.common.Mod;
import qoby.compass_hud.CompassHud;

/** Forge 1.13+. */
@Mod(CompassHud.MOD_ID)
public class ForgeEntrypoint {
	public ForgeEntrypoint() {
		if (CompassHud.start()) {
			ModListButton.register("net.minecraftforge");
		}
	}
}
