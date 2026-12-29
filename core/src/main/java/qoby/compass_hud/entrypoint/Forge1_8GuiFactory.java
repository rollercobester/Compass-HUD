package qoby.compass_hud.entrypoint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;
import qoby.compass_hud.CompassHud;

import java.util.Set;

/**
 * The Config button in Forge's mod list on 1.8 - 1.12.2, named in the annotations of Forge1_8Entrypoint and Forge1_9Entrypoint.
 * 1.12 replaced the class with a method that makes the screen, so both are here.
 */
public class Forge1_8GuiFactory implements IModGuiFactory {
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

	@Override
	public boolean hasConfigGui() {
		return true;
	}

	@Override
	public GuiScreen createConfigGui(GuiScreen parent) {
		return (GuiScreen) CompassHud.settingsScreen(parent);
	}
}
