package paulevs.betternether.blocks;

import net.minecraft.block.BlockAnvil;
import net.minecraft.block.SoundType;
import paulevs.betternether.BetterNether;

public class BlockCincinnasiteAnvil extends BlockAnvil
{
	public BlockCincinnasiteAnvil()
	{
		super();
		this.setRegistryName("cincinnasite_anvil");
		this.setTranslationKey("cincinnasite_anvil");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
		this.setSoundType(SoundType.ANVIL);
	}
}
