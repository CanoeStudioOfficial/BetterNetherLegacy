package paulevs.betternether.client;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import paulevs.betternether.tileentities.TileEntityBHChest;

/**
 * Prevents TileEntityChestRenderer from being inherited by TileEntityBHChest.
 */
public class EmptyTileEntityRenderer extends TileEntitySpecialRenderer<TileEntityBHChest>
{
	@Override
	public void render(TileEntityBHChest te, double x, double y, double z, float partialTicks, int destroyStage, float alpha)
	{
	}
}
