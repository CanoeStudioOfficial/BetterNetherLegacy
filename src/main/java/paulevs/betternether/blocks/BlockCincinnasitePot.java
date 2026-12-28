package paulevs.betternether.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public class BlockCincinnasitePot extends BlockBNPot
{
	public BlockCincinnasitePot()
	{
		super("cincinnasite_pot", Material.IRON, MapColor.GOLD, SoundType.METAL, 3.0F, 10.0F);
	}
}
