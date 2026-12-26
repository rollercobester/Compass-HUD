package net.minecraftforge.fml.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import java.util.Set;

/** Forge 1.8 - 1.11.2's methods and 1.12's in one. */
public interface IModGuiFactory {
	void initialize(Minecraft minecraft);

	Class<? extends GuiScreen> mainConfigGuiClass();

	Set<RuntimeOptionCategoryElement> runtimeGuiCategories();

	RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element);

	boolean hasConfigGui();

	GuiScreen createConfigGui(GuiScreen parent);

	class RuntimeOptionCategoryElement {
	}

	interface RuntimeOptionGuiHandler {
	}
}
