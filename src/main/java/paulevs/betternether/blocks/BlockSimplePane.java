package paulevs.betternether.blocks;

import net.minecraft.block.BlockPane;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.util.BlockRenderLayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

public class BlockSimplePane extends BlockPane
{
	public BlockSimplePane(String name, Material material, SoundType sound, float hardness, float resistance)
	{
		this(name, material, sound, hardness, resistance, true);
	}

	public BlockSimplePane(String name, Material material, SoundType sound, float hardness, float resistance, boolean canDrop)
	{
		super(material, canDrop);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.TRANSLUCENT;
	}
}
