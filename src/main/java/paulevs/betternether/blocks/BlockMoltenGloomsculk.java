package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockMoltenGloomsculk extends BlockSimple
{
	private static final int EMBER_CHANCE = 12;

	public BlockMoltenGloomsculk()
	{
		super("molten_gloomsculk", Material.ROCK, MapColor.BLACK, SoundType.STONE, 0.4F, 0.4F, 2, Blocks.NETHERRACK, "farmers_future_delight:sculk");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		if (!worldIn.isAirBlock(pos.up()) || rand.nextInt(EMBER_CHANCE) != 0)
		{
			return;
		}
		double x = pos.getX() + rand.nextDouble();
		double y = pos.getY() + 1.0D;
		double z = pos.getZ() + rand.nextDouble();
		if (rand.nextInt(5) == 0)
		{
			worldIn.spawnParticle(EnumParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D);
		}
		else
		{
			worldIn.spawnParticle(EnumParticleTypes.FLAME, x, y, z,
					(rand.nextDouble() - 0.5D) * 0.02D,
					0.015D + rand.nextDouble() * 0.025D,
					(rand.nextDouble() - 0.5D) * 0.02D);
		}
	}
}
