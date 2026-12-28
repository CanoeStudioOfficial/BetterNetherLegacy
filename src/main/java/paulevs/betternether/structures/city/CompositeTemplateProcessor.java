package paulevs.betternether.structures.city;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.Template;

/**
 * 1.12.2 模板处理器链：按顺序执行 CityPalette 与结构避让处理器。
 */
public class CompositeTemplateProcessor implements ITemplateProcessor
{
	private final ITemplateProcessor[] processors;

	public CompositeTemplateProcessor(ITemplateProcessor... processors)
	{
		this.processors = processors;
	}

	@Override
	public Template.BlockInfo processBlock(World world, BlockPos worldPos, Template.BlockInfo info)
	{
		Template.BlockInfo current = info;
		for (ITemplateProcessor processor : processors)
		{
			if (processor == null)
			{
				continue;
			}
			current = processor.processBlock(world, worldPos, current);
			if (current == null)
			{
				return null;
			}
		}
		return current;
	}
}
