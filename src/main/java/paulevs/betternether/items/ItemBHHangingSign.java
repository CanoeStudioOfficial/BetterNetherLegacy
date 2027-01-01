package paulevs.betternether.items;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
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
import paulevs.betternether.blocks.BlockBHCeilingHangingSign;
import paulevs.betternether.blocks.BlockBHHangingSign;

public class ItemBHHangingSign extends Item
{
	private final BlockBHCeilingHangingSign ceiling;
	private final BlockBHHangingSign wall;

	public ItemBHHangingSign(BlockBHCeilingHangingSign ceiling, BlockBHHangingSign wall)
	{
		this.ceiling = ceiling;
		this.wall = wall;
		this.setMaxStackSize(16);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public int getItemBurnTime(ItemStack stack)
	{
		return 800;
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand,
			EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		IBlockState state = worldIn.getBlockState(pos);
		boolean replaceable = state.getBlock().isReplaceable(worldIn, pos);
		if (facing == EnumFacing.UP || (!state.getMaterial().isSolid() && !replaceable))
		{
			return EnumActionResult.FAIL;
		}
		BlockPos target = replaceable ? pos : pos.offset(facing);
		ItemStack stack = player.getHeldItem(hand);
		if (!player.canPlayerEdit(target, facing, stack))
		{
			return EnumActionResult.FAIL;
		}
		if (facing == EnumFacing.DOWN)
		{
			if (!this.ceiling.canPlaceBlockAt(worldIn, target))
			{
				return EnumActionResult.FAIL;
			}
			if (worldIn.isRemote)
			{
				return EnumActionResult.SUCCESS;
			}
			int rotation = MathHelper.floor((player.rotationYaw * 16.0F / 360.0F) + 0.5D) & 15;
			worldIn.setBlockState(target, this.ceiling.getDefaultState()
					.withProperty(BlockBHCeilingHangingSign.ROTATION, Integer.valueOf(rotation)), 11);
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
