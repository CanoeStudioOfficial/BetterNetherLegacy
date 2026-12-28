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
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.canoestudio.retrofuturecore.datapack.PackFormat;
import com.canoestudio.retrofuturecore.loot.ModernLoot;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * 使用 RetroFuture 的现代战利品系统运行 BetterNether 26.3 的 634 个方块战利品表。
 *
 * <p>RetroFuture 的 PackLootTables 只读取数据包，不读取模组 JAR 里的 data/，所以这里从
 * classpath 读取 data/betternether/loot_table/blocks/*.json，交给 ModernLoot.roll 计算。
 * 1.12.2 的方块掉落仍会先经过 Java 的 getDrops，这里在 HarvestDropsEvent 最高优先级替换掉。</p>
 *
 * <p>同时精确实现高版本爆炸掉落语义：ExplosionEvent.Detonate 记录爆炸半径，在战利品 roll
 * 期间把半径传给 survives_explosion 条件和 explosion_decay 函数，并把 1.12.2 的二次掉落概率设为 1。</p>
 */
public final class RetroFutureBlockLoot
{
	private static final Logger LOGGER = LogManager.getLogger("BetterNether");
	private static final String LOOT_DIR = "/data/betternether/loot_table/blocks/";
	private static final PackFormat FORMAT = new PackFormat(121, 0);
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

	private static final Field EXPLOSION_SIZE = findExplosionSize();

	private static WeakReference<World> brokenWorld = new WeakReference<World>(null);
	private static BlockPos brokenPos;
	private static NBTTagCompound brokenEntity;

	private static boolean registered;

	private RetroFutureBlockLoot() {}

	public static void register()
	{
		if (registered)
		{
			return;
		}
		registered = true;

		ModernLoot.registerCondition("survives_explosion", (condition, ctx) ->
		{
			Float radius = ROLL_RADIUS.get();
			if (radius == null)
			{
				return true;
			}
			return ctx.random.nextFloat() <= 1.0F / radius;
		});

		ModernLoot.registerFunction("explosion_decay", (fn, stack, ctx) ->
		{
			Float radius = ROLL_RADIUS.get();
			if (radius == null)
			{
				return ModernLoot.PASS;
			}
			if (stack.isEmpty())
			{
				return stack;
			}
			float factor = 1.0F / radius;
			int count = MathHelper.floor(stack.getCount() * factor + ctx.random.nextFloat());
			stack.setCount(count);
			return stack;
		});

		MinecraftForge.EVENT_BUS.register(new RetroFutureBlockLoot());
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
		NBTTagCompound blockEntity = blockEntity(world, event.getPos());
		ModernLoot.Context ctx = new ModernLoot.Context(world.rand, null, FORMAT)
				.forBlock((WorldServer) world, tool)
				.at(event.getPos())
				.withBlockEntity(blockEntity)
				.withState(event.getState())
				.by(event.getHarvester());

		Float radius = EXPLOSION_RADII.get().get(event.getPos());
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
			drops = ModernLoot.roll(table, ctx);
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
		JsonObject cached = TABLES.get(tableName);
		if (cached != null)
		{
			return cached;
		}
		InputStream in = RetroFutureBlockLoot.class.getResourceAsStream(LOOT_DIR + tableName + ".json");
		if (in == null)
		{
			return null;
		}
		JsonObject table;
		try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8))
		{
			JsonElement element = new JsonParser().parse(reader);
			if (!element.isJsonObject())
			{
				return null;
			}
			table = element.getAsJsonObject();
		}
		catch (Exception e)
		{
			LOGGER.error("Failed to read BetterNether loot table " + tableName, e);
			return null;
		}
		adapt(table, tableName);
		TABLES.put(tableName, table);
		return table;
	}

	/**
	 * 把 26.3 的方块战利品表适配到 1.12.2 移植版：
	 * 1) 高版本单方块双台阶用 type=double 判定，移植版是独立的 _double / _double_slab 方块；
	 * 2) 高版本椅子有 top 属性，移植版椅子是单方块；
	 * 3) 移植版部分台阶物品名是 _slab_half，高版本是 _slab。
	 */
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
		String type = ModernLoot.string(obj, "condition", ModernLoot.string(obj, "type", ""));
		String simpleType = ModernLoot.name(type);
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

	@Nullable
	private static Field findExplosionSize()
	{
		for (Field field : Explosion.class.getDeclaredFields())
		{
			if (field.getType() == float.class)
			{
				try
				{
					field.setAccessible(true);
				}
				catch (RuntimeException ignored)
				{
				}
				return field;
			}
		}
		return null;
	}

	private static float explosionRadius(Explosion explosion)
	{
		if (EXPLOSION_SIZE == null)
		{
			return -1.0F;
		}
		try
		{
			return EXPLOSION_SIZE.getFloat(explosion);
		}
		catch (IllegalAccessException e)
		{
			return -1.0F;
		}
	}
}
