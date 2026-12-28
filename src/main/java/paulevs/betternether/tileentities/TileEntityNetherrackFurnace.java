package paulevs.betternether.tileentities;

import net.minecraft.item.ItemStack;

public class TileEntityNetherrackFurnace extends TileEntityForge
{
	public String getName()
	{
		return this.hasCustomName() ? this.furnaceCustomName : "container.furnace";
	}
	
	@Override
	protected int getBurnTimeDivisor()
	{
		return 1;
	}

	public int getCookTime(ItemStack stack)
	{
		return 200;
	}
}
