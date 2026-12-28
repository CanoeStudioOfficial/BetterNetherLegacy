package paulevs.betternether.blocks;

import java.util.Random;

import com.canoestudio.retrofuturelushcave.copper.BlockLightningRod;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;
import paulevs.betternether.advancements.BNCriterion;

/**
 * Obsidian variants ported from BetterNether 26.3:
 * - blue obsidian transforms into blue crying obsidian next to a powered lightning rod;
 * - blue crying obsidian transforms into blue weeping obsidian;
 * - weeping variants emit colored drip particles.
 */
public class BlockBNObsidian extends Block
{
	public static final int PARTICLES_NONE = 0;
	public static final int PARTICLES_CRYING = 1;
	public static final int PARTICLES_WEEPING = 2;

	private final Block transformsTo;
	private final boolean blueTears;
	private final int particleMode;

	public BlockBNObsidian(String name, Block transformsTo, boolean blueTears, int particleMode, int light)
	{
		super(Material.ROCK, MapColor.BLACK);
		this.transformsTo = transformsTo;
		this.blueTears = blueTears;
		this.particleMode = particleMode;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.STONE);
		this.setHardness(50.0F);
		this.setResistance(1200.0F);
		this.setLightLevel(light / 15.0F);
	}

	@Override
	public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos)
	{
		if (this.transformsTo == null || worldIn.isRemote)
		{
			return;
		}
		for (EnumFacing facing : EnumFacing.values())
		{
			BlockPos rodPos = pos.offset(facing);
			IBlockState rodState = worldIn.getBlockState(rodPos);
			if (rodState.getBlock() instanceof BlockLightningRod)
			{
				try
				{
					if (rodState.getValue(BlockLightningRod.POWERED))
					{
						convertByLightning(worldIn, pos, this.transformsTo);
						return;
					}
				}
				catch (Exception ignored)
				{
				}
			}
		}
	}

	public static void convertByLightning(World world, BlockPos pos, Block target)
	{
		if (target == null || world.isRemote)
		{
			return;
		}
		world.setBlockState(pos, target.getDefaultState(), 2);
		AxisAlignedBB box = new AxisAlignedBB(pos).grow(10.0D, 5.0D, 10.0D);
		ItemStack converted = new ItemStack(target, 1);
		for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, box))
		{
			if (player instanceof EntityPlayerMP)
			{
				BNCriterion.CONVERT_BY_LIGHTNING.trigger((EntityPlayerMP) player, converted);
			}
		}
	}

	@Override
	public void randomDisplayTick(IBlockState state, World worldIn, BlockPos pos, Random rand)
	{
		if (this.particleMode == PARTICLES_CRYING)
		{
			if (rand.nextInt(5) == 0)
			{
				this.spawnTear(worldIn, pos, rand);
			}
		}
		else if (this.particleMode == PARTICLES_WEEPING)
		{
			int count = rand.nextInt(2) + 2;
			for (int i = 0; i < count; i++)
			{
				this.spawnTear(worldIn, pos, rand);
			}
		}
	}

	private void spawnTear(World world, BlockPos pos, Random rand)
	{
		EnumFacing direction = EnumFacing.values()[rand.nextInt(EnumFacing.values().length)];
		if (direction == EnumFacing.UP)
		{
			return;
		}
		BlockPos neighbor = pos.offset(direction);
		IBlockState neighborState = world.getBlockState(neighbor);
		if (!world.getBlockState(pos).isOpaqueCube() || !neighborState.isSideSolid(world, neighbor, direction.getOpposite()))
		{
			double d = direction.getXOffset() == 0 ? rand.nextDouble() : 0.5D + direction.getXOffset() * 0.6D;
			double e = direction.getYOffset() == 0 ? rand.nextDouble() : 0.5D + direction.getYOffset() * 0.6D;
			double f = direction.getZOffset() == 0 ? rand.nextDouble() : 0.5D + direction.getZOffset() * 0.6D;
			if (world.isRemote)
			{
				int variant;
				if (this.particleMode == PARTICLES_CRYING)
				{
					variant = 0; // blue tear
				}
				else if (this.blueTears)
				{
					variant = 1; // blue weep
				}
				else
				{
					variant = 2; // vanilla weeping
				}
				BetterNether.proxy.spawnObsidianDrip(world, pos.getX() + d, pos.getY() + e, pos.getZ() + f, variant);
			}
		}
	}
}
