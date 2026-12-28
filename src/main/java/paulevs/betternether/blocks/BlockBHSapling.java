package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.TerrainGen;
import paulevs.betternether.BetterNether;
import paulevs.betternether.world.TreeGenerator;
import paulevs.betternether.world.NetherGameRules;

public class BlockBHSapling extends BlockBush implements IGrowable
{
	public static final PropertyInteger STAGE = PropertyInteger.create("stage", 0, 1);
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.875D, 0.75D);
	private static final AxisAlignedBB JELLYFISH_AABB = new AxisAlignedBB(0.25D, 0.0D, 0.25D, 0.75D, 0.375D, 0.75D);

	protected final Block log;
	protected final Block leaves;
	protected final int minHeight;
	protected final int maxHeight;

	public BlockBHSapling(String name, MapColor color, Block log, Block leaves, int minHeight, int maxHeight)
	{
		super(Material.PLANTS);
		this.log = log;
		this.leaves = leaves;
		this.minHeight = minHeight;
		this.maxHeight = maxHeight;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(STAGE, 0));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, STAGE);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(STAGE, meta & 1);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(STAGE);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return this.specialName().equals("jellyfish_mushroom_sapling") ? JELLYFISH_AABB : AABB;
	}

	@Override
	protected boolean canSustainBush(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.MYCELIUM || block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND)
		{
			return true;
		}
		Material material = state.getMaterial();
		return state.isFullBlock() && (material == Material.ROCK || material == Material.GROUND || material == Material.GRASS || material == Material.SAND);
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		super.updateTick(worldIn, pos, state, rand);
		if (!worldIn.isAreaLoaded(pos, 1))
		{
			return;
		}
		boolean fertile = worldIn.getBlockState(pos.down()).getBlock() instanceof BlockFarmland;
		int chance = fertile ? 8 : 16;
		if (rand.nextInt(chance) == 0)
		{
			String special = this.specialName();
			float bonemealChance;
			if (special.equals("giant_mold_sapling") || special.equals("jellyfish_mushroom_sapling"))
			{
				bonemealChance = 0.4F;
			}
			else if (special.equals("soul_lily_sapling"))
			{
				bonemealChance = fertile ? 0.5F : 0.25F;
			}
			else
			{
				bonemealChance = 0.45F;
			}
			if (rand.nextFloat() < bonemealChance)
			{
				this.grow(worldIn, rand, pos, state);
			}
		}
	}

	protected String specialName()
	{
		return this.getRegistryName() == null ? "" : this.getRegistryName().getPath();
	}

	protected String getTreeId()
	{
		String name = this.specialName();
		if (name.equals("gloomwood_sapling")) return "tree_gloomwood";
		if (name.equals("mushroom_fir_sapling")) return "tree_mushroom_fir";
		if (name.equals("nether_sakura_sapling")) return "tree_sakura";
		if (name.equals("rubeus_sapling")) return "tree_rubeus";
		if (name.equals("willow_sapling")) return "tree_willow";
		if (name.equals("anchor_tree_sapling")) return "anchor_tree";
		return null;
	}

	protected boolean isSpecialSapling()
	{
		String name = this.specialName();
		return name.equals("giant_mold_sapling") || name.equals("jellyfish_mushroom_sapling") || name.equals("soul_lily_sapling");
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		if (this.specialName().equals("gloomwood_sapling") && !this.hasRoomToGrow(worldIn, pos))
		{
			return false;
		}
		return this.log != null || this.isSpecialSapling() || this.getTreeId() != null;
	}

	private boolean hasRoomToGrow(World world, BlockPos pos)
	{
		int free = 0;
		BlockPos cursor = pos.up();
		while (free < 40)
		{
			IBlockState state = world.getBlockState(cursor);
			if (!state.getBlock().isAir(state, world, cursor) && !state.getMaterial().isReplaceable())
			{
				break;
			}
			free++;
			cursor = cursor.up();
		}
		return 1 + free >= 12;
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (!this.canGrow(worldIn, pos, state, false))
		{
			return false;
		}
		String special = this.specialName();
		if (special.equals("giant_mold_sapling") || special.equals("jellyfish_mushroom_sapling"))
		{
			return worldIn.rand.nextFloat() < 0.4F;
		}
		if (special.equals("soul_lily_sapling"))
		{
			boolean fertile = worldIn.getBlockState(pos.down()).getBlock() instanceof BlockFarmland;
			return fertile ? worldIn.rand.nextBoolean() : worldIn.rand.nextInt(4) == 0;
		}
		return worldIn.rand.nextFloat() < 0.45F;
	}

	protected boolean isQuad(World world, BlockPos pos, int dx, int dz, IBlockState state)
	{
		Block block = state.getBlock();
		return world.getBlockState(pos.add(dx, 0, dz)).getBlock() == block
				&& world.getBlockState(pos.add(dx + 1, 0, dz)).getBlock() == block
				&& world.getBlockState(pos.add(dx, 0, dz + 1)).getBlock() == block
				&& world.getBlockState(pos.add(dx + 1, 0, dz + 1)).getBlock() == block;
	}

	protected BlockPos findQuadCorner(World world, BlockPos pos, IBlockState state)
	{
		for (int dx = 0; dx >= -1; dx--)
		{
			for (int dz = 0; dz >= -1; dz--)
			{
				if (this.isQuad(world, pos, dx, dz, state))
				{
					return pos.add(dx, 0, dz);
				}
			}
		}
		return null;
	}

	protected void setQuad(World world, BlockPos corner, IBlockState state)
	{
		world.setBlockState(corner, state, 4);
		world.setBlockState(corner.add(1, 0, 0), state, 4);
		world.setBlockState(corner.add(0, 0, 1), state, 4);
		world.setBlockState(corner.add(1, 0, 1), state, 4);
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		String special = this.specialName();
		if (special.equals("gloomwood_sapling") && !this.hasRoomToGrow(worldIn, pos))
		{
			return;
		}
		if (special.equals("giant_mold_sapling"))
		{
			if (worldIn.isAirBlock(pos.up()) && worldIn.isAirBlock(pos.up(2)))
			{
				worldIn.setBlockToAir(pos);
				TreeGenerator.generateGiantMold(worldIn, pos.down(), rand);
			}
			return;
		}
		if (special.equals("jellyfish_mushroom_sapling"))
		{
			if (worldIn.isAirBlock(pos.up()) && worldIn.isAirBlock(pos.up(2)))
			{
				worldIn.setBlockToAir(pos);
				TreeGenerator.generateJellyfishMushroom(worldIn, pos.down(), rand);
			}
			return;
		}
		if (special.equals("soul_lily_sapling"))
		{
			worldIn.setBlockToAir(pos);
			TreeGenerator.generateSoulLily(worldIn, pos.down(), rand);
			return;
		}

		if (state.getValue(STAGE) == 0)
		{
			worldIn.setBlockState(pos, state.cycleProperty(STAGE), 4);
			return;
		}

		if (this.log == null || !TerrainGen.saplingGrowTree(worldIn, rand, pos))
		{
			return;
		}

		String treeId = this.getTreeId();
		if (treeId == null)
		{
			return;
		}

		// 2x2 mega saplings: old willow and giant anchor tree.
		if (special.equals("willow_sapling") && NetherGameRules.growLargeWillows(worldIn))
		{
			BlockPos corner = this.findQuadCorner(worldIn, pos, state);
			if (corner != null)
			{
				IBlockState saplingState = state;
				this.setQuad(worldIn, corner, Blocks.AIR.getDefaultState());
				if (TreeGenerator.generateTree("tree_old_willow", worldIn, corner.down(), rand))
				{
					return;
				}
				this.setQuad(worldIn, corner, saplingState);
				return;
			}
		}

		worldIn.setBlockToAir(pos);
		if (!TreeGenerator.generateTree(treeId, worldIn, pos.down(), rand))
		{
			worldIn.setBlockState(pos, state, 4);
		}
	}
}
