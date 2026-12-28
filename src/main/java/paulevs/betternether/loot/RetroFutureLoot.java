package paulevs.betternether.loot;

import java.util.List;
import java.util.Random;

import com.canoestudio.retrofuturecore.loot.LootModifier;
import com.canoestudio.retrofuturecore.loot.LootModifierContext;
import com.canoestudio.retrofuturecore.loot.LootModifiers;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import paulevs.betternether.blocks.BuildingBlocksRegister;

/**
 * 高版本 NetherLootAdditionProvider 的 RetroFuture 战利品系统移植。
 *
 * <p>RetroFuture 的 ruined_portal / bastion / piglin_bartering 表已经存在于
 * retrofuturenetherupdate 命名空间；这里用 RetroFuture 的 LootModifiers 精确追加
 * 高版本的蓝黑曜石、下界碗模板与音乐唱片，不再需要 1.12.2 手动 addPool。</p>
 */
public final class RetroFutureLoot
{
	private static final String[] RUINED_PORTAL_TABLES = new String[] {
			"retrofuturenetherupdate:chests/ruined_portal",
			"minecraft:chests/ruined_portal"
	};
	private static final String[] NETHER_BRIDGE_TABLES = new String[] {
			"minecraft:chests/nether_bridge"
	};
	private static final String[] BASTION_TABLES = new String[] {
			"retrofuturenetherupdate:chests/bastion_bridge",
			"retrofuturenetherupdate:chests/bastion_hoglin_stable",
			"retrofuturenetherupdate:chests/bastion_treasure",
			"minecraft:chests/bastion_bridge",
			"minecraft:chests/bastion_hoglin_stable",
			"minecraft:chests/bastion_treasure"
	};
	private static final String[] BASTION_OTHER_TABLES = new String[] {
			"retrofuturenetherupdate:chests/bastion_other",
			"minecraft:chests/bastion_other"
	};
	private static final String[] BARTER_TABLES = new String[] {
			"retrofuturenetherupdate:gameplay/piglin_bartering",
			"minecraft:gameplay/piglin_bartering"
	};

	private RetroFutureLoot() {}

	public static void register()
	{
		for (String table : RUINED_PORTAL_TABLES)
		{
			register(table, "ruined_portal", (list, ctx) -> addRuinedPortal(ctx, list));
		}
		for (String table : NETHER_BRIDGE_TABLES)
		{
			register(table, "nether_bridge", (list, ctx) -> addNetherBridge(ctx, list));
		}
		for (String table : BASTION_TABLES)
		{
			register(table, "bastion_treasure", (list, ctx) -> addBastion(ctx, list, false));
		}
		for (String table : BASTION_OTHER_TABLES)
		{
			register(table, "bastion_other", (list, ctx) -> addBastion(ctx, list, true));
		}
		for (String table : BARTER_TABLES)
		{
			register(table, "piglin_bartering", RetroFutureLoot::addBartering);
		}
	}

	private static void register(String table, String name, LootModifier modifier)
	{
		ResourceLocation tableId = new ResourceLocation(table);
		ResourceLocation id = new ResourceLocation("betternether", "retrofuture_loot/" + name + "/" + table.replace(':', '_').replace('/', '_'));
		LootModifiers.register(id, tableId, modifier);
	}

	private static List<ItemStack> addRuinedPortal(LootModifierContext ctx, List<ItemStack> list)
	{
		addObsidianPool(ctx, list, 1, 2, 9);
		addTemplatePool(ctx, list, 1, 9);
		return list;
	}

	private static List<ItemStack> addNetherBridge(LootModifierContext ctx, List<ItemStack> list)
	{
		addObsidianPool(ctx, list, 1, 2, 9);
		addTemplatePool(ctx, list, 1, 9);
		return list;
	}

