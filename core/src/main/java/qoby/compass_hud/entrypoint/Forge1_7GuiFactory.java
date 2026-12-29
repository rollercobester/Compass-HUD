package qoby.compass_hud.entrypoint;

import cpw.mods.fml.client.IModGuiFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import qoby.compass_hud.CompassHud;

import java.util.Set;

/** The Config button in Forge's mod list on 1.7.10, named in Forge1_7Entrypoint's annotation. */
public class Forge1_7GuiFactory implements IModGuiFactory {
	@Override
	public void initialize(Minecraft minecraft) {
	}

	@Override
	@SuppressWarnings("unchecked")
	public Class<? extends GuiScreen> mainConfigGuiClass() {
		return (Class<? extends GuiScreen>) CompassHud.settingsScreen(null).getClass();
	}

	@Override
	public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
		return null;
	}

	@Override
	public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
		return null;
	}
}
