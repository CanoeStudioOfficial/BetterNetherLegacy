package paulevs.betternether.blocks;

import net.minecraft.block.BlockLadder;
import net.minecraft.block.SoundType;
import paulevs.betternether.BetterNether;

public class BlockBHLadder extends BlockLadder
{
	public BlockBHLadder(String name)
	{
		super();
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(0.4F);
		this.setSoundType(SoundType.LADDER);
	}
}
