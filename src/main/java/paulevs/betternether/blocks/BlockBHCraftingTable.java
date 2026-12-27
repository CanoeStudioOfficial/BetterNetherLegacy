package paulevs.betternether.blocks;

import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import paulevs.betternether.BetterNether;

public class BlockBHCraftingTable extends BlockWorkbench
{
	public BlockBHCraftingTable(String name, MapColor color)
	{
		super();
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(2.5F);
		this.setSoundType(SoundType.WOOD);
	}
}
