package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.BlockOre;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.ItemsRegister;

public class BlockCincinnasiteOre extends BlockOre
{
	public BlockCincinnasiteOre()
	{
		super(MapColor.GOLD);
		this.setHardness(3.0F);
		this.setResistance(5.0F);
		this.setSoundType(SoundType.STONE);
		this.setTranslationKey("cincinnasite_ore");
		this.setRegistryName("cincinnasite_ore");
		this.setCreativeTab(BetterNether.BN_TAB);
	}
	
	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
    {
		return ItemsRegister.CINCINNASITE;
    }

	/**
	 * 高版本 NetherOreBlocks.CINCINNASITE_ORE：ore(cincinnasite, 1, 3) + 时运加成。
	 */
	@Override
	public int quantityDropped(Random random)
	{
		return 1 + random.nextInt(3);
	}

	@Override
	public int quantityDroppedWithBonus(int fortune, Random random)
	{
		int count = this.quantityDropped(random);
		if (fortune > 0)
		{
			int bonus = random.nextInt(fortune + 2) - 1;
			if (bonus < 0)
			{
				bonus = 0;
			}
			count *= (bonus + 1);
		}
		return count;
	}
}
