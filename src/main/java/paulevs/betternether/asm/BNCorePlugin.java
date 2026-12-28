package paulevs.betternether.asm;

import java.util.Map;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

@IFMLLoadingPlugin.Name("BetterNether")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({"paulevs.betternether.asm."})
@IFMLLoadingPlugin.SortingIndex(1501)
public final class BNCorePlugin implements IFMLLoadingPlugin
{
	private static final String ASM_UTIL_RESOURCE = "com/canoestudio/retrofuturecore/asm/AsmUtil.class";

	@Override
	public String[] getASMTransformerClass()
	{
		if (BNCorePlugin.class.getClassLoader().getResource(ASM_UTIL_RESOURCE) == null)
		{
			return new String[0];
		}
		return new String[] { "paulevs.betternether.asm.BNTransformer" };
	}

	@Override
	public String getModContainerClass()
	{
		return null;
	}

	@Override
	public String getSetupClass()
	{
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data)
	{
	}

	@Override
	public String getAccessTransformerClass()
	{
		return null;
	}
}
