package qoby.compass_hud.entrypoint;

import net.fabricmc.api.ClientModInitializer;
import qoby.compass_hud.CompassHud;

public class FabricEntrypoint implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CompassHud.start();
	}
}
