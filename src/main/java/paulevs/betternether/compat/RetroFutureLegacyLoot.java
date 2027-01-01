package paulevs.betternether.compat;

import java.util.Collection;
import java.util.List;
import java.util.Random;

import com.canoestudio.retrofuturecore.api.CoreApi;
import com.canoestudio.retrofuturecore.loot.LegacyLootTweaks;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BuildingBlocksRegister;

/**
 * Adds BN loot to 1.12.2 Forge chest/barter tables through RetroFuture's public legacy
 * loot API (CoreApi.editAllLegacyLootTables). Loaded only when RetroFuture is present.
 */
final class RetroFutureLegacyLoot
{
	private static final String[] RUINED_PORTAL_TABLES = new String[] {
			"retrofuturecore:chests/ruined_portal",
			"minecraft:chests/ruined_portal"
	};
	private static final String[] NETHER_BRIDGE_TABLES = new String[] { "minecraft:chests/nether_bridge" };
	private static final String[] BASTION_TABLES = new String[] {
			"retrofuturecore:chests/bastion_bridge",
			"retrofuturecore:chests/bastion_hoglin_stable",
			"retrofuturecore:chests/bastion_treasure",
			"minecraft:chests/bastion_bridge",
			"minecraft:chests/bastion_hoglin_stable",
			"minecraft:chests/bastion_treasure"
	};
	private static final String[] BASTION_OTHER_TABLES = new String[] {
			"retrofuturecore:chests/bastion_other",
			"minecraft:chests/bastion_other"
	};
	private static final String[] BARTER_TABLES = new String[] {
			"retrofuturecore:gameplay/piglin_bartering",
			"minecraft:gameplay/piglin_bartering"
	};
	private static final LootCondition[] NO_CONDITIONS = new LootCondition[0];

	private RetroFutureLegacyLoot() {}

	static void register()
	{
		CoreApi.editAllLegacyLootTables(table -> {
			String name = table.id;
			if (matches(RUINED_PORTAL_TABLES, name) || matches(NETHER_BRIDGE_TABLES, name))
			{
				addRuinedPortalPools(table, name);
			}
			else if (matches(BASTION_TABLES, name))
			{
				addBastionPools(table, name, false);
			}
			else if (matches(BASTION_OTHER_TABLES, name))
			{
				addBastionPools(table, name, true);
			}
			else if (matches(BARTER_TABLES, name))
			{
				addBarterEntry(table);
			}
		});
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

	private static void addRuinedPortalPools(LegacyLootTweaks.Table table, String tableId)
	{
		String suffix = tableId.replace(':', '_').replace('/', '_');
		addObsidianPool(table, "bn_obsidian_" + suffix, 1, 2, 9);
		addTemplatePool(table, "bn_template_" + suffix, 1, 9);
	}

	private static void addBastionPools(LegacyLootTweaks.Table table, String tableId, boolean other)
	{
		String suffix = tableId.replace(':', '_').replace('/', '_');
		String poolName = "bn_bastion_pool_" + suffix;
		if (table.pool(poolName) != null)
		{
			return;
		}
		LegacyLootTweaks.Pool pool = table.addPool(poolName, 1.0F, 2.0F, 0.0F, 0.0F);
		pool.entries().add(new StackEntry(other ? 4 : 1, other ? 6 : 1, BuildingBlocksRegister.BLUE_OBSIDIAN, other ? 10 : 0, "bn_bastion_blue"));
		pool.entries().add(new StackEntry(other ? 1 : 3, other ? 5 : 8, BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN, 5, "bn_bastion_blue_crying"));
		pool.entries().add(new StackEntry(1, other ? 2 : 4, BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN, 1, "bn_bastion_blue_weeping"));
		pool.entries().add(new StackEntry(1, other ? 2 : 4, BuildingBlocksRegister.WEEPING_OBSIDIAN, 1, "bn_bastion_weeping"));
		pool.entries().add(new LootEntryEmpty(50, 0, NO_CONDITIONS, "bn_bastion_empty"));
		addTemplatePool(table, "bn_template_" + suffix, 1, other ? 9 : 99);
	}

	private static void addObsidianPool(LegacyLootTweaks.Table table, String poolName, int minCount, int maxCount, int emptyWeight)
	{
		if (table.pool(poolName) != null)
		{
			return;
		}
		LegacyLootTweaks.Pool pool = table.addPool(poolName, 0.0F, 4.0F, 0.0F, 0.0F);
		pool.entries().add(new StackEntry(minCount, maxCount, BuildingBlocksRegister.BLUE_OBSIDIAN, 1, poolName + "_blue"));
		pool.entries().add(new LootEntryEmpty(emptyWeight, 0, NO_CONDITIONS, poolName + "_empty"));
	}

	private static void addTemplatePool(LegacyLootTweaks.Table table, String poolName, int weight, int emptyWeight)
	{
		if (table.pool(poolName) != null)
		{
			return;
		}
		Item template = ForgeRegistries.ITEMS.getValue(new ResourceLocation("betternether", "bowl_upgrade_smithing_template"));
		if (template == null)
		{
			return;
		}
		LegacyLootTweaks.Pool pool = table.addPool(poolName, 1.0F, 1.0F, 0.0F, 0.0F);
		pool.entries().add(new ItemEntry(template, weight, "bn_template_item_" + poolName));
		pool.entries().add(new LootEntryEmpty(emptyWeight, 0, NO_CONDITIONS, "bn_template_empty_" + poolName));
	}

	private static void addBarterEntry(LegacyLootTweaks.Table table)
	{
		String[] names = new String[] { "barter", "bartering", "pool0", "main" };
		LegacyLootTweaks.Pool pool = null;
		for (String name : names)
		{
			pool = table.pool(name);
			if (pool != null)
			{
				break;
			}
		}
		if (pool == null)
		{
			List<String> poolNames = table.poolNames();
			if (!poolNames.isEmpty())
			{
				pool = table.pool(poolNames.get(0));
			}
		}
		if (pool == null || pool.hasEntryName("bn_barter_addition"))
		{
			return;
		}
		try
		{
			pool.entries().add(new BarterEntry());
		}
		catch (RuntimeException ignored)
		{
		}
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
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, count);
	}

	private static ItemStack itemStack(String id, int count)
	{
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, count);
	}
}
