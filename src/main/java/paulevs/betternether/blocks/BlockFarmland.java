package paulevs.betternether.blocks;

import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.IPlantable;

public class BlockFarmland extends BlockSimple
{
	public BlockFarmland()
	{
		super("farmland", Material.GROUND, MapColor.GRASS, SoundType.WOOD, 2.0F, 2.0F);
		this.setHarvestLevel("axe", 0);
	}

	@Override
	public String getHarvestTool(IBlockState state)
	{
		return "axe";
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}

	@Override
	public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, IPlantable plantable)
	{
		if (plantable instanceof BlockNetherWart || plantable instanceof BlockCrops || plantable instanceof BlockStem)
		{
			return true;
		}
		return super.canSustainPlant(state, world, pos, direction, plantable);
	}
}
