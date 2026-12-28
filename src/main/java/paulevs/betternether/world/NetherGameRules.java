package paulevs.betternether.world;

import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 1.12.2 backport of the four high-version BetterNether gamerules.
 */
public final class NetherGameRules
{
	public static final String GLOOMWISP_DROPS_EXPERIENCE = "gloomwisp_drops_experience";
	public static final String GENERATE_BLUE_RUINED_PORTALS = "generate_blue_ruined_portals";
	public static final String GROW_LARGE_WILLOWS = "grow_large_willows";
	public static final String GROW_LARGE_ANCHOR_TREES = "grow_large_anchor_trees";

	@SubscribeEvent
	public static void onWorldLoad(WorldEvent.Load event)
	{
		register(event.getWorld());
	}

	public static void register(World world)
	{
		if (world == null || world.isRemote)
		{
			return;
		}
		GameRules rules = world.getGameRules();
		addBoolean(rules, GLOOMWISP_DROPS_EXPERIENCE, true);
		addBoolean(rules, GENERATE_BLUE_RUINED_PORTALS, true);
		addBoolean(rules, GROW_LARGE_WILLOWS, true);
		addBoolean(rules, GROW_LARGE_ANCHOR_TREES, false);
	}

	private static void addBoolean(GameRules rules, String name, boolean defaultValue)
	{
		if (!rules.hasRule(name))
		{
			rules.addGameRule(name, Boolean.toString(defaultValue), GameRules.ValueType.BOOLEAN_VALUE);
		}
	}

	public static boolean gloomwispDropsExperience(World world)
	{
		GameRules rules = world.getGameRules();
		return !rules.hasRule(GLOOMWISP_DROPS_EXPERIENCE) || rules.getBoolean(GLOOMWISP_DROPS_EXPERIENCE);
	}

	public static boolean generateBlueRuinedPortals(World world)
	{
		GameRules rules = world.getGameRules();
		return !rules.hasRule(GENERATE_BLUE_RUINED_PORTALS) || rules.getBoolean(GENERATE_BLUE_RUINED_PORTALS);
	}

	public static boolean growLargeWillows(World world)
	{
		GameRules rules = world.getGameRules();
		return !rules.hasRule(GROW_LARGE_WILLOWS) || rules.getBoolean(GROW_LARGE_WILLOWS);
	}

	public static boolean growLargeAnchorTrees(World world)
	{
		GameRules rules = world.getGameRules();
		return rules.hasRule(GROW_LARGE_ANCHOR_TREES) && rules.getBoolean(GROW_LARGE_ANCHOR_TREES);
	}
}
