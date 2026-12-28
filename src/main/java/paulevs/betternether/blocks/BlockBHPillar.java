package paulevs.betternether.blocks;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockBHPillar extends BlockRotatedPillar
{
	private final boolean sustainLeaves;

	public BlockBHPillar(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		super(material, color);
		this.sustainLeaves = material == Material.WOOD;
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

	@Override
	public boolean canSustainLeaves(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		return sustainLeaves;
	}
}
