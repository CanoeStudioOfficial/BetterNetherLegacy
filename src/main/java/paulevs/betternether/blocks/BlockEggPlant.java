package paulevs.betternether.blocks;

import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.entities.EntityFirefly;
import paulevs.betternether.world.BNWorldGenerator;

public class BlockEggPlant extends Block implements IGrowable
{
	public static final PropertyBool DESTRUCTED = PropertyBool.create("destructed");
	private static final AxisAlignedBB EGG_AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
	private static final Potion potion = Potion.getPotionById(19);

	public BlockEggPlant()
	{
		super(Material.PLANTS, MapColor.WHITE_STAINED_HARDENED_CLAY);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(1.0F);
		this.setRegistryName("egg_plant");
		this.setTranslationKey("egg_plant");
		this.setSoundType(SoundType.PLANT);
		this.setTickRandomly(true);
		this.setDefaultState(this.blockState.getBaseState().withProperty(DESTRUCTED, Boolean.FALSE));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { DESTRUCTED });
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState().withProperty(DESTRUCTED, (meta & 1) != 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		return state.getValue(DESTRUCTED) ? 1 : 0;
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return EGG_AABB;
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
	@SideOnly(Side.CLIENT)
	public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand)
	{
		if (!stateIn.getValue(DESTRUCTED))
		{
			worldIn.spawnParticle(EnumParticleTypes.SPELL_MOB,
					pos.getX() + rand.nextDouble(), pos.getY() + 0.4D, pos.getZ() + rand.nextDouble(),
					1.0D, 1.0D, 1.0D);
		}
	}

	@Override
	public void onEntityCollision(World worldIn, BlockPos pos, IBlockState state, Entity entityIn)
	{
		if (state.getValue(DESTRUCTED))
		{
			return;
		}
		if (BNWorldGenerator.enableMobDamage && entityIn instanceof EntityLiving && !((EntityLiving) entityIn).isPotionActive(potion))
		{
			if (!(entityIn instanceof EntityGhast) && !(entityIn instanceof EntityPigZombie) && !(entityIn instanceof EntityFirefly))
			{
				((EntityLiving) entityIn).addPotionEffect(new PotionEffect(potion, 100, 3));
			}
		}
		else if (BNWorldGenerator.enablePlayerDamage && entityIn instanceof EntityPlayer && !((EntityPlayer) entityIn).isPotionActive(potion))
		{
			((EntityPlayer) entityIn).addPotionEffect(new PotionEffect(potion, 100, 3));
		}

		if (!worldIn.isRemote)
		{
			worldIn.setBlockState(pos, state.withProperty(DESTRUCTED, Boolean.TRUE), 3);
			double px = pos.getX() + 0.5D;
			double py = pos.getY() + 0.125D;
			double pz = pos.getZ() + 0.5D;
			worldIn.playSound(null, px, py, pz, SoundType.PLANT.getBreakSound(), SoundCategory.BLOCKS, 1.0F, 1.0F);
			if (worldIn instanceof WorldServer)
			{
				((WorldServer) worldIn).spawnParticle(EnumParticleTypes.BLOCK_CRACK, false, px, py, pz, 24, 0.2D, 0.2D, 0.2D, 0.0D, Block.getStateId(state));
			}
		}
	}

	@Override
	@Nullable
	public AxisAlignedBB getCollisionBoundingBox(IBlockState blockState, IBlockAccess worldIn, BlockPos pos)
	{
		return NULL_AABB;
	}

	private boolean canSurvive(World world, BlockPos pos)
	{
		Block under = world.getBlockState(pos.down()).getBlock();
		return ConfigLoader.isTerrain(under) || under == Blocks.SOUL_SAND || under == this || under == Blocks.NETHERRACK;
	}

	@Override
	public boolean canPlaceBlockAt(World worldIn, BlockPos pos)
	{
		return this.canSurvive(worldIn, pos);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (!this.canSurvive(worldIn, pos))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient)
	{
		return state.getValue(DESTRUCTED);
	}

	@Override
	public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		return state.getValue(DESTRUCTED);
	}

	@Override
	public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state)
	{
		if (state.getValue(DESTRUCTED))
		{
			worldIn.setBlockState(pos, this.getDefaultState(), 3);
		}
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (!worldIn.isRemote && state.getValue(DESTRUCTED) && rand.nextInt(4) == 0)
		{
			worldIn.setBlockState(pos, this.getDefaultState(), 3);
		}
	}

	/**
	 * 高版本 NetherLoot.netherGrass：仅剪刀或精准采集掉落自身。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, net.minecraft.tileentity.TileEntity te, net.minecraft.item.ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		boolean validTool = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof net.minecraft.item.ItemShears
						|| stack.getItem() == net.minecraft.init.Items.SHEARS
						|| net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.init.Enchantments.SILK_TOUCH, stack) > 0);
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new net.minecraft.item.ItemStack(this));
		}
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
