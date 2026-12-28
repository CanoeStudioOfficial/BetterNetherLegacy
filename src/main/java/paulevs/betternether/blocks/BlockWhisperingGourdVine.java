package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockWhisperingGourdVine:
 * bottom tip / middle gourd-bearing / top bare shapes, shape-preserving updates,
 * random growth and shears harvesting gourds from middle segments.
 */
public class BlockWhisperingGourdVine extends Block
{
	public static final PropertyEnum<BlockGloomwispVine.TripleShape> SHAPE = PropertyEnum.<BlockGloomwispVine.TripleShape>create("shape", BlockGloomwispVine.TripleShape.class);
	private static final AxisAlignedBB SHAPE_BOX = new AxisAlignedBB(2.0D / 16.0D, 0.0D, 2.0D / 16.0D, 14.0D / 16.0D, 1.0D, 14.0D / 16.0D);
	private static final int GROW_CHANCE = 16;
	private static final int MAX_GROW_LENGTH = 6;
	private static final int SPACE_BENEATH = 1;
	private static final float[] SAPLING_CHANCES = new float[] { 0.05F, 0.0625F, 0.0833F, 0.1F };

	public BlockWhisperingGourdVine()
	{
		super(Material.VINE, MapColor.GREEN);
		this.setRegistryName("whispering_gourd_vine");
		this.setTranslationKey("whispering_gourd_vine");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.2F);
		this.setResistance(0.2F);
		this.setLightLevel(4.0F / 15.0F);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.BOTTOM));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { SHAPE });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.values()[Math.min(2, Math.max(0, meta & 3))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return SHAPE_BOX;
	}

	@Override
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

	private boolean isSupport(IBlockAccess world, BlockPos pos)
	{
		BlockPos upPos = pos.up();
		IBlockState up = world.getBlockState(upPos);
		return up.getBlock() == this || up.isSideSolid(world, upPos, EnumFacing.DOWN) || up.getBlock().isLeaves(up, world, upPos);
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return super.canPlaceBlockAt(worldIn, pos) && this.isSupport(worldIn, pos);
	}

	private IBlockState updateShape(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		if (!this.isSupport(world, pos))
		{
			return net.minecraft.init.Blocks.AIR.getDefaultState();
		}
		if (world.getBlockState(pos.down()).getBlock() != this)
		{
			return state.withProperty(SHAPE, BlockGloomwispVine.TripleShape.BOTTOM);
		}
		if (state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.BOTTOM)
		{
			return state.withProperty(SHAPE, BlockGloomwispVine.TripleShape.TOP);
		}
		return state;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		IBlockState updated = this.updateShape(state, worldIn, pos);
		if (updated.getBlock() != this)
		{
			worldIn.setBlockToAir(pos);
		}
		else if (updated != state)
		{
			worldIn.setBlockState(pos, updated, 2);
		}
	}

	private boolean canGrow(World world, BlockPos pos)
	{
		BlockPos bottom = pos;
		while (world.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		for (int i = 0; i <= SPACE_BENEATH; i++)
		{
			if (!world.isAirBlock(bottom.down(i)))
			{
				return false;
			}
		}
		BlockPos top = pos;
		while (world.getBlockState(top).getBlock() == this)
		{
			top = top.up();
		}
		return top.getY() - bottom.getY() <= MAX_GROW_LENGTH;
	}

	private void grow(World world, BlockPos pos)
	{
		IBlockState newState = world.getBlockState(pos.up()).getBlock() != this
				? this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.TOP)
				: this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.MIDDLE);
		world.setBlockState(pos, newState, 2);
		BlockPos bottom = pos;
		while (world.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		world.setBlockState(bottom, this.getDefaultState(), 3);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || state.getValue(SHAPE) != BlockGloomwispVine.TripleShape.BOTTOM)
		{
			return;
		}
		if (rand.nextInt(GROW_CHANCE) == 0 && this.canGrow(worldIn, pos))
		{
			this.grow(worldIn, pos);
		}
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		ItemStack stack = playerIn.getHeldItem(hand);
		boolean shear = !stack.isEmpty() && (stack.getItem() instanceof ItemShears || stack.getItem() == Items.SHEARS || stack.getItem().getToolClasses(stack).contains("shears"));
		if (!shear || state.getValue(SHAPE) != BlockGloomwispVine.TripleShape.MIDDLE)
		{
			return super.onBlockActivated(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
		}
		if (!worldIn.isRemote)
		{
			worldIn.setBlockState(pos, state.withProperty(SHAPE, BlockGloomwispVine.TripleShape.TOP), 2);
			Block gourd = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "whispering_gourd"));
			if (gourd != null && gourd != net.minecraft.init.Blocks.AIR)
			{
				spawnAsEntity(worldIn, pos, new ItemStack(gourd, 1 + worldIn.rand.nextInt(2)));
			}
			stack.damageItem(1, playerIn);
		}
		worldIn.playSound(playerIn, pos, SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.BLOCKS, 1.0F, 1.0F);
		return true;
	}

	private static int clampFortune(int fortune)
	{
		return Math.max(0, Math.min(3, fortune));
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		if (state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.MIDDLE)
		{
			Block gourd = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "whispering_gourd"));
			if (gourd != null && gourd != net.minecraft.init.Blocks.AIR)
			{
				drops.add(new ItemStack(gourd, 1 + rand.nextInt(2)));
			}
		}
		else
		{
			Item item = Item.getItemFromBlock(this);
			if (item != Items.AIR && rand.nextFloat() < SAPLING_CHANCES[clampFortune(fortune)])
			{
				drops.add(new ItemStack(item));
			}
		}
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		if (state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.MIDDLE)
		{
			Block gourd = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", "whispering_gourd"));
			if (gourd != null && gourd != net.minecraft.init.Blocks.AIR)
			{
				spawnAsEntity(worldIn, pos, new ItemStack(gourd, 1 + worldIn.rand.nextInt(2)));
			}
			return;
		}
		Item item = Item.getItemFromBlock(this);
		if (item == Items.AIR)
		{
			return;
		}
		int silk = stack != null ? net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) : 0;
		boolean shears = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof ItemShears || stack.getItem() == Items.SHEARS);
		if (shears || silk > 0)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(item));
			return;
		}
		int fortune = stack != null ? net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.FORTUNE, stack) : 0;
		if (worldIn.rand.nextFloat() < SAPLING_CHANCES[clampFortune(fortune)])
		{
			spawnAsEntity(worldIn, pos, new ItemStack(item));
		}
	}
}
