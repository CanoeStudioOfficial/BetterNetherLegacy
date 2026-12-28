package paulevs.betternether.loot;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryEmpty;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.LootTable;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import paulevs.betternether.blocks.BuildingBlocksRegister;

/**
 * Registers 1.12.2 entity loot tables matching BetterNether 26.3 entity drops.
 */
public final class BNLootTables
{
	public static final ResourceLocation FIREFLY = LootTableList.register(new ResourceLocation("betternether", "entities/firefly"));
	public static final ResourceLocation FLYING_PIG = LootTableList.register(new ResourceLocation("betternether", "entities/flying_pig"));
	public static final ResourceLocation JUNGLE_SKELETON = LootTableList.register(new ResourceLocation("betternether", "entities/jungle_skeleton"));
	public static final ResourceLocation NAGA = LootTableList.register(new ResourceLocation("betternether", "entities/naga"));
	public static final ResourceLocation SKULL = LootTableList.register(new ResourceLocation("betternether", "entities/skull"));

	private BNLootTables() {}

	public static void register()
	{
		MinecraftForge.EVENT_BUS.register(BNLootTables.class);
	}

	/**
	 * 高版本 NetherLootAdditionProvider：向原版下界要塞箱子注入蓝黑曜石池。
	 * 1.12.2 没有 ruined_portal / bastion / piglin bartering，对应 1.16+ 表无法注入。
	 */
	@SubscribeEvent
	public static void onLootTableLoad(LootTableLoadEvent event)
	{
		if (!"minecraft:chests/nether_bridge".equals(event.getName().toString()))
		{
			return;
		}
		LootEntry[] entries = new LootEntry[] {
				new LootEntryItem(Item.getItemFromBlock(BuildingBlocksRegister.BLUE_OBSIDIAN), 1, 0,
						new LootFunction[] { new SetCount(new LootCondition[0], new RandomValueRange(1, 2)) },
						new LootCondition[0], "betternether_blue_obsidian"),
				new LootEntryEmpty(9, 0, new LootCondition[0], "betternether_empty")
		};
		LootPool pool = new LootPool(entries, new LootCondition[0],
				new RandomValueRange(0, 4), new RandomValueRange(0), "betternether_blue_obsidian_pool");
		event.getTable().addPool(pool);

		// 高版本同一注入还包含下界碗升级模板池（1.12.2 对应 betternether:bowl_upgrade_smithing_template）
		Item bowlTemplate = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(
				new ResourceLocation("betternether", "bowl_upgrade_smithing_template"));
		if (bowlTemplate != null)
		{
			LootEntry[] templateEntries = new LootEntry[] {
					new LootEntryItem(bowlTemplate, 1, 0, new LootFunction[0], new LootCondition[0],
							"betternether_bowl_upgrade_smithing_template"),
					new LootEntryEmpty(9, 0, new LootCondition[0], "betternether_template_empty")
			};
			LootPool templatePool = new LootPool(templateEntries, new LootCondition[0],
					new RandomValueRange(1), new RandomValueRange(0), "betternether_bowl_template_pool");
			event.getTable().addPool(templatePool);
		}
	}

	/**
	 * 1.12.2 实体掉落表入口：通过 dropLoot 调用原版 LootTableManager 生成掉落。
	 */
	public static void drop(EntityLivingBase entity, ResourceLocation tableId, int lootingModifier, DamageSource source)
	{
		if (entity.world == null || entity.world.isRemote || !(entity.world instanceof WorldServer))
		{
			return;
		}
		if (!entity.world.getGameRules().getBoolean("doMobLoot"))
		{
			return;
		}
		LootTable table = entity.world.getLootTableManager().getLootTableFromLocation(tableId);
		if (table == null || table == LootTable.EMPTY_LOOT_TABLE)
		{
			return;
		}
		LootContext.Builder builder = new LootContext.Builder((WorldServer) entity.world)
				.withLootedEntity(entity)
				.withDamageSource(source)
				.withLuck(lootingModifier * 0.1F);
		if (source != null && source.getTrueSource() instanceof EntityPlayer)
		{
			builder.withPlayer((EntityPlayer) source.getTrueSource());
		}
		LootContext context = builder.build();
		List<ItemStack> drops = table.generateLootForPools(entity.world.rand, context);
		for (ItemStack stack : drops)
		{
			if (stack != null && !stack.isEmpty())
			{
				entity.entityDropItem(stack, 0.0F);
			}
		}
	}
}
