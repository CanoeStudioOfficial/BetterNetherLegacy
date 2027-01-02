package paulevs.betternether.loot;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.canoestudio.retrofuturecore.loot.LootTableTweaks;
import com.canoestudio.retrofuturecore.tag.Tags;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.compat.ModernCompat;

/**
 * BetterNether 26.3 方块战利品表的通用求值器。
 * 在 RetroFuture 环境下通过 CoreApi 读取数据包/CraftTweaker 修改后的现代表，并使用自有求值器结算。
 * 仍然在 HarvestDropsEvent 最高优先级替换 1.12.2 的 Java 掉落逻辑，并保留高版本爆炸掉落语义。
 */
public final class RetroFutureBlockLoot
{
	private static final Logger LOGGER = LogManager.getLogger("BetterNether");
	private static final String LOOT_DIR = "/data/betternether/loot_table/blocks/";
	private static final Map<String, JsonObject> TABLES = new ConcurrentHashMap<String, JsonObject>();

	private static final ThreadLocal<Map<BlockPos, Float>> EXPLOSION_RADII = new ThreadLocal<Map<BlockPos, Float>>()
	{
		@Override
		protected Map<BlockPos, Float> initialValue()
		{
			return new HashMap<BlockPos, Float>();
		}
	};
	private static final ThreadLocal<Float> ROLL_RADIUS = new ThreadLocal<Float>();

	private static WeakReference<World> brokenWorld = new WeakReference<World>(null);
	private static BlockPos brokenPos;
	private static NBTTagCompound brokenEntity;

	private static boolean registered;
	private static volatile int cachedTagGeneration = Integer.MIN_VALUE;
	private static volatile int cachedLootChanges = Integer.MIN_VALUE;

	private RetroFutureBlockLoot() {}

	public static void register()
	{
		if (registered)
		{
			return;
		}
		registered = true;
		MinecraftForge.EVENT_BUS.register(new RetroFutureBlockLoot());
	}

	public static void clearCache()
	{
		TABLES.clear();
		cachedTagGeneration = Integer.MIN_VALUE;
		cachedLootChanges = Integer.MIN_VALUE;
	}

