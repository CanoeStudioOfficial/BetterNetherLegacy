package paulevs.betternether.structures;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlockFallback;

/**
 * 读取 26.3 结构模板前转换调色板：
 * 高版本方块名 -> 当前环境已注册方块（优先 RetroFuture 回填，其次 1.12.2/本模组等价方块），
 * 并同时修正 1.13+ 方块属性与方块实体 NBT（刷怪笼、物品数量）。
 */
public final class StructurePalette
{
	private static final Set<String> REPORTED = new HashSet<String>();

	private StructurePalette() {}

	public static void convert(NBTTagCompound template)
	{
		if (template == null)
		{
			return;
		}
		NBTTagList palette = template.getTagList("palette", 10);
		if (palette.tagCount() == 0)
		{
			return;
		}
		String[] resolved = new String[palette.tagCount()];
		for (int i = 0; i < palette.tagCount(); i++)
		{
			NBTTagCompound entry = palette.getCompoundTagAt(i);
			String original = entry.getString("Name");
			String target = BlockFallback.resolve(original);
			if (target == null)
			{
				target = "minecraft:air";
				if (!REPORTED.contains(original))
				{
					REPORTED.add(original);
					System.out.println("[BetterNether] Structure palette: no block available for "
							+ original + ", using air");
				}
			}
			resolved[i] = target;
			entry.setString("Name", target);
			fixProperties(original, target, entry);
		}
		convertBlockEntities(template, resolved);
		convertEntities(template);
	}

	private static void fixProperties(String original, String target, NBTTagCompound entry)
	{
		if ("betternether:potted_plant_1".equals(original))
		{
			// 26.3 的 potted_plant_1 使用数字 plant 索引，1.12 分支的枚举名不同，直接使用默认盆栽
			if (entry.hasKey("Properties", 10))
			{
				entry.removeTag("Properties");
			}
			return;
		}
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(target));
		if (block == null || block == Blocks.AIR)
		{
			if (entry.hasKey("Properties", 10))
			{
				entry.removeTag("Properties");
			}
			return;
		}
		NBTTagCompound props = entry.hasKey("Properties", 10) ? entry.getCompoundTag("Properties") : null;

		if ("minecraft:mushroom_stem".equals(original) && "minecraft:brown_mushroom_block".equals(target))
		{
			if (props == null)
			{
				props = new NBTTagCompound();
				entry.setTag("Properties", props);
			}
			props.setString("variant", "all_stem");
		}
		if (props == null)
		{
			return;
		}

		// 1.13+ 台阶属性 type=bottom/top -> 1.12 属性 half
		if (props.hasKey("type", 8) && block.getBlockState().getProperty("half") != null
				&& block.getBlockState().getProperty("type") == null)
		{
			String value = props.getString("type");
			if ("bottom".equals(value) || "top".equals(value))
			{
				props.setString("half", value);
			}
		}
		if ("minecraft:stone_slab".equals(target) && original.startsWith("minecraft:nether_brick"))
		{
			props.setString("variant", "nether_brick");
		}
	}

	private static void convertBlockEntities(NBTTagCompound template, String[] resolved)
	{
		NBTTagList blocks = template.getTagList("blocks", 10);
		for (int i = 0; i < blocks.tagCount(); i++)
		{
			NBTTagCompound blockTag = blocks.getCompoundTagAt(i);
			if (!blockTag.hasKey("nbt", 10))
			{
				continue;
			}
			int state = blockTag.getInteger("state");
			String blockId = state >= 0 && state < resolved.length ? resolved[state] : null;
			NBTTagCompound tile = blockTag.getCompoundTag("nbt");
			if ("minecraft:mob_spawner".equals(blockId) || tile.hasKey("SpawnData", 10) || tile.hasKey("SpawnPotentials", 9))
			{
				normalizeSpawner(tile);
			}
			if (tile.hasKey("Items", 9))
			{
				normalizeItems(tile.getTagList("Items", 10));
			}
		}
	}

	private static void normalizeSpawner(NBTTagCompound tile)
	{
		if (tile.hasKey("id", 8) && "minecraft:spawner".equals(tile.getString("id")))
		{
			tile.setString("id", "minecraft:mob_spawner");
		}
		if (tile.hasKey("SpawnData", 10))
		{
			NBTTagCompound spawnData = tile.getCompoundTag("SpawnData");
			if (spawnData.hasKey("entity", 10))
			{
				tile.setTag("SpawnData", spawnData.getCompoundTag("entity").copy());
			}
		}
		if (tile.hasKey("SpawnPotentials", 9))
		{
			NBTTagList potentials = tile.getTagList("SpawnPotentials", 10);
			NBTTagList converted = new NBTTagList();
			for (int i = 0; i < potentials.tagCount(); i++)
			{
				NBTTagCompound entry = potentials.getCompoundTagAt(i);
				if (entry.hasKey("Entity", 10))
				{
					converted.appendTag(entry.copy());
					continue;
				}
				NBTTagCompound data = entry.hasKey("data", 10) ? entry.getCompoundTag("data") : entry;
				NBTTagCompound entity = data.hasKey("entity", 10) ? data.getCompoundTag("entity") : data;
				if (!entity.hasKey("id", 8))
				{
					continue;
				}
				int weight = entry.hasKey("weight") ? entry.getInteger("weight")
						: (entry.hasKey("Weight") ? entry.getInteger("Weight") : 1);
				NBTTagCompound out = new NBTTagCompound();
				out.setInteger("Weight", Math.max(1, weight));
				out.setTag("Entity", entity.copy());
				converted.appendTag(out);
			}
			if (converted.tagCount() > 0)
			{
				tile.setTag("SpawnPotentials", converted);
			}
		}
	}

	private static void normalizeItems(NBTTagList items)
	{
		for (int i = 0; i < items.tagCount(); i++)
		{
			normalizeItemStack(items.getCompoundTagAt(i));
		}
	}

	private static void normalizeItemStack(NBTTagCompound stack)
	{
		if (!stack.hasKey("Count", 1) && stack.hasKey("count"))
		{
			int count = stack.getInteger("count");
			if (count <= 0)
			{
				count = 1;
			}
			if (count > 64)
			{
				count = 64;
			}
			stack.setByte("Count", (byte) count);
		}
	}

	/**
	 * 过滤 1.12.2 不存在的实体（如 26.3 的 bclib:chair 座椅实体），
	 * 并把实体物品栏中的高版本 count 标记转换成 1.12 的 Count。
	 */
	private static void convertEntities(NBTTagCompound template)
	{
		if (!template.hasKey("entities", 9))
		{
			return;
		}
		NBTTagList entities = template.getTagList("entities", 10);
		if (entities.tagCount() == 0)
		{
			return;
		}
		NBTTagList kept = new NBTTagList();
		for (int i = 0; i < entities.tagCount(); i++)
		{
			NBTTagCompound entry = entities.getCompoundTagAt(i);
			if (!entry.hasKey("nbt", 10))
			{
				continue;
			}
			NBTTagCompound data = entry.getCompoundTag("nbt");
			String id = data.getString("id");
			if (!isEntityRegistered(id))
			{
				continue;
			}
			if (data.hasKey("Item", 10))
			{
				normalizeItemStack(data.getCompoundTag("Item"));
			}
			kept.appendTag(entry);
		}
		template.setTag("entities", kept);
	}

	private static boolean isEntityRegistered(String id)
	{
		try
		{
			return id != null && !id.isEmpty()
					&& ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id)) != null;
		}
		catch (Exception e)
		{
			return false;
		}
	}
}
