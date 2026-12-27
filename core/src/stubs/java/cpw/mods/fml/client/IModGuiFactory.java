package cpw.mods.fml.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import java.util.Set;

/** Forge 1.7.10. */
public interface IModGuiFactory {
	void initialize(Minecraft minecraft);

	Class<? extends GuiScreen> mainConfigGuiClass();

	Set<RuntimeOptionCategoryElement> runtimeGuiCategories();

	RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element);

	class RuntimeOptionCategoryElement {
	}

	interface RuntimeOptionGuiHandler {
	}
}
