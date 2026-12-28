package paulevs.betternether.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import paulevs.betternether.world.BNWorldGenerator;
import paulevs.betternether.world.TreeGenerator;

/**
 * 1.12.2 port of the high-version /bn command family.
 * Subcommands: place, test_place, place_all, place_matching, find_surface, tpnext.
 */
public class CommandBN extends CommandBase
{
	private static final List<String> SUBCOMMANDS = Arrays.asList(
			"place", "test_place", "place_all", "place_matching", "find_surface", "tpnext");

	@Override
	public String getName()
	{
		return "bn";
	}

	@Override
	public String getUsage(ICommandSender sender)
	{
		return "/bn <place|test_place|place_all|place_matching|find_surface|tpnext> ...";
	}

	@Override
	public int getRequiredPermissionLevel()
	{
		return 2;
	}

	@Override
	public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException
	{
		if (args.length == 0)
		{
			throw new CommandException(this.getUsage(sender));
		}
		String sub = args[0].toLowerCase();
		World world = sender.getEntityWorld();
		BlockPos origin = sender.getPosition();

		if (sub.equals("place") || sub.equals("test_place"))
		{
			if (args.length < 2)
			{
				throw new CommandException("Usage: /bn " + sub + " <structure>");
			}
			String name = args[1];
			if (name.equals("structure") && args.length >= 3)
			{
				name = args[2];
			}
			boolean placed = TreeGenerator.placeNBT(world, origin, world.rand, name);
			sender.sendMessage(new TextComponentString(placed ? "Placed structure: " + name : "Structure not found: " + name));
			return;
		}

		if (sub.equals("place_matching") || sub.equals("place_all"))
		{
			if (args.length < 2)
			{
				throw new CommandException("Usage: /bn " + sub + " <prefix>");
			}
			String prefix = args[1];
			String[] names = new String[] {
					"altar", "altar_01", "altar_02", "altar_03", "altar_04", "altar_05", "altar_06",
					"garden_01", "garden_02", "pillar_01", "pillar_02", "pillar_03", "portal_01", "portal_02",
					"respawn_point_01", "ghast_hive", "jungle_bones_1", "jungle_bones_2", "jungle_temple_2",
					"ruined_temple", "tree_wart_fallen_log", "tree_crimson_glow_tree_01", "tree_crimson_pine_01",
					"tree_red_mushroom_01", "tree_brown_mushroom_01", "tree_warped_tree_01"
			};
			int placedCount = 0;
			int offset = 0;
			for (String name : names)
			{
				if (sub.equals("place_matching") && !name.startsWith(prefix))
				{
					continue;
				}
				BlockPos target = origin.add((offset % 5) * 8, 0, (offset / 5) * 8);
				if (TreeGenerator.placeNBT(world, target, world.rand, name))
				{
					placedCount++;
					if (sub.equals("place_matching"))
					{
						break;
					}
				}
				offset++;
			}
			sender.sendMessage(new TextComponentString("Placed " + placedCount + " structure(s)"));
			return;
		}

		if (sub.equals("find_surface"))
		{
			BlockPos surface = findSurface(world, origin);
			sender.sendMessage(new TextComponentString(surface.getX() + " " + surface.getY() + " " + surface.getZ()));
			if (sender instanceof EntityPlayerMP)
			{
				((EntityPlayerMP) sender).setPositionAndUpdate(surface.getX() + 0.5D, surface.getY() + 1.0D, surface.getZ() + 0.5D);
			}
			return;
		}

		if (sub.equals("tpnext"))
		{
			if (!(sender instanceof EntityPlayerMP))
			{
				throw new CommandException("This command must be run by a player");
			}
			int cx = (origin.getX() >> 4) + 64;
			int cz = origin.getZ() >> 4;
			BlockPos city = BNWorldGenerator.getNearestCity(world, cx, cz);
			if (city == null)
			{
				throw new CommandException("No city found");
			}
			int x = (city.getX() << 4) + 8;
			int z = (city.getZ() << 4) + 8;
			((EntityPlayerMP) sender).setPositionAndUpdate(x, 40.0D, z);
			sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Teleported to next city: " + x + " 40 " + z));
			return;
		}

		throw new CommandException(this.getUsage(sender));
	}

	private BlockPos findSurface(World world, BlockPos origin)
	{
		for (int y = Math.min(125, origin.getY() + 32); y > 2; y--)
		{
			BlockPos p = new BlockPos(origin.getX(), y, origin.getZ());
			if (world.isAirBlock(p) && world.isAirBlock(p.up()) && !world.isAirBlock(p.down()))
			{
				return p;
			}
		}
		return origin;
	}

	@Override
	public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos targetPos)
	{
		List<String> list = new ArrayList<String>();
		if (args.length == 1)
		{
			for (String s : SUBCOMMANDS)
			{
				if (s.startsWith(args[0].toLowerCase()))
				{
					list.add(s);
				}
			}
		}
		else if (args.length == 2 && (args[0].equals("place") || args[0].equals("test_place")))
		{
			list.add("structure");
		}
		return list;
	}
}
