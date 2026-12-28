package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockNetherrack;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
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
		this.setSoundType(BlockTerrain.TERRAIN_SOUND);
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
	public boolean canSustainPlant(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing direction, IPlantable plantable)
	{
		if (plantable instanceof BlockMushroom)
		{
			return true;
		}
		IBlockState plant = plantable.getPlant(world, pos);
		if (plant != null && plant.getBlock() instanceof BlockMushroom)
		{
			return true;
		}
		return super.canSustainPlant(state, world, pos, direction, plantable);
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, net.minecraft.world.IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		drops.add(new net.minecraft.item.ItemStack(Blocks.NETHERRACK));
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return true;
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
		TerrainBonemeal.grow(worldIn, rand, pos, TerrainBonemeal.Feature.NETHER_MYCELIUM);
	}
}
