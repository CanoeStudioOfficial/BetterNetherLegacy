package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockBHComposter extends Block
{
	public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 8);

	public BlockBHComposter(String name, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(Material.WOOD, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
		this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, LEVEL);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(LEVEL, Math.min(8, Math.max(0, meta)));
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(LEVEL);
	}

	@Override
	public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ)
	{
		int level = state.getValue(LEVEL);
		ItemStack stack = playerIn.getHeldItem(hand);
		if (level < 8 && !stack.isEmpty())
		{
			float chance = getChance(stack);
			if (chance <= 0.0F)
			{
				return false;
			}
			if (!worldIn.isRemote)
			{
				if (worldIn.rand.nextFloat() < chance)
				{
					worldIn.setBlockState(pos, state.withProperty(LEVEL, Math.min(8, level + 1)), 3);
				}
				if (!playerIn.isCreative())
				{
					stack.shrink(1);
				}
			}
			return true;
		}
		if (level == 8 && stack.isEmpty())
		{
			if (!worldIn.isRemote)
			{
				worldIn.setBlockState(pos, state.withProperty(LEVEL, 0), 3);
				spawnAsEntity(worldIn, pos.up(), new ItemStack(Items.DYE, 1, 15));
			}
			return true;
		}
		return false;
	}

	private static float getChance(ItemStack stack)
	{
		Item item = stack.getItem();
		if (item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.PUMPKIN_SEEDS || item == Items.MELON_SEEDS)
		{
			return 0.3F;
		}
		if (item == Items.APPLE || item == Items.POTATO || item == Items.CARROT || item == Items.WHEAT || item == Items.BEETROOT)
		{
			return 0.65F;
		}
		if (item == Items.BREAD || item == Items.PUMPKIN_PIE || item == Items.CAKE)
		{
			return item == Items.CAKE ? 1.0F : 0.85F;
		}
		if (item == Items.REEDS || item == Items.MELON || item == Item.getItemFromBlock(Blocks.PUMPKIN))
		{
			return 0.5F;
		}
		if (item == Items.DYE && stack.getMetadata() == 15)
		{
			return 0.5F;
		}
		if (item == Item.getItemFromBlock(Blocks.LEAVES) || item == Item.getItemFromBlock(Blocks.LEAVES2)
				|| item == Item.getItemFromBlock(Blocks.SAPLING) || item == Item.getItemFromBlock(Blocks.RED_MUSHROOM)
				|| item == Item.getItemFromBlock(Blocks.BROWN_MUSHROOM))
		{
			return 0.3F;
		}
		if (item == Item.getItemFromBlock(Blocks.TALLGRASS) || item == Item.getItemFromBlock(Blocks.YELLOW_FLOWER)
				|| item == Item.getItemFromBlock(Blocks.RED_FLOWER) || item == Item.getItemFromBlock(Blocks.CACTUS)
				|| item == Item.getItemFromBlock(Blocks.VINE) || item == Item.getItemFromBlock(Blocks.WATERLILY))
		{
			return 0.65F;
		}
		if (item instanceof ItemBlock)
		{
			Block block = ((ItemBlock) item).getBlock();
			String path = block.getRegistryName() == null ? "" : block.getRegistryName().getPath();
			if (path.contains("sapling") || path.contains("leaves") || path.contains("seed"))
			{
				return 0.3F;
			}
			if (path.contains("mushroom") || path.contains("gourd") || path.contains("lily"))
			{
				return 0.65F;
			}
			if (path.contains("grass") || path.contains("moss") || path.contains("fern") || path.contains("roots")
					|| path.contains("equisetum") || path.contains("plant"))
			{
				return 0.5F;
			}
		}
		String path = item.getRegistryName() == null ? "" : item.getRegistryName().getPath();
		if (path.equals("agave_leaf"))
		{
			return 0.5F;
		}
		if (path.equals("hook_mushroom_cooked") || path.equals("herbal_medicine") || path.equals("agave_medicine"))
		{
			return 0.85F;
		}
		return 0.0F;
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
