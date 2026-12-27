package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;
import paulevs.betternether.BetterNether;

public class BlockBNStairs extends BlockStairs
{
	protected BlockBNStairs(String name, Block block)
	{
		super(block == null ? Blocks.AIR.getDefaultState() : block.getDefaultState());
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.useNeighborBrightness = true;
	}

	protected BlockBNStairs(String name, Block block, SoundType sound, float hardness, float resistance)
	{
		this(name, block);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
	}
}