	private static void refreshTableCache()
	{
		int tagGeneration = Tags.generation();
		int lootChanges = LootTableTweaks.changes();
		if (tagGeneration != cachedTagGeneration || lootChanges != cachedLootChanges)
		{
			TABLES.clear();
			cachedTagGeneration = tagGeneration;
			cachedLootChanges = lootChanges;
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLootTableLoad(LootTableLoadEvent event)
	{
		clearCache();
	}

	@SubscribeEvent
	public void onServerAboutToStart(FMLServerAboutToStartEvent event)
	{
		clearCache();
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onHarvestDrops(BlockEvent.HarvestDropsEvent event)
	{
		World world = event.getWorld();
		if (world == null || world.isRemote || !(world instanceof WorldServer) || event.getState() == null)
		{
			return;
		}
		JsonObject table = resolveTable(event.getState());
		if (table == null)
		{
			return;
		}

		ItemStack tool = event.getHarvester() == null ? ItemStack.EMPTY : event.getHarvester().getHeldItemMainhand();
		EvalContext ctx = new EvalContext(world.rand, event.getState(), event.getPos(), tool,
				blockEntity(world, event.getPos()), EXPLOSION_RADII.get().get(event.getPos()));

		Float radius = ctx.explosionRadius;
		if (radius != null)
		{
			ROLL_RADIUS.set(radius);
		}
		else
		{
			ROLL_RADIUS.remove();
		}

		List<ItemStack> drops;
		try
		{
			drops = evalTable(table, ctx);
		}
		catch (RuntimeException e)
		{
			LOGGER.error("Failed to roll BetterNether block loot for " + event.getState().getBlock().getRegistryName(), e);
			return;
		}
		finally
		{
			ROLL_RADIUS.remove();
		}

		event.getDrops().clear();
		for (ItemStack stack : drops)
		{
			if (stack == null || stack.isEmpty())
			{
				continue;
			}
			while (stack.getCount() > stack.getMaxStackSize())
			{
				event.getDrops().add(stack.splitStack(stack.getMaxStackSize()));
			}
			if (!stack.isEmpty())
			{
				event.getDrops().add(stack);
			}
		}
		event.setDropChance(1.0F);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onExplosionDetonate(ExplosionEvent.Detonate event)
	{
		if (!(event.getWorld() instanceof WorldServer))
		{
			return;
		}
		float radius = explosionRadius(event.getExplosion());
		if (radius <= 0.0F)
		{
			return;
		}
		Map<BlockPos, Float> radii = EXPLOSION_RADII.get();
		radii.clear();
		for (BlockPos pos : event.getAffectedBlocks())
		{
			radii.put(pos.toImmutable(), radius);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onBreak(BlockEvent.BreakEvent event)
	{
		if (event.isCanceled() || !(event.getWorld() instanceof WorldServer))
		{
			return;
		}
		TileEntity te = event.getWorld().getTileEntity(event.getPos());
		brokenWorld = new WeakReference<World>(event.getWorld());
		brokenPos = event.getPos().toImmutable();
		brokenEntity = te == null ? null : te.writeToNBT(new NBTTagCompound());
	}

	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event)
	{
		if (event.phase == TickEvent.Phase.END)
		{
			EXPLOSION_RADII.get().clear();
			brokenWorld.clear();
			brokenPos = null;
			brokenEntity = null;
		}
	}

	@Nullable
	private static JsonObject resolveTable(IBlockState state)
	{
		ResourceLocation id = state.getBlock().getRegistryName();
		if (id == null || !"betternether".equals(id.getNamespace()))
		{
			return null;
		}
		String path = id.getPath();
		String tableName = null;
		if ("block_eyeball".equals(path))
		{
			tableName = "eyeball";
		}
		else if ("block_eyeball_small".equals(path))
		{
			tableName = "eyeball_small";
		}
		else if (path.endsWith("_double_slab"))
		{
			String candidate = path.substring(0, path.length() - "_double_slab".length()) + "_slab";
			if (hasTable(candidate))
			{
				tableName = candidate;
			}
		}
		else if (path.endsWith("_slab_double"))
		{
			String candidate = path.substring(0, path.length() - "_double".length());
			if (hasTable(candidate))
			{
				tableName = candidate;
			}
		}
		else if (path.endsWith("_slab_half"))
		{
			String candidate = path.substring(0, path.length() - "_half".length());
			if (hasTable(candidate))
			{
				tableName = candidate;
			}
		}
		else if (hasTable(path))
		{
			tableName = path;
		}
		return tableName == null ? null : loadTable(tableName);
	}

	private static boolean hasTable(String name)
	{
		if (TABLES.containsKey(name))
		{
			return true;
		}
		return RetroFutureBlockLoot.class.getResource(LOOT_DIR + name + ".json") != null;
	}

	@Nullable
	private static JsonObject loadTable(String tableName)
	{
		refreshTableCache();
		JsonObject cached = TABLES.get(tableName);
		if (cached != null)
		{
			return cached;
		}
		JsonObject table = null;
		// RetroFuture path: use CoreApi.modernLootTable (data packs + CoreApi/CraftTweaker edits).
		JsonObject apiTable = ModernCompat.getLootTableJson("betternether:blocks/" + tableName);
		if (apiTable != null)
		{
			try
			{
				JsonElement copy = new JsonParser().parse(apiTable.toString());
				if (copy.isJsonObject())
				{
					table = copy.getAsJsonObject();
				}
			}
			catch (Exception ignored)
			{
			}
		}
		if (table == null)
		{
			JsonElement raw = loadRawTableJson(tableName);
			if (raw == null || !raw.isJsonObject())
			{
				return null;
			}
			table = raw.getAsJsonObject();
		}
		adapt(table, tableName);
		TABLES.put(tableName, table);
		return table;
	}

	/** Reads one of BN's modern block loot tables from the jar (used by CoreApi loot table source). */
	@Nullable
	public static JsonElement loadRawTableJson(String tableName)
	{
		InputStream in = RetroFutureBlockLoot.class.getResourceAsStream(LOOT_DIR + tableName + ".json");
		if (in == null)
		{
			return null;
		}
		try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8))
		{
			return new JsonParser().parse(reader);
		}
		catch (Exception e)
		{
			LOGGER.error("Failed to read BetterNether loot table " + tableName, e);
			return null;
		}
	}

	private static void adapt(JsonObject table, String tableName)
	{
		String selfBlock = "betternether:" + tableName;
		String doubleBlock = slabDoubleBlock(tableName);
		adaptNode(table, tableName, selfBlock, doubleBlock);
	}

	private static void adaptNode(JsonElement element, String tableName, String selfBlock, String doubleBlock)
	{
		if (element.isJsonObject())
		{
			JsonObject obj = element.getAsJsonObject();
			adaptCondition(obj, tableName, selfBlock, doubleBlock);
			JsonElement name = obj.get("name");
			if (name != null && name.isJsonPrimitive() && name.getAsJsonPrimitive().isString())
			{
				String remapped = remapItem(name.getAsString());
				if (!remapped.equals(name.getAsString()))
				{
					obj.addProperty("name", remapped);
				}
			}
			for (Map.Entry<String, JsonElement> entry : new ArrayList<Map.Entry<String, JsonElement>>(obj.entrySet()))
			{
				adaptNode(entry.getValue(), tableName, selfBlock, doubleBlock);
			}
		}
		else if (element.isJsonArray())
		{
			for (JsonElement child : element.getAsJsonArray())
			{
				adaptNode(child, tableName, selfBlock, doubleBlock);
			}
		}
	}

	private static void adaptCondition(JsonObject obj, String tableName, String selfBlock, String doubleBlock)
	{
		String type = string(obj, "condition", string(obj, "type", ""));
		String simpleType = simpleName(type);
		if (!"match_block".equals(simpleType) && !"block_state_property".equals(simpleType))
		{
			return;
		}
		JsonElement blocksEl = obj.get("blocks");
		if (blocksEl == null)
		{
			blocksEl = obj.get("block");
		}
		if (blocksEl == null || !blocksEl.isJsonPrimitive() || !blocksEl.getAsJsonPrimitive().isString()
				|| !selfBlock.equals(blocksEl.getAsString()))
		{
			return;
		}
		JsonElement stateEl = obj.get("state");
		if (stateEl == null)
		{
			stateEl = obj.get("properties");
		}
		if (stateEl == null || !stateEl.isJsonObject())
		{
			return;
		}
		JsonObject state = stateEl.getAsJsonObject();

		JsonElement typeProp = state.get("type");
		if (typeProp != null && typeProp.isJsonPrimitive() && "double".equals(typeProp.getAsString()) && doubleBlock != null)
		{
			obj.addProperty("blocks", doubleBlock);
			obj.remove("state");
			obj.remove("properties");
			return;
		}

		if (state.size() == 1 && state.has("top"))
		{
			Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(selfBlock));
			if (block != null && !hasProperty(block, "top"))
			{
				List<String> keys = new ArrayList<String>();
				for (Map.Entry<String, JsonElement> entry : obj.entrySet())
				{
					keys.add(entry.getKey());
				}
				for (String key : keys)
				{
					obj.remove(key);
				}
				obj.addProperty("type", "minecraft:all_of");
				obj.add("terms", new JsonArray());
			}
		}
	}

	@Nullable
	private static String slabDoubleBlock(String tableName)
	{
		if (!tableName.endsWith("_slab"))
		{
			return null;
		}
		String[] candidates = new String[] {
				tableName + "_double",
				tableName.substring(0, tableName.length() - "_slab".length()) + "_double_slab"
		};
		for (String candidate : candidates)
		{
			if (ForgeRegistries.BLOCKS.containsKey(new ResourceLocation("betternether", candidate)))
			{
				return "betternether:" + candidate;
			}
		}
		return null;
	}

	private static String remapItem(String id)
	{
		if (!id.startsWith("betternether:"))
		{
			return id;
		}
		String path = id.substring("betternether:".length());
		if (ForgeRegistries.ITEMS.containsKey(new ResourceLocation("betternether", path)))
		{
			return id;
		}
		if (path.endsWith("_slab"))
		{
			String half = path + "_half";
			if (ForgeRegistries.ITEMS.containsKey(new ResourceLocation("betternether", half)))
			{
				return "betternether:" + half;
			}
		}
		return id;
	}

	private static boolean hasProperty(Block block, String name)
	{
		for (IProperty<?> property : block.getBlockState().getProperties())
		{
			if (name.equals(property.getName()))
			{
				return true;
			}
		}
		return false;
	}

	@Nullable
	private static NBTTagCompound blockEntity(World world, BlockPos pos)
	{
		TileEntity te = world.getTileEntity(pos);
		if (te != null && !te.isInvalid())
		{
			return te.writeToNBT(new NBTTagCompound());
		}
		if (world == brokenWorld.get() && pos.equals(brokenPos))
		{
			NBTTagCompound nbt = brokenEntity;
			brokenWorld.clear();
			brokenPos = null;
			brokenEntity = null;
			return nbt;
		}
		return null;
	}

	private static float explosionRadius(net.minecraft.world.Explosion explosion)
	{
		try
		{
			Field size = findExplosionSize();
			if (size != null)
			{
				return size.getFloat(explosion);
			}
		}
		catch (Throwable ignored)
		{
		}
		return 0.0F;
	}

	@Nullable
	private static Field findExplosionSize()
	{
		try
		{
			Field field = net.minecraft.world.Explosion.class.getDeclaredField("size");
			field.setAccessible(true);
			return field;
		}
		catch (Throwable ignored)
		{
			return null;
		}
	}

	// ==================== 通用战利品表求值器 ====================

	private static final class EvalContext
	{
		final Random rand;
		final IBlockState state;
		final BlockPos pos;
		final ItemStack tool;
		@Nullable final NBTTagCompound blockEntity;
		@Nullable final Float explosionRadius;

		EvalContext(Random rand, IBlockState state, BlockPos pos, ItemStack tool,
				@Nullable NBTTagCompound blockEntity, @Nullable Float explosionRadius)
		{
			this.rand = rand;
			this.state = state;
			this.pos = pos;
			this.tool = tool == null ? ItemStack.EMPTY : tool;
			this.blockEntity = blockEntity;
			this.explosionRadius = explosionRadius;
		}
	}

	private static List<ItemStack> evalTable(JsonObject table, EvalContext ctx)
	{
		List<ItemStack> drops = new ArrayList<ItemStack>();
		JsonElement poolsEl = table.get("pools");
		if (poolsEl == null || !poolsEl.isJsonArray())
		{
			return drops;
		}
		for (JsonElement poolEl : poolsEl.getAsJsonArray())
		{
			if (!poolEl.isJsonObject())
			{
				continue;
			}
			JsonObject pool = poolEl.getAsJsonObject();
			if (!conditionsPass(pool, ctx))
			{
				continue;
			}
			int rolls = readRolls(pool.get("rolls"), ctx);
			JsonElement entriesEl = pool.get("entries");
			if (entriesEl == null || !entriesEl.isJsonArray())
			{
				continue;
			}
			JsonArray entries = entriesEl.getAsJsonArray();
			for (int i = 0; i < rolls; i++)
			{
				JsonObject selected = selectWeighted(entries, ctx);
				if (selected != null)
				{
					evaluateEntry(selected, ctx, drops, false);
				}
			}
		}
		return drops;
	}

	private static int readRolls(JsonElement el, EvalContext ctx)
	{
		if (el == null)
		{
			return 1;
		}
		if (el.isJsonPrimitive())
		{
			return Math.max(0, el.getAsInt());
		}
		if (el.isJsonObject())
		{
			JsonObject obj = el.getAsJsonObject();
			JsonElement minEl = obj.get("min");
			JsonElement maxEl = obj.get("max");
			if (minEl != null && maxEl != null)
			{
				int min = minEl.getAsInt();
				int max = maxEl.getAsInt();
				return min + ctx.rand.nextInt(max - min + 1);
			}
			if (obj.has("count"))
			{
				return readRolls(obj.get("count"), ctx);
			}
		}
		return 1;
	}

	@Nullable
	private static JsonObject selectWeighted(JsonArray entries, EvalContext ctx)
	{
		List<JsonObject> candidates = new ArrayList<JsonObject>();
		List<Integer> weights = new ArrayList<Integer>();
		int total = 0;
		for (JsonElement el : entries)
		{
			if (!el.isJsonObject())
			{
				continue;
			}
			JsonObject entry = el.getAsJsonObject();
			if (!conditionsPass(entry, ctx))
			{
				continue;
			}
			int weight = Math.max(0, intValue(entry.get("weight"), 1));
			if (weight > 0)
			{
				candidates.add(entry);
				weights.add(weight);
				total += weight;
			}
		}
		if (total <= 0)
		{
			return null;
		}
		int pick = ctx.rand.nextInt(total);
		for (int i = 0; i < candidates.size(); i++)
		{
			pick -= weights.get(i);
			if (pick < 0)
			{
				return candidates.get(i);
			}
		}
		return candidates.get(candidates.size() - 1);
	}

	private static void evaluateEntry(JsonObject entry, EvalContext ctx, List<ItemStack> drops, boolean checkConditions)
	{
		if (checkConditions && !conditionsPass(entry, ctx))
		{
			return;
		}
		String type = simpleName(string(entry, "type", "item"));
		if ("alternatives".equals(type))
		{
			JsonElement childrenEl = entry.get("children");
			if (childrenEl != null && childrenEl.isJsonArray())
			{
				for (JsonElement childEl : childrenEl.getAsJsonArray())
				{
					if (!childEl.isJsonObject())
					{
						continue;
					}
					JsonObject child = childEl.getAsJsonObject();
					if (conditionsPass(child, ctx))
					{
						evaluateEntry(child, ctx, drops, false);
						return;
					}
				}
			}
			return;
		}
		if (!"item".equals(type))
		{
			return;
		}
		String itemId = string(entry, "name", "");
		if (itemId.isEmpty())
		{
			return;
		}
		Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
		if (item == null || item == net.minecraft.init.Items.AIR)
		{
			return;
		}
		ItemStack stack = new ItemStack(item, 1);
		JsonElement modifiers = entry.get("modifier");
		if (modifiers == null)
		{
			modifiers = entry.get("modifiers");
		}
		if (modifiers == null)
		{
			modifiers = entry.get("functions");
		}
		applyFunctions(modifiers, ctx, stack);
		if (!stack.isEmpty())
		{
			drops.add(stack);
		}
	}

	private static void applyFunctions(JsonElement el, EvalContext ctx, ItemStack stack)
	{
		if (el == null || stack.isEmpty())
		{
			return;
		}
		if (el.isJsonArray())
		{
			for (JsonElement child : el.getAsJsonArray())
			{
				applyFunctions(child, ctx, stack);
			}
			return;
		}
		if (!el.isJsonObject())
		{
			return;
		}
		JsonObject fn = el.getAsJsonObject();
		if (!conditionsPass(fn, ctx))
		{
			return;
		}
		String type = simpleName(string(fn, "type", string(fn, "function", "")));
		if ("set_count".equals(type))
		{
			int count = readAmount(fn.get("count"), ctx);
			stack.setCount(Math.max(0, count));
		}
		else if ("explosion_decay".equals(type))
		{
			if (ctx.explosionRadius != null && !stack.isEmpty())
			{
				float factor = 1.0F / ctx.explosionRadius.floatValue();
				int count = MathHelper.floor(stack.getCount() * factor + ctx.rand.nextFloat());
				stack.setCount(Math.max(0, count));
			}
		}
		else if ("copy_components".equals(type))
		{
			copyCustomName(fn, ctx, stack);
		}
		else if ("apply_bonus".equals(type))
		{
			applyBonus(fn, ctx, stack);
		}
	}

	private static void copyCustomName(JsonObject fn, EvalContext ctx, ItemStack stack)
	{
		if (ctx.blockEntity == null || stack.isEmpty())
		{
			return;
		}
		boolean copyName = false;
		JsonElement includeEl = fn.get("include");
		if (includeEl != null)
		{
			if (includeEl.isJsonArray())
			{
				for (JsonElement inc : includeEl.getAsJsonArray())
				{
					if (inc.isJsonPrimitive() && isCustomNameKey(inc.getAsString()))
					{
						copyName = true;
					}
				}
			}
			else if (includeEl.isJsonPrimitive() && isCustomNameKey(includeEl.getAsString()))
			{
				copyName = true;
			}
		}
		else
		{
			copyName = true;
		}
		if (!copyName)
		{
			return;
		}
		String customName = null;
		if (ctx.blockEntity.hasKey("CustomName", 8))
		{
			customName = ctx.blockEntity.getString("CustomName");
		}
		else if (ctx.blockEntity.hasKey("display", 10))
		{
			NBTTagCompound display = ctx.blockEntity.getCompoundTag("display");
			if (display.hasKey("Name", 8))
			{
				customName = display.getString("Name");
			}
		}
		if (customName == null || customName.isEmpty())
		{
			return;
		}
		String nameJson = customName;
		if (customName.startsWith("{"))
		{
			try
			{
				ITextComponent parsed = ITextComponent.Serializer.jsonToComponent(customName);
				if (parsed != null)
				{
					nameJson = ITextComponent.Serializer.componentToJson(parsed);
				}
			}
			catch (Throwable ignored)
			{
				nameJson = ITextComponent.Serializer.componentToJson(new TextComponentString(customName));
			}
		}
		else
		{
			nameJson = ITextComponent.Serializer.componentToJson(new TextComponentString(customName));
		}
		NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
		NBTTagCompound display = tag.hasKey("display", 10) ? tag.getCompoundTag("display") : new NBTTagCompound();
		display.setString("Name", nameJson);
		tag.setTag("display", display);
		stack.setTagCompound(tag);
	}

	private static boolean isCustomNameKey(String key)
	{
		return "minecraft:custom_name".equals(key) || "custom_name".equals(key) || "Name".equals(key);
	}

	private static void applyBonus(JsonObject fn, EvalContext ctx, ItemStack stack)
	{
		String formula = simpleName(string(fn, "formula", ""));
		if (!"ore_drops".equals(formula))
		{
			return;
		}
		int level = enchantmentLevel(string(fn, "enchantment", ""), ctx.tool);
		if (level <= 0)
		{
			return;
		}
		int multiplier = Math.max(0, ctx.rand.nextInt(level + 2) - 1) + 1;
		stack.setCount(stack.getCount() * multiplier);
	}

	private static int readAmount(JsonElement el, EvalContext ctx)
	{
		if (el == null)
		{
			return 1;
		}
		if (el.isJsonPrimitive())
		{
			return el.getAsInt();
		}
		if (el.isJsonObject())
		{
			JsonObject obj = el.getAsJsonObject();
			JsonElement minEl = obj.get("min");
			JsonElement maxEl = obj.get("max");
			if (minEl != null && maxEl != null)
			{
				int min = minEl.getAsInt();
				int max = maxEl.getAsInt();
				return min + ctx.rand.nextInt(max - min + 1);
			}
			if (obj.has("value"))
			{
				return readAmount(obj.get("value"), ctx);
			}
		}
		return 1;
	}

	private static boolean conditionsPass(JsonObject obj, EvalContext ctx)
	{
		if (obj.has("condition"))
		{
			JsonElement condition = obj.get("condition");
			if (condition.isJsonArray())
			{
				for (JsonElement el : condition.getAsJsonArray())
				{
					if (el.isJsonObject() && !checkCondition(el.getAsJsonObject(), ctx))
					{
						return false;
					}
				}
			}
			else if (condition.isJsonObject() && !checkCondition(condition.getAsJsonObject(), ctx))
			{
				return false;
			}
		}
		if (obj.has("conditions"))
		{
			JsonElement conditions = obj.get("conditions");
			if (conditions.isJsonArray())
			{
				for (JsonElement el : conditions.getAsJsonArray())
				{
					if (el.isJsonObject() && !checkCondition(el.getAsJsonObject(), ctx))
					{
						return false;
					}
				}
			}
			else if (conditions.isJsonObject() && !checkCondition(conditions.getAsJsonObject(), ctx))
			{
				return false;
			}
		}
		return true;
	}

	private static boolean checkCondition(JsonObject condition, EvalContext ctx)
	{
		String type = simpleName(string(condition, "type", string(condition, "condition", "")));
		if ("survives_explosion".equals(type))
		{
			return ctx.explosionRadius == null || ctx.rand.nextFloat() <= 1.0F / ctx.explosionRadius.floatValue();
		}
		if ("match_block".equals(type) || "block_state_property".equals(type))
		{
			return matchBlock(condition, ctx);
		}
		if ("match_tool".equals(type))
		{
			return matchTool(condition, ctx);
		}
		if ("all_of".equals(type))
		{
			for (JsonObject term : terms(condition))
			{
				if (!checkCondition(term, ctx))
				{
					return false;
				}
			}
			return true;
		}
		if ("any_of".equals(type))
		{
			for (JsonObject term : terms(condition))
			{
				if (checkCondition(term, ctx))
				{
					return true;
				}
			}
			return false;
		}
		if ("inverted".equals(type))
		{
			JsonElement termEl = condition.get("term");
			if (termEl == null)
			{
				termEl = condition.get("condition");
			}
			if (termEl == null)
			{
				termEl = condition.get("terms");
			}
			if (termEl != null && termEl.isJsonObject())
			{
				return !checkCondition(termEl.getAsJsonObject(), ctx);
			}
			return true;
		}
		if ("table_bonus".equals(type))
		{
			JsonElement chancesEl = condition.get("chances");
			if (chancesEl == null || !chancesEl.isJsonArray())
			{
				return false;
			}
			int level = enchantmentLevel(string(condition, "enchantment", ""), ctx.tool);
			JsonArray chances = chancesEl.getAsJsonArray();
			if (chances.size() == 0)
			{
				return false;
			}
			int index = Math.min(Math.max(level, 0), chances.size() - 1);
			return ctx.rand.nextFloat() < chances.get(index).getAsFloat();
		}
		if ("random_chance".equals(type))
		{
			return ctx.rand.nextFloat() < floatValue(condition.get("chance"), 0.0F);
		}
		return true;
	}

	private static List<JsonObject> terms(JsonObject condition)
	{
		List<JsonObject> result = new ArrayList<JsonObject>();
		JsonElement termsEl = condition.get("terms");
		if (termsEl != null)
		{
			if (termsEl.isJsonArray())
			{
				for (JsonElement el : termsEl.getAsJsonArray())
				{
					if (el.isJsonObject())
					{
						result.add(el.getAsJsonObject());
					}
				}
			}
			else if (termsEl.isJsonObject())
			{
				result.add(termsEl.getAsJsonObject());
			}
		}
		return result;
	}

	private static boolean matchBlock(JsonObject condition, EvalContext ctx)
	{
		ResourceLocation currentId = ctx.state.getBlock().getRegistryName();
		if (currentId == null)
		{
			return false;
		}
		String current = currentId.toString();
		JsonElement blocksEl = condition.get("blocks");
		if (blocksEl == null)
		{
			blocksEl = condition.get("block");
		}
		if (blocksEl != null)
		{
			boolean matched = false;
			if (blocksEl.isJsonPrimitive())
			{
				matched = current.equals(blocksEl.getAsString());
			}
			else if (blocksEl.isJsonArray())
			{
				for (JsonElement el : blocksEl.getAsJsonArray())
				{
					if (el.isJsonPrimitive() && current.equals(el.getAsString()))
					{
						matched = true;
						break;
					}
				}
			}
			if (!matched)
			{
				return false;
			}
		}
		JsonElement stateEl = condition.get("state");
		if (stateEl == null)
		{
			stateEl = condition.get("properties");
		}
		if (stateEl != null && stateEl.isJsonObject())
		{
			for (Map.Entry<String, JsonElement> entry : stateEl.getAsJsonObject().entrySet())
			{
				if (!matchesProperty(ctx.state, entry.getKey(), entry.getValue()))
				{
					return false;
				}
			}
		}
		return true;
	}

	private static boolean matchesProperty(IBlockState state, String name, JsonElement expectedEl)
	{
		if (expectedEl == null || !expectedEl.isJsonPrimitive())
		{
			return true;
		}
		String expected = expectedEl.getAsString();
		for (IProperty<?> property : state.getPropertyKeys())
		{
			if (!property.getName().equals(name))
			{
				continue;
			}
			Object value = state.getValue(property);
			if (value == null)
			{
				return false;
			}
			return expected.equalsIgnoreCase(String.valueOf(value));
		}
		return false;
	}

	private static boolean matchTool(JsonObject condition, EvalContext ctx)
	{
		JsonElement predicateEl = condition.get("predicate");
		if (predicateEl == null)
		{
			predicateEl = condition.get("predicates");
		}
		if (predicateEl == null || !predicateEl.isJsonObject())
		{
			return true;
		}
		JsonObject predicate = predicateEl.getAsJsonObject();
		JsonElement itemsEl = predicate.get("items");
		if (itemsEl != null && !itemMatches(itemsEl, ctx.tool))
		{
			return false;
		}
		JsonElement predicatesEl = predicate.get("predicates");
		if (predicatesEl != null && predicatesEl.isJsonObject())
		{
			JsonObject predicates = predicatesEl.getAsJsonObject();
			JsonElement enchantsEl = predicates.get("minecraft:enchantments");
			if (enchantsEl == null)
			{
				enchantsEl = predicates.get("enchantments");
			}
			if (enchantsEl != null && !enchantmentsMatch(enchantsEl, ctx.tool))
			{
				return false;
			}
		}
		JsonElement enchantsEl = predicate.get("enchantments");
		if (enchantsEl != null && !enchantmentsMatch(enchantsEl, ctx.tool))
		{
			return false;
		}
		return true;
	}

	private static boolean itemMatches(JsonElement itemsEl, ItemStack tool)
	{
		if (tool.isEmpty() || tool.getItem().getRegistryName() == null)
		{
			return false;
		}
		String id = tool.getItem().getRegistryName().toString();
		if (itemsEl.isJsonPrimitive())
		{
			return id.equals(itemsEl.getAsString());
		}
		if (itemsEl.isJsonArray())
		{
			for (JsonElement el : itemsEl.getAsJsonArray())
			{
				if (el.isJsonPrimitive() && id.equals(el.getAsString()))
				{
					return true;
				}
			}
		}
		return false;
	}

	private static boolean enchantmentsMatch(JsonElement enchantsEl, ItemStack tool)
	{
		if (!enchantsEl.isJsonArray())
		{
			return true;
		}
		for (JsonElement entryEl : enchantsEl.getAsJsonArray())
		{
			if (!entryEl.isJsonObject())
			{
				continue;
			}
			JsonObject entry = entryEl.getAsJsonObject();
			JsonElement namesEl = entry.get("enchantments");
			if (namesEl == null)
			{
				namesEl = entry.get("enchantment");
			}
			if (namesEl == null)
			{
				continue;
			}
			JsonElement levelsEl = entry.get("levels");
			int min = 1;
			int max = Integer.MAX_VALUE;
			if (levelsEl != null && levelsEl.isJsonObject())
			{
				JsonObject levels = levelsEl.getAsJsonObject();
				if (levels.has("min"))
				{
					min = intValue(levels.get("min"), 1);
				}
				if (levels.has("max"))
				{
					max = intValue(levels.get("max"), Integer.MAX_VALUE);
				}
			}
			else if (levelsEl != null && levelsEl.isJsonPrimitive())
			{
				min = levelsEl.getAsInt();
				max = min;
			}
			boolean matched = false;
			if (namesEl.isJsonPrimitive())
			{
				matched = levelMatches(stringValue(namesEl, ""), min, max, tool);
			}
			else if (namesEl.isJsonArray())
			{
				for (JsonElement nameEl : namesEl.getAsJsonArray())
				{
					if (nameEl.isJsonPrimitive() && levelMatches(nameEl.getAsString(), min, max, tool))
					{
						matched = true;
						break;
					}
				}
			}
			if (!matched)
			{
				return false;
			}
		}
		return true;
	}

	private static boolean levelMatches(String enchantmentId, int min, int max, ItemStack tool)
	{
		int level = enchantmentLevel(enchantmentId, tool);
		return level >= min && level <= max;
	}

	private static int enchantmentLevel(String enchantmentId, ItemStack tool)
	{
		if (tool.isEmpty() || enchantmentId == null || enchantmentId.isEmpty())
		{
			return 0;
		}
		Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(enchantmentId));
		return enchantment == null ? 0 : EnchantmentHelper.getEnchantmentLevel(enchantment, tool);
	}

	private static int intValue(JsonElement el, int def)
	{
		if (el == null)
		{
			return def;
		}
		try
		{
			return el.isJsonPrimitive() ? el.getAsInt() : def;
		}
		catch (RuntimeException e)
		{
			return def;
		}
	}

	private static float floatValue(JsonElement el, float def)
	{
		if (el == null)
		{
			return def;
		}
		try
		{
			return el.isJsonPrimitive() ? el.getAsFloat() : def;
		}
		catch (RuntimeException e)
		{
			return def;
		}
	}

	private static String string(JsonObject obj, String key, String def)
	{
		if (obj == null)
		{
			return def;
		}
		JsonElement el = obj.get(key);
		return el != null && el.isJsonPrimitive() ? el.getAsString() : def;
	}

	private static String stringValue(JsonElement el, String def)
	{
		return el != null && el.isJsonPrimitive() ? el.getAsString() : def;
	}

	private static String simpleName(String type)
	{
		if (type == null)
		{
			return "";
		}
		int split = type.indexOf(':');
		return split >= 0 ? type.substring(split + 1) : type;
	}
}
