package paulevs.betternether.asm;

import java.util.Random;

import com.canoestudio.retrofuturecore.structure.TemplateBlock;
import com.canoestudio.retrofuturecore.structure.TemplateProcessor;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.world.NetherGameRules;

/**
 * High-version BlockAgeProcessorMixin equivalent, built on RetroFutureCore's TemplateProcessor API.
 */
public final class BNBlueRuinedPortalProcessor implements TemplateProcessor
{
	public static final BNBlueRuinedPortalProcessor INSTANCE = new BNBlueRuinedPortalProcessor();

	private BNBlueRuinedPortalProcessor()
	{
	}

	@Override
	public TemplateBlock process(World world, BlockPos pos, TemplateBlock block, Random random)
	{
		if (world == null || pos == null || block == null)
		{
			return block;
		}
		if (!block.is("minecraft:obsidian") || !NetherGameRules.generateBlueRuinedPortals(world))
		{
			return block;
		}
		if ((pos.getX() + pos.getZ()) % 3 != 0)
		{
			return block;
		}
		if (random == null)
		{
			random = new Random(net.minecraft.util.math.MathHelper.getPositionRandom(pos));
		}
		IBlockState target = random.nextFloat() < 0.15F
				? BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN.getDefaultState()
				: BuildingBlocksRegister.BLUE_OBSIDIAN.getDefaultState();
		return block.withState(target);
	}
}
