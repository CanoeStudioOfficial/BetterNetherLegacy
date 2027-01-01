package paulevs.betternether.client;

import com.canoestudio.retrofuturecore.wood.client.WoodSignRenderer;
import com.canoestudio.retrofuturenetherupdate.blocks.client.BlocksClient;

import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import paulevs.betternether.compat.RetroFutureCompat;
import paulevs.betternether.tileentities.TileEntityBHRFSign;

/**
 * Client renderer binding for BN's own RetroFuture sign tile. Unified RetroFuture
 * registers the renderers for its own shelf/hanging-sign tiles itself.
 */
public final class RetroFutureClientCompat
{
	private RetroFutureClientCompat() {}

	public static void registerCore()
	{
		if (!RetroFutureCompat.hasCore())
		{
			return;
		}
		ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBHRFSign.class, new WoodSignRenderer());
	}

	public static boolean spawnTear(World world, double x, double y, double z)
	{
		if (!RetroFutureCompat.hasCore())
		{
			return false;
		}
		BlocksClient.tear(world, x, y, z);
		return true;
	}
}
