package paulevs.betternether.blocks;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import paulevs.betternether.BetterNether;

public class BlockBHPillar extends BlockRotatedPillar
{
	public BlockBHPillar(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		super(material, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
		if (light > 0)
		{
			this.setLightLevel(light / 15.0F);
		}
	}
}
