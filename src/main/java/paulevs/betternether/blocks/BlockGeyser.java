package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

public class BlockGeyser extends Block
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(1.0D / 16.0D, 0.0D, 1.0D / 16.0D, 15.0D / 16.0D, 4.0D / 16.0D, 15.0D / 16.0D);

	public BlockGeyser(String name)
	{
		super(Material.ROCK, MapColor.BLACK);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.STONE);
		this.setHardness(3.0F);
		this.setResistance(3.0F);
		this.setLightLevel(10.0F / 15.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
	}

	@Override
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return SHAPE;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return worldIn.isSideSolid(pos.down(), EnumFacing.UP);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canPlaceBlockAt(worldIn, pos))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		for (int i = 0; i < 5; i++)
		{
			double x = pos.getX() + 0.4D + rand.nextDouble() * 0.1D;
			double y = pos.getY() + 0.125D;
			double z = pos.getZ() + 0.4D + rand.nextDouble() * 0.1D;
			double vx = rand.nextDouble() * 0.02D - 0.01D;
			double vy = 0.05D + rand.nextDouble() * 0.05D;
			double vz = rand.nextDouble() * 0.02D - 0.01D;
			worldIn.spawnParticle(EnumParticleTypes.FLAME, x, y, z, vx, vy, vz);
			worldIn.spawnParticle(EnumParticleTypes.SMOKE_LARGE, x, y, z, vx, vy, vz);
			worldIn.spawnParticle(EnumParticleTypes.LAVA, x, y + rand.nextDouble() * 0.1D, z, vx, vy, vz);
		}
		if (rand.nextDouble() < 0.1D)
		{
			worldIn.playSound(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, SoundEvents.BLOCK_FIRE_AMBIENT, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
		}
		if (rand.nextDouble() < 0.1D)
		{
			worldIn.playSound(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
		}
		if (rand.nextDouble() < 0.1D)
		{
			worldIn.playSound(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, SoundEvents.BLOCK_LAVA_POP, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
		}
	}

	@Override
	public void onEntityWalk(World worldIn, BlockPos pos, Entity entityIn)
	{
		if (!entityIn.isImmuneToFire() && entityIn instanceof EntityLivingBase)
		{
			entityIn.attackEntityFrom(net.minecraft.util.DamageSource.IN_FIRE, 3.0F);
			entityIn.setFire(1);
		}
		super.onEntityWalk(worldIn, pos, entityIn);
	}
}
