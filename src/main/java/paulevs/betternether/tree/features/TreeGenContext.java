package paulevs.betternether.tree.features;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.util.math.BlockPos;

/**
 * 1.12.2 replacement for the high version's per-thread {@code StructureGeneratorThreadContext}.
 */
public final class TreeGenContext
{
	public final BlockPos.MutableBlockPos POS = new BlockPos.MutableBlockPos();
	public final BlockPos.MutableBlockPos POS2 = new BlockPos.MutableBlockPos();
	public final Map<BlockPos, Byte> LOGS_DIST = new HashMap<BlockPos, Byte>();
	public final Set<BlockPos> BLOCKS = new HashSet<BlockPos>();
	public final Set<BlockPos> POINTS = new HashSet<BlockPos>();
	public final Set<BlockPos> MIDDLE = new HashSet<BlockPos>();
	public final Set<BlockPos> TOP = new HashSet<BlockPos>();

	public void clear()
	{
		LOGS_DIST.clear();
		BLOCKS.clear();
		POINTS.clear();
		MIDDLE.clear();
		TOP.clear();
	}
}
