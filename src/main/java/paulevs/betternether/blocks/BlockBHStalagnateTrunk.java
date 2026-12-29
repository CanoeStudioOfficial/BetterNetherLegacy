package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

public class BlockBHStalagnateTrunk extends Block
{
	public static final PropertyEnum<BlockBHGiantMold.TripleShape> SHAPE = BlockBHGiantMold.SHAPE;
	private static final AxisAlignedBB TRUNK_BOX = new AxisAlignedBB(0.3125D, 0.0D, 0.3125D, 0.6875D, 1.0D, 0.6875D);

	public BlockBHStalagnateTrunk(String name)
	{
		super(Material.WOOD, MapColor.WOOD);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(1.0F);
		this.setDefaultState(this.blockState.getBaseState().withProperty(SHAPE, BlockBHGiantMold.TripleShape.MIDDLE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, SHAPE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(SHAPE, BlockBHGiantMold.TripleShape.values()[Math.min(2, Math.max(0, meta))]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(SHAPE).ordinal();
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		java.util.Random rand = world instanceof net.minecraft.world.World ? ((net.minecraft.world.World) world).rand : RANDOM;
		Block stem = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", "stalagnate_stem"));
		if (stem != null && stem != Blocks.AIR)
		{
			drops.add(new ItemStack(Item.getItemFromBlock(stem)));
		}
		if (rand.nextFloat() < 0.25F)
		{
			Block seed = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", "stalagnate_seed"));
			if (seed != null && seed != Blocks.AIR)
			{
				drops.add(new ItemStack(Item.getItemFromBlock(seed)));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return TRUNK_BOX;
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
}