	private static List<ItemStack> addBastion(LootModifierContext ctx, List<ItemStack> list, boolean other)
	{
		Random random = ctx.random();
		int rolls = 1 + random.nextInt(2);
		for (int i = 0; i < rolls; i++)
		{
			if (other)
			{
				// 高版本 bastion_other: blue_obsidian 10, blue_crying 5, blue_weeping 1, weeping 1, empty 50
				int r = random.nextInt(67);
				if (r < 10)
				{
					addStack(list, BuildingBlocksRegister.BLUE_OBSIDIAN, 4 + random.nextInt(3));
				}
				else if (r < 15)
				{
					addStack(list, BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN, 1 + random.nextInt(5));
				}
				else if (r < 16)
				{
					addStack(list, BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN, 1 + random.nextInt(2));
				}
				else if (r < 17)
				{
					addStack(list, BuildingBlocksRegister.WEEPING_OBSIDIAN, 1 + random.nextInt(2));
				}
			}
			else
			{
				// 高版本 bastion_bridge / hoglin_stable / treasure:
				// blue_crying 5 (3-8), blue_weeping 1 (1-4), weeping 1 (1-4), empty 50
				int r = random.nextInt(57);
				if (r < 5)
				{
					addStack(list, BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN, 3 + random.nextInt(6));
				}
				else if (r < 6)
				{
					addStack(list, BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN, 1 + random.nextInt(4));
				}
				else if (r < 7)
				{
					addStack(list, BuildingBlocksRegister.WEEPING_OBSIDIAN, 1 + random.nextInt(4));
				}
			}
		}
		addTemplatePool(ctx, list, other ? 1 : 1, other ? 9 : 99);
		return list;
	}

	private static List<ItemStack> addBartering(List<ItemStack> list, LootModifierContext ctx)
	{
		Random random = ctx.random();
		// RetroFuture 的 piglin_bartering 总权重为 459；高版本追加权重共 129。
		// 单池单次抽取：按权重决定是否替换原抽取结果。
		int addedWeight = 40 + 40 + 20 + 20 + 3 + 3 + 3;
		int r = random.nextInt(459 + addedWeight);
		if (r < 459)
		{
			return list;
		}
		r -= 459;
		ItemStack stack = ItemStack.EMPTY;
		if (r < 40)
		{
			stack = new ItemStack(Item.getItemFromBlock(BuildingBlocksRegister.BLUE_OBSIDIAN), 1);
		}
		else if ((r -= 40) < 40)
		{
			stack = new ItemStack(Item.getItemFromBlock(BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN), 1 + random.nextInt(3));
		}
		else if ((r -= 40) < 20)
		{
			stack = new ItemStack(Item.getItemFromBlock(BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN), 1 + random.nextInt(2));
		}
		else if ((r -= 20) < 20)
		{
			stack = new ItemStack(Item.getItemFromBlock(BuildingBlocksRegister.WEEPING_OBSIDIAN), 1 + random.nextInt(2));
		}
		else if ((r -= 20) < 3)
		{
			stack = itemStack("betternether:music_disc_gloom_woods", 1);
		}
		else if ((r -= 3) < 3)
		{
			stack = itemStack("betternether:music_disc_gloom_wisps", 1);
		}
		else
		{
			stack = itemStack("betternether:music_disc_gloomsculk", 1);
		}
		if (!stack.isEmpty())
		{
			list.clear();
			list.add(stack);
		}
		return list;
	}

	private static void addObsidianPool(LootModifierContext ctx, List<ItemStack> list, int minCount, int maxCount, int emptyWeight)
	{
		Random random = ctx.random();
		int rolls = random.nextInt(5);
		for (int i = 0; i < rolls; i++)
		{
			if (random.nextInt(1 + emptyWeight) < 1)
			{
				addStack(list, BuildingBlocksRegister.BLUE_OBSIDIAN, minCount + random.nextInt(maxCount - minCount + 1));
			}
		}
	}

	private static void addTemplatePool(LootModifierContext ctx, List<ItemStack> list, int weight, int emptyWeight)
	{
		if (ctx.random().nextInt(weight + emptyWeight) < weight)
		{
			Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", "bowl_upgrade_smithing_template"));
			if (item != null)
			{
				list.add(new ItemStack(item, 1));
			}
		}
	}

	private static void addStack(List<ItemStack> list, Block block, int count)
	{
		if (block != null && block != Blocks.AIR && count > 0)
		{
			list.add(new ItemStack(Item.getItemFromBlock(block), count));
		}
	}

	private static ItemStack itemStack(String id, int count)
	{
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return item == null ? ItemStack.EMPTY : new ItemStack(item, count);
	}
}
