package paulevs.betternether.client;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import paulevs.betternether.compat.RetroFutureCompat;

/**
 * Optional client renderer bindings implemented through reflection so the mod
 * loads when RetroFuture (or one of its modules) is absent.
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
		try
		{
			Class<? extends TileEntity> signTe = Class.forName("paulevs.betternether.tileentities.TileEntityBHRFSign")
					.asSubclass(TileEntity.class);
			Object renderer = Class.forName("com.canoestudio.retrofuturecore.wood.client.WoodSignRenderer")
					.getDeclaredConstructor().newInstance();
			bind(signTe, renderer);
		}
		catch (Throwable ignored)
		{
		}
	}

	public static void registerModules()
	{
		if (RetroFutureCompat.hasTrailsAndTales())
		{
			try
			{
				Class<? extends TileEntity> te = Class.forName(
						"com.canoestudio.retrofuturetrailsandtales.hangingsign.TileHangingSign")
						.asSubclass(TileEntity.class);
				Object renderer = Class.forName(
						"com.canoestudio.retrofuturetrailsandtales.hangingsign.client.HangingSignRenderer")
						.getDeclaredConstructor().newInstance();
				bind(te, renderer);
			}
			catch (Throwable ignored)
			{
			}
		}
		if (RetroFutureCompat.hasTrickyTrials())
		{
			try
			{
				Class<? extends TileEntity> te = Class.forName(
						"com.canoestudio.retrofuturetrickytrials.shelf.TileEntityShelf")
						.asSubclass(TileEntity.class);
				Object renderer = Class.forName(
						"com.canoestudio.retrofuturetrickytrials.shelf.client.RenderShelf")
						.getDeclaredConstructor().newInstance();
				bind(te, renderer);
			}
			catch (Throwable ignored)
			{
			}
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void bind(Class<? extends TileEntity> teClass, Object renderer) throws Exception
	{
		if (!(renderer instanceof TileEntitySpecialRenderer))
		{
			return;
		}
		ClientRegistry.bindTileEntitySpecialRenderer((Class) teClass, (TileEntitySpecialRenderer) renderer);
	}
}
