package paulevs.betternether.world;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Loads BetterNether 26.3 data/betternether/tags/city_avoids.json and prevents
 * nether cities from generating near the listed structures (fortress / bastion).
 */
public final class CityAvoids
{
	private static final Set<String> AVOIDS = new HashSet<String>();
	private static final int AVOID_DISTANCE = 112;
	private static boolean loaded;

	private CityAvoids() {}

	private static synchronized void load()
	{
		if (loaded)
		{
			return;
		}
		loaded = true;
		InputStream stream = CityAvoids.class.getResourceAsStream("/data/betternether/tags/city_avoids.json");
		if (stream == null)
		{
			stream = CityAvoids.class.getResourceAsStream("/assets/betternether/tags/city_avoids.json");
		}
		if (stream != null)
		{
			try
			{
				JsonObject root = new JsonParser().parse(new InputStreamReader(stream, "UTF-8")).getAsJsonObject();
				JsonArray values = root.getAsJsonArray("values");
				if (values != null)
				{
					for (JsonElement element : values)
					{
						String value = element.getAsString();
						int colon = value.indexOf(':');
						if (colon >= 0)
						{
							value = value.substring(colon + 1);
						}
						AVOIDS.add(value);
					}
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				try
				{
					stream.close();
				}
				catch (Exception ignored) {}
			}
		}
		if (AVOIDS.isEmpty())
		{
			AVOIDS.add("fortress");
			AVOIDS.add("bastion_remnant");
		}
	}

	public static boolean avoids(World world, int centerX, int centerZ)
	{
		load();
		if (AVOIDS.contains("fortress"))
		{
			BlockPos nearest = world.findNearestStructure("Fortress", new BlockPos(centerX, 64, centerZ), false);
			if (nearest != null)
			{
				double dx = nearest.getX() - centerX;
				double dz = nearest.getZ() - centerZ;
				if (dx * dx + dz * dz < (double) AVOID_DISTANCE * AVOID_DISTANCE)
				{
					return true;
				}
			}
		}
		// Bastions do not exist in 1.12.2, but the tag value is still respected if another mod provides it.
		if (AVOIDS.contains("bastion_remnant"))
		{
			BlockPos nearest = world.findNearestStructure("Bastion", new BlockPos(centerX, 64, centerZ), false);
			if (nearest != null)
			{
				double dx = nearest.getX() - centerX;
				double dz = nearest.getZ() - centerZ;
				if (dx * dx + dz * dz < (double) AVOID_DISTANCE * AVOID_DISTANCE)
				{
					return true;
				}
			}
		}
		return false;
	}
}
