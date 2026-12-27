package paulevs.betternether.blocks;

import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import paulevs.betternether.BetterNether;

public class BlockBHNetherBrewingStand extends BlockBrewingStand
{
	public BlockBHNetherBrewingStand(String name)
	{
		super();
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.METAL);
		this.setHardness(0.5F);
		this.setResistance(0.5F);
		this.setLightLevel(1.0F / 15.0F);
	}
}
