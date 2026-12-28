package paulevs.betternether.blocks;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockPottedPlant extends Block
{
	public static enum EnumPlant implements IStringSerializable
	{
		AGAVE("agave", BlocksRegister.BLOCK_AGAVE),
		BARREL_CACTUS("barrel_cactus", BlocksRegister.BLOCK_BARREL_CACTUS),
		BLACK_APPLE("black_apple", BlocksRegister.BLOCK_BLACK_APPLE_SEED),
		BLACK_BUSH("black_bush", BlocksRegister.BLOCK_BLACK_BUSH),
		EGG_PLANT("egg_plant", BlocksRegister.BLOCK_EGG_PLANT),
		INK_BUSH("ink_bush", BlocksRegister.BLOCK_INK_BUSH_SEED),
		REEDS("reeds", BlocksRegister.BLOCK_NETHER_REED),
		NETHER_CACTUS("nether_cactus", BlocksRegister.BLOCK_NETHER_CACTUS),
		NETHER_GRASS("nether_grass", BlocksRegister.BLOCK_NETHER_GRASS),
		ORANGE_MUSHROOM("orange_mushroom", BlocksRegister.BLOCK_ORANGE_MUSHROOM),
		RED_MOLD("red_mold", BlocksRegister.BLOCK_RED_MOLD),
		GRAY_MOLD("gray_mold", BlocksRegister.BLOCK_GRAY_MOLD),
		MAGMA_FLOWER("magma_flower", BlocksRegister.BLOCK_MAGMA_FLOWER),
		NETHER_WART("nether_wart", BlocksRegister.BLOCK_WART_SEED),
		BONE_GRASS("bone_grass", PlantsBlocksRegister.BONE_GRASS),
		BONE_MUSHROOM("bone_mushroom", BlocksRegister.BLOCK_BONE_MUSHROOM),
		GLOOMWOOD("gloomwood", PlantsBlocksRegister.GLOOMWOOD_SAPLING),
		JELLYFISH_MUSHROOM("jellyfish_mushroom", PlantsBlocksRegister.JELLYFISH_MUSHROOM_SAPLING),
		JUNGLE_PLANT("jungle_plant", VinesPlantsBlocksRegister.JUNGLE_PLANT),
		MC_WART("wart", Blocks.NETHER_WART),
		SMOKER("smoker", BlocksRegister.BLOCK_SMOKER),
		SOUL_GRASS("soul_grass", PlantsBlocksRegister.SOUL_GRASS),
		SWAMP_GRASS("swamp_grass", PlantsBlocksRegister.SWAMP_GRASS),
		WILLOW("willow", PlantsBlocksRegister.WILLOW_SAPLING);

		private final String name;
		private final int index;
		private Block block;

		private EnumPlant(String name, Block block)
		{
			this.name = name;
			if (block != null)
			{
				this.block = block;
			}
			else
			{
				this.block = Blocks.AIR;
			}
			this.index = this.ordinal();
		}

		public String toString()
		{
			return this.name;
		}

		public String getName()
		{
			return this.name;
		}

		public int getIndex()
		{
			return this.index;
		}
	}

	private static final int FIRST_VARIANTS = 16;
	public static final PropertyEnum<EnumPlant> PLANT = PropertyEnum.<EnumPlant>create(
			"plant", EnumPlant.class, Arrays.copyOfRange(EnumPlant.values(), 0, FIRST_VARIANTS));
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.125, -0.5, 0.125, 0.875, 0.875, 0.875);
	private static final Map<String, IBlockState> PLANT_STATES = new HashMap<String, IBlockState>();

	private final EnumPlant[] variants;
	private final PropertyEnum<EnumPlant> plantProperty;
	private final Map<EnumPlant, Integer> metaMap = new HashMap<EnumPlant, Integer>();

	public BlockPottedPlant()
	{
		this("potted_plant", Arrays.copyOfRange(EnumPlant.values(), 0, FIRST_VARIANTS), PLANT);
	}

	public BlockPottedPlant(String name, EnumPlant[] variants)
	{
		this(name, variants, PropertyEnum.<EnumPlant>create("plant", EnumPlant.class, Arrays.asList(variants)));
	}

	protected BlockPottedPlant(String name, EnumPlant[] variants, PropertyEnum<EnumPlant> property)
	{
		super(Material.PLANTS);
		this.variants = variants;
		this.plantProperty = property;
		this.setHardness(0.5F);
		this.setResistance(0.5F);
		this.setSoundType(SoundType.PLANT);
		this.setTranslationKey(name);
		this.setRegistryName(name);
		for (int i = 0; i < variants.length; i++)
		{
			this.metaMap.put(variants[i], i);
			Block plant = variants[i].block;
			if (plant != null && plant != Blocks.AIR)
			{
				PLANT_STATES.put(plant.getTranslationKey(),
						this.getDefaultState().withProperty(this.plantProperty, variants[i]));
			}
		}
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
	public int damageDropped(IBlockState state)
	{
		return 0;
	}

	public static boolean hasPlant(Block block)
	{
		return block != null && PLANT_STATES.containsKey(block.getTranslationKey());
	}

	public static IBlockState getPlantState(Block plant)
	{
		if (plant == null)
		{
			return null;
		}
		return PLANT_STATES.get(plant.getTranslationKey());
	}

	public static IBlockState getRandomState(Random random)
	{
		EnumPlant[] values = EnumPlant.values();
		for (int i = 0; i < values.length; i++)
		{
			EnumPlant plant = values[random.nextInt(values.length)];
			IBlockState state = getPlantState(plant.block);
			if (state != null)
			{
				return state;
			}
		}
		return BlocksRegister.BLOCK_POTTED_PLANT.getDefaultState();
	}

	public IBlockState getBlockState(Block plant)
	{
		return getPlantState(plant);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		// Called by Block's constructor before this instance's plantProperty is assigned.
		return new BlockStateContainer(this, new IProperty[] { this.plantProperty != null ? this.plantProperty : PLANT });
	}

	@Override
	public BlockFaceShape getBlockFaceShape(IBlockAccess worldIn, IBlockState state, BlockPos pos, EnumFacing face)
	{
		return BlockFaceShape.UNDEFINED;
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		if (meta < 0 || meta >= this.variants.length)
		{
			meta = 0;
		}
		return this.getDefaultState().withProperty(this.plantProperty, this.variants[meta]);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		Integer meta = this.metaMap.get(state.getValue(this.plantProperty));
		return meta == null ? 0 : meta;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		Block plant = state.getValue(this.plantProperty).block;
		AxisAlignedBB plantBox = plant.getBoundingBox(plant.getDefaultState(), source, pos);
		return FULL_BLOCK_AABB.union(plantBox.offset(0.0D, -0.5D, 0.0D));
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return FULL_BLOCK_AABB;
	}

	@Override
	public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos)
	{
		EnumPlant plant = state.getValue(this.plantProperty);
		if (plant == EnumPlant.WILLOW)
		{
			return 12;
		}
		if (plant == EnumPlant.JELLYFISH_MUSHROOM)
		{
			return 13;
		}
		return 0;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.CUTOUT;
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!(worldIn.getBlockState(pos.down()).getBlock() instanceof BlockBNPot))
		{
			this.dropBlockAsItem(worldIn, pos, state, 0);
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		return Item.getItemFromBlock(state.getValue(this.plantProperty).block);
	}

	@Override
	public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state)
	{
		return new ItemStack(state.getValue(this.plantProperty).block);
	}
}
