package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockLumabusVine:
 * TripleShape bottom/middle/top, bottom bulb light 15, seed drops/pick, bonemeal growth.
 */
public class BlockLumabusVine extends Block implements IGrowable
{
	public static final PropertyEnum<BlockGloomwispVine.TripleShape> SHAPE = PropertyEnum.<BlockGloomwispVine.TripleShape>create("shape", BlockGloomwispVine.TripleShape.class);
	private static final AxisAlignedBB MIDDLE_SHAPE = new AxisAlignedBB(4.0D / 16.0D, 0.0D, 4.0D / 16.0D, 12.0D / 16.0D, 1.0D, 12.0D / 16.0D);
	private static final AxisAlignedBB BOTTOM_SHAPE = new AxisAlignedBB(2.0D / 16.0D, 4.0D / 16.0D, 2.0D / 16.0D, 14.0D / 16.0D, 1.0D, 14.0D / 16.0D);
	private final String seedName;
	private final int maxGrowLength = 9;
	private final int spaceBeneath = 1;
	private static final float[] SAPLING_CHANCES = new float[] { 0.05F, 0.0625F, 0.0833F, 0.1F };

	public BlockLumabusVine(String name, String seedName, MapColor color, int light)
	{
		super(Material.VINE, color);
		this.seedName = seedName;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.2F);
		this.setResistance(0.2F);
		if (light > 0)
		{
			this.setLightLevel(light / 15.0F);
		}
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
		return state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.BOTTOM ? BOTTOM_SHAPE : MIDDLE_SHAPE;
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
	public int getLightValue(IBlockState state)
	{
		return state.getValue(SHAPE) == BlockGloomwispVine.TripleShape.BOTTOM ? 15 : 0;
	}

	@Override
	public EnumOffsetType getOffsetType()
	{
		return EnumOffsetType.XZ;
	}

	protected boolean isSupport(IBlockAccess world, BlockPos pos)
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

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.isSupport(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
			return;
		}
		BlockGloomwispVine.TripleShape shape = this.shapeAt(worldIn, pos);
		if (shape != state.getValue(SHAPE))
		{
			worldIn.setBlockState(pos, state.withProperty(SHAPE, shape), 2);
		}
	}

	private BlockGloomwispVine.TripleShape shapeAt(IBlockAccess world, BlockPos pos)
	{
		if (world.getBlockState(pos.down()).getBlock() != this)
		{
			return BlockGloomwispVine.TripleShape.BOTTOM;
		}
		if (world.getBlockState(pos.up()).getBlock() != this)
		{
			return BlockGloomwispVine.TripleShape.TOP;
		}
		return BlockGloomwispVine.TripleShape.MIDDLE;
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		BlockPos bottom = pos;
		while (worldIn.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		for (int i = 0; i <= this.spaceBeneath; i++)
		{
			if (!worldIn.isAirBlock(bottom.down(i)))
			{
				return false;
			}
		}
		BlockPos top = pos;
		while (worldIn.getBlockState(top).getBlock() == this)
		{
			top = top.up();
		}
		return top.getY() - bottom.getY() <= this.maxGrowLength;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return this.canGrow(worldIn, pos, state, false);
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		IBlockState newState;
		if (worldIn.getBlockState(pos.up()).getBlock() != this)
		{
			newState = this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.TOP);
		}
		else
		{
			newState = this.getDefaultState().withProperty(SHAPE, BlockGloomwispVine.TripleShape.MIDDLE);
		}
		worldIn.setBlockState(pos, newState, 2);
		BlockPos bottom = pos;
		while (worldIn.getBlockState(bottom).getBlock() == this)
		{
			bottom = bottom.down();
		}
		worldIn.setBlockState(bottom, this.getDefaultState(), 3);
	}

	private Item getSeedItem()
	{
		Block block = ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("betternether", this.seedName));
		return block == null || block == net.minecraft.init.Blocks.AIR ? Item.getItemFromBlock(this) : Item.getItemFromBlock(block);
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return this.getSeedItem();
	}

	@Override
	public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player)
	{
		return new ItemStack(this.getSeedItem());
	}

	private static int clampFortune(int fortune)
	{
		return Math.max(0, Math.min(3, fortune));
	}

	private Item getGlowstonePileItem()
	{
		Item pile = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("betternether", "glowstone_pile"));
		return pile == null ? net.minecraft.init.Items.AIR : pile;
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Random rand = world instanceof World ? ((World) world).rand : RANDOM;
		Item seed = this.getSeedItem();
		if (seed != net.minecraft.init.Items.AIR && rand.nextFloat() < SAPLING_CHANCES[clampFortune(fortune)])
		{
			drops.add(new ItemStack(seed));
		}
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		BlockGloomwispVine.TripleShape shape = state.getValue(SHAPE);
		boolean shears = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof net.minecraft.item.ItemShears || stack.getItem() == net.minecraft.init.Items.SHEARS);
		boolean hoe = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof net.minecraft.item.ItemHoe || stack.getItem().getToolClasses(stack).contains("hoe"));
		int silk = stack != null ? net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) : 0;
		int fortune = stack != null ? net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.FORTUNE, stack) : 0;
		Item seed = this.getSeedItem();
		if (seed != net.minecraft.init.Items.AIR)
		{
			if (shape == BlockGloomwispVine.TripleShape.BOTTOM && (shears || silk > 0))
			{
				spawnAsEntity(worldIn, pos, new ItemStack(seed, 1 + worldIn.rand.nextInt(3)));
			}
			else if (worldIn.rand.nextFloat() < SAPLING_CHANCES[clampFortune(fortune)])
			{
				spawnAsEntity(worldIn, pos, new ItemStack(seed));
			}
		}
		if (shape == BlockGloomwispVine.TripleShape.BOTTOM && (shears || hoe || silk > 0))
		{
			Item pile = this.getGlowstonePileItem();
			if (pile != net.minecraft.init.Items.AIR)
			{
				spawnAsEntity(worldIn, pos, new ItemStack(pile, 1 + worldIn.rand.nextInt(3)));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
