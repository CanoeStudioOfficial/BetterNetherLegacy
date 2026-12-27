package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockBHGrass extends BlockBush
{
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D);

	public BlockBHGrass(String name, MapColor color)
	{
		super(Material.PLANTS);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
	}

	@Override
	protected boolean canSustainBush(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.MYCELIUM || block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND)
		{
			return true;
		}
		Material material = state.getMaterial();
		return state.isFullBlock() && (material == Material.ROCK || material == Material.GROUND || material == Material.GRASS || material == Material.SAND);
	}
}
