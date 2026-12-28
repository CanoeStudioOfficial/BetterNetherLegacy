package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Full 1.12.2 port of high-version BlockSoulGrass (portal ambient particles).
 */
public class BlockSoulGrass extends BlockBHGrass
{
	public BlockSoulGrass(String name, MapColor color)
	{
		super(name, color);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		super.randomDisplayTick(stateIn, worldIn, pos, rand);
		if (rand.nextInt(4) == 0)
		{
			worldIn.spawnParticle(
					EnumParticleTypes.PORTAL,
					pos.getX() + rand.nextDouble(),
					pos.getY() + rand.nextDouble() * 2.0D,
					pos.getZ() + rand.nextDouble(),
					rand.nextDouble() * 0.05D,
					-1.0D,
					rand.nextDouble() * 0.05D);
		}
	}
}
