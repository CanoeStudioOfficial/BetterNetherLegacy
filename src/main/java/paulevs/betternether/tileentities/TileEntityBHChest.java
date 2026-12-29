package paulevs.betternether.tileentities;

import net.minecraft.tileentity.TileEntityChest;

/**
 * BetterNether chest / barrel tile entity.
 * Keeps the vanilla TileEntityChest inventory and copper golem compatibility,
 * while avoiding the vanilla chest TESR (which would render a vanilla chest on top of the custom model).
 */
public class TileEntityBHChest extends TileEntityChest
{
}
