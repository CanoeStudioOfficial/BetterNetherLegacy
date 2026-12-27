package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import paulevs.betternether.BetterNether;

public class BlockSimple extends Block
{
	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(material, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
	}

	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		this(name, material, color, sound, hardness, resistance);
		this.setLightLevel(light / 15.0F);
	}
}
