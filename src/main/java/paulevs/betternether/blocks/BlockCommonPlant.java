package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Age 0-3 plant base ported from BetterNether 26.3 BlockCommonPlant.
 */
public abstract class BlockCommonPlant extends Block implements IGrowable
{
	public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 3);

	protected BlockCommonPlant(String name, Material material, MapColor color, SoundType sound, float hardness)
	{
		super(material, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0));
	}

	public abstract boolean canSurvive(World world, BlockPos pos);

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, AGE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(AGE, MathHelper.clamp(meta, 0, 3));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(AGE);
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
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return this.canSurvive(worldIn, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean isFertile(World world, BlockPos pos)
	{
		return world.getBlockState(pos.down()).getBlock() == Blocks.FARMLAND;
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		if (!this.canSurvive(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		int age = state.getValue(AGE);
		if (age < 3)
		{
			int chance = this.isFertile(worldIn, pos) ? 8 : 16;
			if (rand.nextInt(chance) == 0 && ForgeHooks.onCropsGrowPre(worldIn, pos, state, true))
			{
				this.grow(worldIn, rand, pos, state);
				ForgeHooks.onCropsGrowPost(worldIn, pos, state, worldIn.getBlockState(pos));
			}
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return state.getValue(AGE) < 3 && this.canSurvive(worldIn, pos);
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (state.getValue(AGE) >= 3)
		{
			return false;
		}
		return this.isFertile(worldIn, pos) ? rand.nextBoolean() : rand.nextInt(4) == 0;
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		if (!this.canSurvive(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		int age = state.getValue(AGE);
		if (age < 3)
		{
			worldIn.setBlockState(pos, state.withProperty(AGE, age + 1), 2);
		}
	}

	/**
	 * 高版本 ripePlant：始终掉落 1 个自身；成熟(age=3)时额外掉落 1-2 个自身及作物专属掉落。
	 */
	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		this.addPlantDrops(drops, state, rand);
	}

	protected void addPlantDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, IBlockState state, Random rand)
	{
		net.minecraft.item.Item item = net.minecraft.item.Item.getItemFromBlock(this);
		if (item != net.minecraft.init.Items.AIR)
		{
			drops.add(new net.minecraft.item.ItemStack(item));
		}
		if (state.getValue(AGE) >= 3)
		{
			if (item != net.minecraft.init.Items.AIR)
			{
				drops.add(new net.minecraft.item.ItemStack(item, 1 + rand.nextInt(2)));
			}
			this.addRipeDrops(drops, rand);
		}
	}

	protected void addRipeDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, Random rand)
	{
	}

	@Override
	public void harvestBlock(World worldIn, net.minecraft.entity.player.EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, net.minecraft.item.ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops = net.minecraft.util.NonNullList.create();
		this.getDrops(drops, worldIn, pos, state, net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.FORTUNE, stack));
		for (net.minecraft.item.ItemStack drop : drops)
		{
			spawnAsEntity(worldIn, pos, drop);
		}
	}
}
