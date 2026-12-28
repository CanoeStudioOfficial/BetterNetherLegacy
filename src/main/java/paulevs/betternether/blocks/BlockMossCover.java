package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockMossCover: 4px cover shape, sturdy top support and random spread.
 */
public class BlockMossCover extends Block
{
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.25D, 1.0D);

	public BlockMossCover(String name)
	{
		super(Material.PLANTS, MapColor.GREEN);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
		this.setResistance(0.0F);
		this.setTickRandomly(true);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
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
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	private boolean canStay(World world, BlockPos pos)
	{
		return world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.canStay(worldIn, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canStay(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (!this.canStay(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		if (rand.nextInt(16) == 0)
		{
			int neighbours = 0;
			if (worldIn.getBlockState(pos.north()) == this.getDefaultState()) neighbours++;
			if (worldIn.getBlockState(pos.south()) == this.getDefaultState()) neighbours++;
			if (worldIn.getBlockState(pos.east()) == this.getDefaultState()) neighbours++;
			if (worldIn.getBlockState(pos.west()) == this.getDefaultState()) neighbours++;
			if (neighbours < 2)
			{
				BlockPos target = pos;
				switch (rand.nextInt(4))
				{
					case 0:
						target = target.add(-1, 0, 0);
						break;
					case 1:
						target = target.add(1, 0, 0);
						break;
					case 2:
						target = target.add(0, 0, -1);
						break;
					default:
						target = target.add(0, 0, 1);
						break;
				}
				if (worldIn.getBlockState(target).getBlock().isAir(worldIn.getBlockState(target), worldIn, target)
						&& this.canStay(worldIn, target))
				{
					worldIn.setBlockState(target, this.getDefaultState(), 2);
				}
			}
		}
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		boolean validTool = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof net.minecraft.item.ItemShears
						|| stack.getItem() == Items.SHEARS
						|| EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0);
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(this));
		}
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}
}
