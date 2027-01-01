package paulevs.betternether.items;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.BlockBHStandingSign;
import paulevs.betternether.blocks.BlockBHWallSign;

public class ItemBHWoodSign extends ItemSign
{
	private final BlockBHStandingSign standing;
	private final BlockBHWallSign wall;

	public ItemBHWoodSign(BlockBHStandingSign standing, BlockBHWallSign wall)
	{
		this.standing = standing;
		this.wall = wall;
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public int getItemBurnTime(ItemStack stack)
	{
		return 200;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand,
			EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		IBlockState state = worldIn.getBlockState(pos);
		boolean replaceable = state.getBlock().isReplaceable(worldIn, pos);
		if (facing == EnumFacing.DOWN || (!state.getMaterial().isSolid() && !replaceable)
				|| (replaceable && facing != EnumFacing.UP))
		{
			return EnumActionResult.FAIL;
		}

		BlockPos target = pos.offset(facing);
		ItemStack stack = player.getHeldItem(hand);
		if (!player.canPlayerEdit(target, facing, stack))
		{
			return EnumActionResult.FAIL;
		}
		if (replaceable)
		{
			target = pos;
		}
		if (facing == EnumFacing.UP)
		{
			if (!standing.canPlaceBlockAt(worldIn, target))
			{
				return EnumActionResult.FAIL;
			}
			if (worldIn.isRemote)
			{
				return EnumActionResult.SUCCESS;
			}
			int rotation = MathHelper.floor((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
			worldIn.setBlockState(target, this.standing.getDefaultState()
					.withProperty(BlockStandingSign.ROTATION, Integer.valueOf(rotation)), 11);
			placeTile(worldIn, player, target, stack);
			return EnumActionResult.SUCCESS;
		}
		if (!this.wall.canPlaceBlockAt(worldIn, target))
		{
			return EnumActionResult.FAIL;
		}
		if (worldIn.isRemote)
		{
			return EnumActionResult.SUCCESS;
		}
		worldIn.setBlockState(target, this.wall.getDefaultState().withProperty(BlockWallSign.FACING, facing), 11);
		placeTile(worldIn, player, target, stack);
		return EnumActionResult.SUCCESS;
	}

	private static void placeTile(World world, EntityPlayer player, BlockPos pos, ItemStack stack)
	{
		TileEntity te = world.getTileEntity(pos);
		if (te instanceof TileEntitySign && !ItemBlock.setTileEntityNBT(world, player, pos, stack))
		{
			player.openEditSign((TileEntitySign) te);
		}
		if (player instanceof EntityPlayerMP)
		{
			CriteriaTriggers.PLACED_BLOCK.trigger((EntityPlayerMP) player, pos, stack);
		}
		stack.shrink(1);
	}
}
