package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockBNPot (cincinnasite pot and brick pot).
 */
public class BlockBNPot extends Block
{
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1875D, 0.0D, 0.1875D, 0.8125D, 0.5D, 0.8125D);

	public BlockBNPot(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(material, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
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
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = player.getHeldItem(hand);
		if (facing != EnumFacing.UP || !world.getBlockState(pos.up()).getBlock().isAir(world.getBlockState(pos.up()), world, pos.up()))
		{
			return false;
		}
		Block plant = null;
		Item item = stack.getItem();
		if (item instanceof ItemBlock)
		{
			plant = ((ItemBlock) item).getBlock();
		}
		else if (item == Items.NETHER_WART)
		{
			plant = Blocks.NETHER_WART;
		}
		if (plant == null || BlocksRegister.BLOCK_POTTED_PLANT == Blocks.AIR || !BlockPottedPlant.hasPlant(plant))
		{
			return false;
		}
		BlockPos plantPos = pos.up();
		if (!world.isRemote)
		{
			AxisAlignedBB box = new AxisAlignedBB(
					plantPos.getX(), plantPos.getY(), plantPos.getZ(),
					plantPos.getX() + 1, plantPos.getY() + 1, plantPos.getZ() + 1);
			if (!world.getEntitiesWithinAABBExcludingEntity(player, box).isEmpty())
			{
				return false;
			}
			IBlockState plantState = ((BlockPottedPlant) BlocksRegister.BLOCK_POTTED_PLANT).getBlockState(plant);
			world.setBlockState(plantPos, plantState, 3);
			world.playSound(
					null,
					plantPos,
					plant.getSoundType(plantState, world, plantPos, player).getPlaceSound(),
					SoundCategory.BLOCKS,
					0.8F,
					1.0F);
			if (!player.isCreative())
			{
				stack.shrink(1);
			}
		}
		return true;
	}
}
