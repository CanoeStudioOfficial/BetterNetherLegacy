package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockNetherrack;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockNetherMycelium:
 * blue variant state, mycelium ambient particles, nylium-like bonemeal spread + vegetation.
 */
public class BlockNetherMycelium extends BlockNetherrack implements IGrowable
{
	public static final PropertyBool IS_BLUE = PropertyBool.create("blue");

	public BlockNetherMycelium()
	{
		this.setRegistryName("nether_mycelium");
		this.setTranslationKey("nether_mycelium");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(0.4F);
		this.setResistance(0.4F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(IS_BLUE, Boolean.FALSE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { IS_BLUE });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(IS_BLUE, (meta & 1) != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(IS_BLUE) ? 1 : 0;
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, net.minecraft.world.IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		drops.add(new net.minecraft.item.ItemStack(Blocks.NETHERRACK));
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		super.randomDisplayTick(stateIn, worldIn, pos, rand);
		if (rand.nextInt(10) == 0)
		{
			worldIn.spawnParticle(EnumParticleTypes.TOWN_AURA,
					pos.getX() + rand.nextFloat(), pos.getY() + 1.1F, pos.getZ() + rand.nextFloat(),
					0.0D, 0.0D, 0.0D);
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return worldIn.isAirBlock(pos.up());
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return worldIn.isAirBlock(pos.up());
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		boolean blue = state.getValue(IS_BLUE);
		BlockPos origin = pos.up();
		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dz = -1; dz <= 1; dz++)
			{
				BlockPos ground = pos.add(dx, 0, dz);
				Block below = worldIn.getBlockState(ground).getBlock();
				if (below == Blocks.NETHERRACK)
				{
					worldIn.setBlockState(ground, this.getDefaultState().withProperty(IS_BLUE, blue), 3);
				}
				if (rand.nextInt(3) == 0)
				{
					BlockPos target = origin.add(dx, rand.nextInt(2), dz);
					if (worldIn.isAirBlock(target) && this.canPlantAt(worldIn, target))
					{
						Block plant = this.randomPlant(rand);
						if (plant != null)
						{
							worldIn.setBlockState(target, plant.getDefaultState(), 3);
						}
					}
				}
			}
		}
	}

	private Block randomPlant(Random rand)
	{
		String[] names = new String[] { "black_bush", "ink_bush", "smoker", "barrel_cactus", "agave", "jungle_plant", "swamp_grass", "neon_equisetum" };
		String name = names[rand.nextInt(names.length)];
		Block block = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", name));
		return block == null || block == Blocks.AIR ? null : block;
	}

	private boolean canPlantAt(World world, BlockPos pos)
	{
		Block below = world.getBlockState(pos.down()).getBlock();
		return below == this;
	}
}
