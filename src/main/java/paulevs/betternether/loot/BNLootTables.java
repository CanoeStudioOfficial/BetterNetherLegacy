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
		if (paulevs.betternether.compat.ModernCompat.hasModernProvider())
		{
			RetroFutureLoot.register();
			RetroFutureBlockLoot.register();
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
