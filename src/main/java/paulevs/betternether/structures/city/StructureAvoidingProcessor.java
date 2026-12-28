package paulevs.betternether.structures.city;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.Template;

/**
 * 1.12.2 移植高版本 StructureAvoidingProcessor：
 * 城市生成时避让已存在的下界要塞等结构，重叠位置直接丢弃城市方块，让两者交错而不是互相覆盖。
 */
public class StructureAvoidingProcessor implements ITemplateProcessor
{
	private final List<StructureBoundingBox> avoid = new ArrayList<StructureBoundingBox>();

	public StructureAvoidingProcessor()
	{
	}

	public StructureAvoidingProcessor(List<StructureBoundingBox> boxes)
	{
		if (boxes != null)
		{
			this.avoid.addAll(boxes);
		}
	}

	public boolean isEmpty()
	{
		return avoid.isEmpty();
	}

	public boolean claimed(World world, BlockPos pos)
	{
		for (StructureBoundingBox box : avoid)
		{
			if (box.isVecInside(pos))
			{
				return true;
			}
		}
		if (world != null && !world.isRemote && world.getChunkProvider() instanceof ChunkProviderServer)
		{
			ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();
			try
			{
				if (provider.isInsideStructure(world, "Fortress", pos))
				{
					return true;
				}
			}
			catch (Throwable ignored)
			{
			}
		}
		return false;
	}

	@Override
	public Template.BlockInfo processBlock(World world, BlockPos worldPos, Template.BlockInfo info)
	{
		if (info == null)
		{
			return null;
		}
		return claimed(world, worldPos) ? null : info;
	}
}
