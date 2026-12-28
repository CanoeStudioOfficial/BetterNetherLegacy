package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version BlockTerrain / BonemealNyliumLike.
 */
public class BlockTerrain extends Block implements IGrowable
{
	public static final SoundType TERRAIN_SOUND = SoundType.STONE;

	private final TerrainBonemeal.Feature feature;

	public BlockTerrain(String name, MapColor color, TerrainBonemeal.Feature feature)
	{
		super(Material.ROCK, color);
		this.feature = feature;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(TERRAIN_SOUND);
		this.setHardness(0.4F);
		this.setResistance(0.4F);
		this.setHarvestLevel("pickaxe", 0);
	}

	public TerrainBonemeal.Feature getFeature()
	{
		return this.feature;
	}

	public boolean isNylium()
	{
		return this.feature == TerrainBonemeal.Feature.JUNGLE_GRASS
				|| this.feature == TerrainBonemeal.Feature.MUSHROOM_GRASS
				|| this.feature == TerrainBonemeal.Feature.SEPIA_MUSHROOM_GRASS
				|| this.feature == TerrainBonemeal.Feature.SWAMPLAND_GRASS;
	}

	public boolean isPlantableGround()
	{
		return this.feature != TerrainBonemeal.Feature.CEILING_MUSHROOMS;
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		drops.add(new ItemStack(Blocks.NETHERRACK));
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return this.feature != null && worldIn.isAirBlock(pos.up());
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return this.feature != null && worldIn.isAirBlock(pos.up());
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (this.feature != null)
		{
			TerrainBonemeal.grow(worldIn, rand, pos, this.feature);
		}
	}
}
