package paulevs.betternether.loot;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;
import java.util.Random;

import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import paulevs.betternether.blocks.BuildingBlocksRegister;

/**
 * 高版本 NetherLootAdditionProvider 的通用战利品追加实现。
 * 不再依赖 RetroFuture 的 LootModifiers，RetroFuture 与 FFD 二选一均可工作。
 */
public final class RetroFutureLoot
{
	private static final String[] RUINED_PORTAL_TABLES = new String[] {
			"retrofuturenetherupdate:chests/ruined_portal",
			"farmers_future_delight:chests/ruined_portal",
			"minecraft:chests/ruined_portal"
	};
	private static final String[] NETHER_BRIDGE_TABLES = new String[] {
			"minecraft:chests/nether_bridge"
	};
	private static final String[] BASTION_TABLES = new String[] {
			"retrofuturenetherupdate:chests/bastion_bridge",
			"retrofuturenetherupdate:chests/bastion_hoglin_stable",
			"retrofuturenetherupdate:chests/bastion_treasure",
			"farmers_future_delight:chests/bastion_bridge",
			"farmers_future_delight:chests/bastion_hoglin_stable",
			"farmers_future_delight:chests/bastion_treasure",
			"minecraft:chests/bastion_bridge",
			"minecraft:chests/bastion_hoglin_stable",
			"minecraft:chests/bastion_treasure"
	};
	private static final String[] BASTION_OTHER_TABLES = new String[] {
			"retrofuturenetherupdate:chests/bastion_other",
			"farmers_future_delight:chests/bastion_other",
			"minecraft:chests/bastion_other"
	};
	private static final String[] BARTER_TABLES = new String[] {
			"retrofuturenetherupdate:gameplay/piglin_bartering",
			"farmers_future_delight:gameplay/piglin_bartering",
			"minecraft:gameplay/piglin_bartering"
	};

	private static final LootCondition[] NO_CONDITIONS = new LootCondition[0];

	private static boolean registered;

	private RetroFutureLoot() {}

