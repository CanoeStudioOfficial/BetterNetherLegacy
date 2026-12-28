package paulevs.betternether.blocks;

import java.util.Arrays;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;

/**
 * Second 1.12 metadata page for potted plants. Minecraft 1.12 only allows 16 block states per
 * block metadata value, while the high-version potted_plant block has 24 variants.
 */
public class BlockPottedPlant2 extends BlockPottedPlant
{
	private static final int FIRST_VARIANTS = 16;
	private static final PropertyEnum<EnumPlant> PLANT_2 = PropertyEnum.<EnumPlant>create(
			"plant", EnumPlant.class,
			Arrays.copyOfRange(EnumPlant.values(), FIRST_VARIANTS, EnumPlant.values().length));

	public BlockPottedPlant2()
	{
		super("potted_plant_2",
				Arrays.copyOfRange(EnumPlant.values(), FIRST_VARIANTS, EnumPlant.values().length),
				PLANT_2);
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, new IProperty[] { PLANT_2 });
	}
}
