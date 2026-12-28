package paulevs.betternether.portals;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 1.12.2 port of high-version BNPortalShape:
 * flood-fills an arbitrary portal interior in the X or Z plane and accepts any obsidian-like frame.
 */
public class BNPortalShape
{
	private static final EnumFacing[] DIR_X = new EnumFacing[] { EnumFacing.UP, EnumFacing.DOWN, EnumFacing.EAST, EnumFacing.WEST };
	private static final EnumFacing[] DIR_Z = new EnumFacing[] { EnumFacing.UP, EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH };
	public static final int MAX_SEARCH_DIST = 21;

	private final World world;
	private final BlockPos origin;
	private final EnumFacing.Axis axis;
	private BlockPos min;
	private BlockPos max;
	private final boolean valid;
	private final List<BlockPos> portalBlocks = new ArrayList<BlockPos>();
	private int numPortalBlocks = 0;

	public BNPortalShape(World world, BlockPos start, EnumFacing.Axis axis)
	{
		this.world = world;
		this.origin = start;
		this.axis = axis;
		this.valid = this.getPortalBlocks(start, axis == EnumFacing.Axis.X ? DIR_X : DIR_Z);
	}

	private boolean getPortalBlocks(BlockPos start, EnumFacing[] directions)
	{
		this.portalBlocks.clear();
		this.numPortalBlocks = 0;
		this.min = start;
		this.max = start;
		Stack<BlockPos> todo = new Stack<BlockPos>();
		todo.add(start);
		while (!todo.isEmpty())
		{
			BlockPos p = todo.pop();
			if (this.portalBlocks.contains(p))
			{
				continue;
			}
			IBlockState state = this.world.getBlockState(p);
			if (state.getBlock() == Blocks.PORTAL)
			{
				this.numPortalBlocks++;
			}
			this.portalBlocks.add(p);
			if (p.getX() < this.min.getX() || p.getY() < this.min.getY() || p.getZ() < this.min.getZ())
			{
				this.min = new BlockPos(Math.min(this.min.getX(), p.getX()), Math.min(this.min.getY(), p.getY()), Math.min(this.min.getZ(), p.getZ()));
			}
			if (p.getX() > this.max.getX() || p.getY() > this.max.getY() || p.getZ() > this.max.getZ())
			{
				this.max = new BlockPos(Math.max(this.max.getX(), p.getX()), Math.max(this.max.getY(), p.getY()), Math.max(this.max.getZ(), p.getZ()));
			}
			for (EnumFacing d : directions)
			{
				BlockPos pp = p.offset(d);
				if (!this.portalBlocks.contains(pp))
				{
					if (Math.abs(pp.getX() - start.getX()) > MAX_SEARCH_DIST
							|| Math.abs(pp.getZ() - start.getZ()) > MAX_SEARCH_DIST
							|| Math.abs(pp.getY() - start.getY()) > MAX_SEARCH_DIST)
					{
						this.portalBlocks.clear();
						return false;
					}
					IBlockState next = this.world.getBlockState(pp);
					if (this.isEmpty(next))
					{
						todo.add(pp);
					}
					else if (!this.isFrame(next))
					{
						this.portalBlocks.clear();
						return false;
					}
				}
			}
		}
		return !this.portalBlocks.isEmpty();
	}

	private boolean isFrame(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.OBSIDIAN)
		{
			return true;
		}
		ResourceLocation id = block.getRegistryName();
		if (id == null)
		{
			return false;
		}
		String path = id.getPath();
		return path.contains("crying_obsidian") || path.contains("weeping_obsidian");
	}

	private boolean isEmpty(IBlockState state)
	{
		Block block = state.getBlock();
		return block == Blocks.AIR || block == Blocks.FIRE || block == Blocks.PORTAL;
	}

	public BlockPos calculateBottomLeft()
	{
		return this.valid ? this.min : null;
	}

	public int calculateWidth()
	{
		if (!this.valid)
		{
			return 0;
		}
		return this.axis == EnumFacing.Axis.X ? this.max.getX() - this.min.getX() : this.max.getZ() - this.min.getZ();
	}

	public int calculateHeight()
	{
		return this.valid ? this.max.getY() - this.min.getY() : 0;
	}

	public boolean isValid()
	{
		return this.valid && this.portalBlocks.size() > 0;
	}

	public void createPortalBlocks(World world)
	{
		IBlockState portal = Blocks.PORTAL.getDefaultState().withProperty(BlockPortal.AXIS, this.axis);
		for (BlockPos p : this.portalBlocks)
		{
			world.setBlockState(p, portal, 18);
		}
	}

	public boolean isComplete()
	{
		return this.valid && this.numPortalBlocks == this.portalBlocks.size();
	}
}
