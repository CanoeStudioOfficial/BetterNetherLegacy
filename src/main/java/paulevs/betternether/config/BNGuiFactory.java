package paulevs.betternether.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;

public class BNGuiFactory implements IModGuiFactory
{
	@Override
	public void initialize(Minecraft minecraftInstance)
	{
	}

	@Override
	public boolean hasConfigGui()
	{
		return true;
	}

	@Override
	public GuiScreen createConfigGui(GuiScreen parentScreen)
	{
		return new BNConfigGui(parentScreen);
	}

	@Override
	public Set<IModGuiFactory.RuntimeOptionCategoryElement> runtimeGuiCategories()
	{
		return null;
	}

	public static class BNConfigGui extends GuiConfig
	{
		public BNConfigGui(GuiScreen parentScreen)
		{
			super(parentScreen, getConfigElements(), "betternether", false, false, "BetterNether Configuration");
		}

		private static List<IConfigElement> getConfigElements()
		{
			List<IConfigElement> list = new ArrayList<IConfigElement>();
			if (BNConfig.config != null)
			{
				list.add(new ConfigElement(BNConfig.config.getCategory("client")));
				list.add(new ConfigElement(BNConfig.config.getCategory("world")));
				list.add(new ConfigElement(BNConfig.config.getCategory("damage")));
			}
			return list;
		}

		@Override
		public void onGuiClosed()
		{
			BNConfig.save();
			super.onGuiClosed();
		}
	}
}
