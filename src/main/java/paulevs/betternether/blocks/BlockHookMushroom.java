package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Ceiling hook mushroom ported from BetterNether 26.3.
 */
public class BlockHookMushroom extends Block
{
	private static final AxisAlignedBB SHAPE = new AxisAlignedBB(4.0D / 16.0D, 8.0D / 16.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);

	public BlockHookMushroom()
	{
		super(Material.PLANTS, MapColor.PINK);
		this.setRegistryName("hook_mushroom");
		this.setTranslationKey("hook_mushroom");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
		this.setLightLevel(13.0F / 15.0F);
		this.setTickRandomly(true);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE;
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

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XZ;
	}

	public boolean canSurvive(World world, BlockPos pos)
	{
		Block above = world.getBlockState(pos.up()).getBlock();
		if (above == Blocks.NETHERRACK
				|| above == PlantsBlocksRegister.CEILING_MUSHROOMS
				|| above == PlantsBlocksRegister.JUNGLE_GRASS
				|| above == PlantsBlocksRegister.MUSHROOM_GRASS
				|| above == PlantsBlocksRegister.SEPIA_MUSHROOM_GRASS
				|| above == PlantsBlocksRegister.SWAMPLAND_GRASS
				|| above == BlocksRegister.BLOCK_NETHERRACK_MOSS
				|| above == FunctionalBlocksRegister.VEINED_GLOOMSCULK
				|| above == FunctionalBlocksRegister.FARMLAND)
		{
			return true;
		}
		net.minecraft.util.ResourceLocation name = above.getRegistryName();
		if (name == null)
		{
			return false;
		}
		String path = name.getPath();
		return path.contains("netherrack") || path.equals("nether_lapis_ore")
				|| path.equals("nether_redstone_ore") || path.equals("nether_ruby_ore")
				|| path.equals("cincinnasite_ore");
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
		if (rand.nextInt(16) == 0)
		{
			int count = 0;
			if (worldIn.getBlockState(pos.north()).getBlock() == this) count++;
			if (worldIn.getBlockState(pos.south()).getBlock() == this) count++;
			if (worldIn.getBlockState(pos.east()).getBlock() == this) count++;
			if (worldIn.getBlockState(pos.west()).getBlock() == this) count++;
			if (count < 2)
			{
				BlockPos target = pos;
				switch (rand.nextInt(4))
				{
					case 0: target = pos.west(); break;
					case 1: target = pos.east(); break;
					case 2: target = pos.north(); break;
					default: target = pos.south(); break;
				}
				if (worldIn.isAirBlock(target) && this.canSurvive(worldIn, target))
				{
					worldIn.setBlockState(target, this.getDefaultState(), 2);
				}
			}
		}
	}

	/**
	 * 高版本 NetherLoot.netherGrass：仅剪刀或精准采集掉落自身。
	 */
	@Override
	public void harvestBlock(World worldIn, net.minecraft.entity.player.EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, net.minecraft.item.ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		boolean validTool = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof net.minecraft.item.ItemShears
						|| stack.getItem() == net.minecraft.init.Items.SHEARS
						|| net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) > 0);
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new net.minecraft.item.ItemStack(this));
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
