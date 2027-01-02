package paulevs.betternether.blocks;

import java.util.Locale;

import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.tileentities.TileEntityBHShelf;

public class BlockBHShelf extends BlockBHHorizontal implements ITileEntityProvider
{
	public static final PropertyBool POWERED = PropertyBool.create("powered");
	public static final PropertyEnum<SideChain> SIDE_CHAIN = PropertyEnum.create("side_chain", SideChain.class);

	public enum SideChain implements IStringSerializable
	{
		UNCONNECTED, LEFT, RIGHT, CENTER;

		private final String name = this.name().toLowerCase(Locale.ROOT);

		@Override
		public String getName()
		{
			return this.name;
		}
	}

	public BlockBHShelf(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		super(name, material, color, sound, hardness, resistance, light);
		this.hasTileEntity = true;
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, FACING, POWERED, SIDE_CHAIN);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new TileEntityBHShelf();
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		if (worldIn.isRemote)
		{
			return true;
		}
		TileEntity te = worldIn.getTileEntity(pos);
		if (!(te instanceof TileEntityBHShelf))
		{
			return false;
		}
		TileEntityBHShelf shelf = (TileEntityBHShelf) te;
		ItemStack held = playerIn.getHeldItem(hand);
		if (!held.isEmpty())
		{
			if (shelf.addItem(held))
			{
				if (!playerIn.isCreative())
				{
					held.shrink(1);
				}
				return true;
			}
			return false;
		}
		ItemStack out = shelf.removeLast();
		if (!out.isEmpty())
		{
			if (!playerIn.inventory.addItemStackToInventory(out))
			{
				this.spawnAsEntity(worldIn, pos, out);
			}
			return true;
		}
		return false;
	}

	@Override
	public void breakBlock(World worldIn, BlockPos pos, IBlockState state)
	{
		TileEntity te = worldIn.getTileEntity(pos);
		if (te instanceof TileEntityBHShelf)
		{
			InventoryHelper.dropInventoryItems(worldIn, pos, (TileEntityBHShelf) te);
		}
		super.breakBlock(worldIn, pos, state);
	}

	@Override
	public boolean hasComparatorInputOverride(IBlockState state)
	{
		return true;
	}

	@Override
	public int getComparatorInputOverride(IBlockState blockState, World worldIn, BlockPos pos)
	{
		TileEntity te = worldIn.getTileEntity(pos);
		return te instanceof TileEntityBHShelf ? ((TileEntityBHShelf) te).getFilledSlots() : 0;
	}

	@Override
	public boolean shouldSideBeRendered(IBlockState blockState, IBlockAccess blockAccess, BlockPos pos, EnumFacing side)
	{
		return true;
	}
}