	public static void register()
	{
		if (registered)
		{
			return;
		}
		registered = true;
		MinecraftForge.EVENT_BUS.register(new RetroFutureLoot());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLootTableLoad(LootTableLoadEvent event)
	{
		if (event == null || event.getTable() == null || event.getName() == null)
		{
			return;
		}
		String name = event.getName().toString();
		try
		{
			if (matches(RUINED_PORTAL_TABLES, name) || matches(NETHER_BRIDGE_TABLES, name))
			{
				addRuinedPortalPools(event.getTable(), name);
			}
			else if (matches(BASTION_TABLES, name))
			{
				addBastionPools(event.getTable(), name, false);
			}
			else if (matches(BASTION_OTHER_TABLES, name))
			{
				addBastionPools(event.getTable(), name, true);
			}
			else if (matches(BARTER_TABLES, name))
			{
				addBarterEntry(event.getTable());
			}
		}
		catch (RuntimeException ignored)
		{
			// 战利品表已冻结或结构不符合预期时不影响正常加载。
		}
	}

	private static boolean matches(String[] names, String id)
	{
		for (String name : names)
		{
			if (name.equals(id))
			{
				return true;
			}
		}
		return false;
	}

	private static void addRuinedPortalPools(LootTable table, String tableId)
	{
		String suffix = tableId.replace(':', '_').replace('/', '_');
		addObsidianPool(table, "bn_obsidian_" + suffix, 1, 2, 9);
		addTemplatePool(table, "bn_template_" + suffix, 1, 9);
	}

	private static void addBastionPools(LootTable table, String tableId, boolean other)
	{
		String suffix = tableId.replace(':', '_').replace('/', '_');
		if (table.getPool("bn_bastion_pool_" + suffix) != null)
		{
			return;
		}
		LootPool pool = new LootPool(new LootEntry[] {
				new StackEntry(other ? 4 : 1, other ? 6 : 1, BuildingBlocksRegister.BLUE_OBSIDIAN, other ? 10 : 0, "bn_bastion_blue"),
				new StackEntry(other ? 1 : 3, other ? 5 : 8, BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN, 5, "bn_bastion_blue_crying"),
				new StackEntry(1, other ? 2 : 4, BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN, 1, "bn_bastion_blue_weeping"),
				new StackEntry(1, other ? 2 : 4, BuildingBlocksRegister.WEEPING_OBSIDIAN, 1, "bn_bastion_weeping"),
				new LootEntryEmpty(50, 0, NO_CONDITIONS, "bn_bastion_empty")
		}, NO_CONDITIONS, new RandomValueRange(1.0F, 2.0F), new RandomValueRange(0.0F, 0.0F), "bn_bastion_pool_" + suffix);
		table.addPool(pool);
		addTemplatePool(table, "bn_template_" + suffix, 1, other ? 9 : 99);
	}

	private static void addObsidianPool(LootTable table, String poolName, int minCount, int maxCount, int emptyWeight)
	{
		if (table.getPool(poolName) != null)
		{
			return;
		}
		LootPool pool = new LootPool(new LootEntry[] {
				new StackEntry(minCount, maxCount, BuildingBlocksRegister.BLUE_OBSIDIAN, 1, poolName + "_blue"),
				new LootEntryEmpty(emptyWeight, 0, NO_CONDITIONS, poolName + "_empty")
		}, NO_CONDITIONS, new RandomValueRange(0.0F, 4.0F), new RandomValueRange(0.0F, 0.0F), poolName);
		table.addPool(pool);
	}

	private static void addTemplatePool(LootTable table, String poolName, int weight, int emptyWeight)
	{
		if (table.getPool(poolName) != null)
		{
			return;
		}
		Item template = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", "bowl_upgrade_smithing_template"));
		if (template == null)
		{
			return;
		}
		LootPool pool = new LootPool(new LootEntry[] {
				new ItemEntry(template, weight, "bn_template_item_" + poolName),
				new LootEntryEmpty(emptyWeight, 0, NO_CONDITIONS, "bn_template_empty_" + poolName)
		}, NO_CONDITIONS, new RandomValueRange(1.0F, 1.0F), new RandomValueRange(0.0F, 0.0F), poolName);
		table.addPool(pool);
	}

	private static void addBarterEntry(LootTable table)
	{
		LootPool pool = findBarterPool(table);
		if (pool == null || pool.getEntry("bn_barter_addition") != null)
		{
			return;
		}
		try
		{
			pool.addEntry(new BarterEntry());
		}
		catch (RuntimeException ignored)
		{
			// 某些表可能已被冻结或已包含同名条目，忽略即可。
		}
	}

	@SuppressWarnings("unchecked")
	private static LootPool findBarterPool(LootTable table)
	{
		String[] names = new String[] { "barter", "bartering", "pool0", "main" };
		for (String name : names)
		{
			LootPool pool = table.getPool(name);
			if (pool != null)
			{
				return pool;
			}
		}
		try
		{
			Field field = LootTable.class.getDeclaredField("pools");
			field.setAccessible(true);
			List<LootPool> pools = (List<LootPool>) field.get(table);
			if (pools != null && !pools.isEmpty())
			{
				return pools.get(0);
			}
		}
		catch (Throwable ignored)
		{
		}
		return null;
	}

	private static class ItemEntry extends LootEntry
	{
		private final Item item;

		ItemEntry(Item item, int weight, String entryName)
		{
			super(weight, 0, NO_CONDITIONS, entryName);
			this.item = item;
		}

		@Override
		public void addLoot(Collection<ItemStack> stacks, Random rand, LootContext context)
		{
			if (this.item != null)
			{
				stacks.add(new ItemStack(this.item));
			}
		}

		@Override
		protected void serialize(JsonObject json, JsonSerializationContext context)
		{
		}
	}

	private static class StackEntry extends LootEntry
	{
		private final int minCount;
		private final int maxCount;
		private final Block block;

		StackEntry(int minCount, int maxCount, Block block, int weight, String entryName)
		{
			super(weight, 0, NO_CONDITIONS, entryName);
			this.minCount = minCount;
			this.maxCount = Math.max(minCount, maxCount);
			this.block = block;
		}

		@Override
		public void addLoot(Collection<ItemStack> stacks, Random rand, LootContext context)
		{
			if (this.block == null || this.block == Blocks.AIR)
			{
				return;
			}
			Item item = Item.getItemFromBlock(this.block);
			if (item == null)
			{
				return;
			}
			int count = this.minCount + rand.nextInt(this.maxCount - this.minCount + 1);
			if (count > 0)
			{
				stacks.add(new ItemStack(item, count));
			}
		}

		@Override
		protected void serialize(JsonObject json, JsonSerializationContext context)
		{
		}
	}

	private static class BarterEntry extends LootEntry
	{
		BarterEntry()
		{
			super(129, 0, NO_CONDITIONS, "bn_barter_addition");
		}

		@Override
		public void addLoot(Collection<ItemStack> stacks, Random rand, LootContext context)
		{
			int r = rand.nextInt(129);
			ItemStack stack = ItemStack.EMPTY;
			if (r < 40)
			{
				stack = blockStack(BuildingBlocksRegister.BLUE_OBSIDIAN, 1);
			}
			else if ((r -= 40) < 40)
			{
				stack = blockStack(BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN, 1 + rand.nextInt(3));
			}
			else if ((r -= 40) < 20)
			{
				stack = blockStack(BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN, 1 + rand.nextInt(2));
			}
			else if ((r -= 20) < 20)
			{
				stack = blockStack(BuildingBlocksRegister.WEEPING_OBSIDIAN, 1 + rand.nextInt(2));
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
				stacks.add(stack);
			}
		}

		@Override
		protected void serialize(JsonObject json, JsonSerializationContext context)
		{
		}
	}

	private static ItemStack blockStack(Block block, int count)
	{
		if (block == null || block == Blocks.AIR)
		{
			return ItemStack.EMPTY;
		}
		Item item = Item.getItemFromBlock(block);
		return item == null || item == net.minecraft.init.Items.AIR ? ItemStack.EMPTY : new ItemStack(item, count);
	}

	private static ItemStack itemStack(String id, int count)
	{
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return item == null ? ItemStack.EMPTY : new ItemStack(item, count);
	}
}
