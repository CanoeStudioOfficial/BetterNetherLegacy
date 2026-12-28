package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.config.ConfigLoader;

public class BlockEyeSeed extends Block implements IGrowable
{
	protected static final AxisAlignedBB SEED_AABB = new AxisAlignedBB(0.25, 0.25D, 0.25, 0.75, 1.0, 0.75);
	
	public BlockEyeSeed()
	{
		super(Material.PLANTS, MapColor.RED);
		this.setRegistryName("eye_seed");
		this.setTranslationKey("eye_seed");
		this.setTickRandomly(true);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
	}
	
	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
    {
        return SEED_AABB;
    }

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return worldIn.getBlockState(pos.down()).getBlock() == Blocks.AIR;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return rand.nextInt(4) == 0 && worldIn.getBlockState(pos.down()).getBlock() == Blocks.AIR;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		int h = (int) Math.round(6.0D + rand.nextGaussian() * 3.0D);
		if (h < 3)
			h = 3;
		if (h > 16)
			h = 16;
		int available = 1;
		for (int y = 1; y < h; y++)
		{
			if (worldIn.getBlockState(pos.down(y)).getBlock() != Blocks.AIR)
			{
				break;
			}
			available++;
		}
		if (h > available)
		{
			h = available;
		}
		if (h < 1)
		{
			return;
		}
		IBlockState vineState = BlocksRegister.BLOCK_EYE_VINE.getDefaultState();
		IBlockState eyeState = rand.nextInt(2) == 0
				? BlocksRegister.BLOCK_EYEBALL.getDefaultState()
				: BlocksRegister.BLOCK_EYEBALL_SMALL.getDefaultState();
		for (int y = 0; y < h; y++)
		{
			worldIn.setBlockState(pos.down(y), vineState, 2);
		}
		if (worldIn.getBlockState(pos.down(h)).getBlock() == Blocks.AIR)
		{
			worldIn.setBlockState(pos.down(h), eyeState);
		}
		else if (h > 0)
		{
			worldIn.setBlockState(pos.down(h - 1), eyeState);
		}
	}
	
	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random random)
    {
		if (worldIn.isRemote) return;

		super.updateTick(worldIn, pos, state, random);
		if (!ConfigLoader.isTerrain(worldIn.getBlockState(pos.up()).getBlock()))
			worldIn.setBlockToAir(pos);
		else if (canGrow(worldIn, pos, state, false) && ForgeHooks.onCropsGrowPre(worldIn, pos, state, random.nextInt(4) == 0))
		{
			grow(worldIn, random, pos, state);
			ForgeHooks.onCropsGrowPost(worldIn, pos, state, worldIn.getBlockState(pos));
		}
    }
	
	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
	}
	
	@Override
	@SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer()
    {
        return BlockRenderLayer.CUTOUT;
    }
	
	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
    {
		if (!ConfigLoader.isTerrain(worldIn.getBlockState(pos.up()).getBlock()))
			worldIn.setBlockToAir(pos);
    }
	
	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
    {
        return ConfigLoader.isTerrain(worldIn.getBlockState(pos.up()).getBlock());
    }
}
