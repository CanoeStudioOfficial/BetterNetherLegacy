package paulevs.betternether.world;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.Template;
import paulevs.betternether.biomes.BiomeRegister;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.structures.StructureNBT;

/**
 * 1.12.2 代码驱动的 26.3 结构生成器。
 * <p>
 * 26.3 的祭坛、花园、柱子、传送门、重生点、出生点祭坛、恶魂巢和丛林神庙/熔岩金字塔
 * 都由数据包 worldgen/structure + structure_set JSON 定义；没有 RetroFuture 时数据包
 * 不会加载，因此这里把 26.3 的 placement 间距、盐值、群系标签、模板权重和 offset_y
 * 直接实现为代码逻辑，仍然使用 assets/betternether/structures 下的 NBT 模板。
 */
public final class NetherStructureGenerator
{
	private enum Placement
	{
		SURFACE, SURFACE_FLAT_2, SURFACE_FLAT_4, CEIL, LAVA
	}

	private static final class Entry
	{
		final String template;
		final int offsetY;
		final float weight;

		Entry(String template, int offsetY, float weight)
		{
			this.template = template;
			this.offsetY = offsetY;
			this.weight = weight;
		}

		Entry(String template, int offsetY)
		{
			this(template, offsetY, 1.0F);
		}
	}

	private static final class SubDef
	{
		final Placement placement;
		final boolean keepAir;
		final Set<String> biomes;
		final Entry[] entries;

		SubDef(Placement placement, boolean keepAir, Set<String> biomes, Entry... entries)
		{
			this.placement = placement;
			this.keepAir = keepAir;
			this.biomes = biomes;
			this.entries = entries;
		}
	}

	private static final class SetDef
	{
		final int spacing;
		final int separation;
		final int salt;
		final SubDef[] subs;

		SetDef(int spacing, int separation, int salt, SubDef... subs)
		{
			this.spacing = spacing;
			this.separation = separation;
			this.salt = salt;
			this.subs = subs;
		}
	}

	private static final Set<String> DECOR_BIOMES = new HashSet<String>(Arrays.asList(
			"bone_reef", "crimson_glowing_woods", "crimson_pinewood", "flooded_deltas",
			"gloomwood", "gravel_desert", "magma_land", "nether_grasslands",
			"nether_mushroom_forest", "nether_mushroom_forest_edge", "nether_swampland",
			"nether_swampland_terraces", "old_fungiwoods", "old_swampland", "old_warped_woods",
			"poor_nether_grasslands", "soul_plain", "sulfuric_bone_reef", "wart_forest", "wart_forest_edge"
	));
	private static final Set<String> JUNGLE_BIOMES = Collections.singleton("nether_jungle");

	private static final SetDef[] SETS = new SetDef[] {
			new SetDef(40, 16, 1526029009, new SubDef(Placement.SURFACE, false, DECOR_BIOMES,
					new Entry("altar_01", -2), new Entry("altar_02", -4), new Entry("altar_03", -3),
					new Entry("altar_04", -3), new Entry("altar_05", -2), new Entry("altar_06", -2),
					new Entry("altar_07", -2), new Entry("altar_08", -2))),
			new SetDef(50, 16, 1545304170, new SubDef(Placement.SURFACE_FLAT_2, true, DECOR_BIOMES,
					new Entry("garden_01", -3), new Entry("garden_02", -2))),
			new SetDef(80, 32, 532488614, new SubDef(Placement.CEIL, false, DECOR_BIOMES,
					new Entry("ghast_hive", 0))),
			new SetDef(20, 8, 1923978943, new SubDef(Placement.SURFACE, false, DECOR_BIOMES,
					new Entry("pillar_01", -1), new Entry("pillar_02", -1), new Entry("pillar_03", -1),
					new Entry("pillar_04", -1), new Entry("pillar_05", -1), new Entry("pillar_06", -1))),
			new SetDef(40, 15, 1746424769, new SubDef(Placement.SURFACE_FLAT_2, true, DECOR_BIOMES,
					new Entry("portal_01", -4), new Entry("portal_02", -3))),
			new SetDef(32, 24, 2077824658, new SubDef(Placement.SURFACE, false, DECOR_BIOMES,
					new Entry("respawn_point_01", -3), new Entry("respawn_point_02", -2),
					new Entry("respawn_point_03", -3, 0.6F), new Entry("respawn_point_04", -2, 0.3F))),
			new SetDef(40, 20, 1339555171, new SubDef(Placement.SURFACE_FLAT_2, false, DECOR_BIOMES,
					new Entry("spawn_altar_ladder", -5))),
			new SetDef(32, 8, 1460687864,
					new SubDef(Placement.LAVA, true, DECOR_BIOMES,
							new Entry("lava_pyramid_1", 0), new Entry("lava_pyramid_2", 0),
							new Entry("lava_pyramid_3", 0, 0.6F), new Entry("lava_pyramid_4", 0, 0.3F)),
					new SubDef(Placement.SURFACE_FLAT_4, true, JUNGLE_BIOMES,
							new Entry("ruined_temple", -4), new Entry("jungle_temple_altar", -2),
							new Entry("jungle_temple_2", -2)))
	};

	private static final Map<String, StructureNBT> TEMPLATES = new HashMap<String, StructureNBT>();

	private static final ITemplateProcessor SKIP_AIR_PROCESSOR = new ITemplateProcessor()
	{
		@Override
		public Template.BlockInfo processBlock(World world, BlockPos pos, Template.BlockInfo info)
		{
			if (info == null || info.blockState == null)
			{
				return info;
			}
			Block block = info.blockState.getBlock();
			if (block == Blocks.AIR || block == Blocks.STRUCTURE_BLOCK)
			{
				return null;
			}
			return info;
		}
	};

	private static final ITemplateProcessor KEEP_AIR_PROCESSOR = new ITemplateProcessor()
	{
		@Override
		public Template.BlockInfo processBlock(World world, BlockPos pos, Template.BlockInfo info)
		{
			if (info == null || info.blockState == null)
			{
				return info;
			}
			return info.blockState.getBlock() == Blocks.STRUCTURE_BLOCK ? null : info;
		}
	};

	private final long seed;
	private final List<PlacedStructure> active = new ArrayList<PlacedStructure>();

	public NetherStructureGenerator(long seed)
	{
		this.seed = seed;
	}

	private final class PlacedStructure
	{
		final String templateName;
		final StructureNBT nbt;
		final Rotation rotation;
		final BlockPos center;
		final boolean keepAir;
		final int chunkMinX;
		final int chunkMaxX;
		final int chunkMinZ;
		final int chunkMaxZ;
		final Set<Long> placedChunks = new HashSet<Long>();

		PlacedStructure(String templateName, StructureNBT nbt, Rotation rotation, BlockPos center, boolean keepAir)
		{
			this.templateName = templateName;
			this.nbt = nbt;
			this.rotation = rotation;
			this.center = center;
			this.keepAir = keepAir;

			BlockPos origin = nbt.getCenteredOrigin(center, rotation);
			BlockPos raw = nbt.getSize(Rotation.NONE);
			int sizeX = raw.getX();
			int sizeZ = raw.getZ();
			int dxMin;
			int dxMax;
			int dzMin;
			int dzMax;
			switch (rotation)
			{
				case CLOCKWISE_90:
					dxMin = -(sizeZ - 1);
					dxMax = 0;
					dzMin = 0;
					dzMax = sizeX - 1;
					break;
				case CLOCKWISE_180:
					dxMin = -(sizeX - 1);
					dxMax = 0;
					dzMin = -(sizeZ - 1);
					dzMax = 0;
					break;
				case COUNTERCLOCKWISE_90:
					dxMin = 0;
					dxMax = sizeZ - 1;
					dzMin = -(sizeX - 1);
					dzMax = 0;
					break;
				case NONE:
				default:
					dxMin = 0;
					dxMax = sizeX - 1;
					dzMin = 0;
					dzMax = sizeZ - 1;
					break;
			}
			this.chunkMinX = (origin.getX() + dxMin) >> 4;
			this.chunkMaxX = (origin.getX() + dxMax) >> 4;
			this.chunkMinZ = (origin.getZ() + dzMin) >> 4;
			this.chunkMaxZ = (origin.getZ() + dzMax) >> 4;
		}

		boolean containsChunk(int cx, int cz)
		{
			return cx >= chunkMinX && cx <= chunkMaxX && cz >= chunkMinZ && cz <= chunkMaxZ;
		}

		boolean isPlaced(int cx, int cz)
		{
			return placedChunks.contains(ChunkPos.asLong(cx, cz));
		}

		void markPlaced(int cx, int cz)
		{
			placedChunks.add(ChunkPos.asLong(cx, cz));
		}

		int totalChunks()
		{
			return (chunkMaxX - chunkMinX + 1) * (chunkMaxZ - chunkMinZ + 1);
		}

		boolean isComplete()
		{
			return placedChunks.size() >= totalChunks();
		}

		void placePart(World world, int cx, int cz)
		{
			StructureBoundingBox box = new StructureBoundingBox(
					cx << 4, 0, cz << 4, (cx << 4) + 15, 255, (cz << 4) + 15);
			nbt.placeInChunk(world, center, rotation, box, keepAir ? KEEP_AIR_PROCESSOR : SKIP_AIR_PROCESSOR);
		}
	}

	public void generate(World world, int cx, int cz)
	{
		for (SetDef def : SETS)
		{
			int gx = Math.floorDiv(cx, def.spacing);
			int gz = Math.floorDiv(cz, def.spacing);
			int range = Math.max(1, def.spacing - def.separation);
			Random random = new Random(cellSeed(seed, def.salt, gx, gz));
			int candidateX = gx * def.spacing + random.nextInt(range + 1);
			int candidateZ = gz * def.spacing + random.nextInt(range + 1);
			if (candidateX != cx || candidateZ != cz)
			{
				continue;
			}
			PlacedStructure placed = tryCreate(world, def, random, cx, cz);
			if (placed != null)
			{
				active.add(placed);
				placePreviouslyPopulatedChunks(world, placed, cx, cz);
			}
		}

		if (active.isEmpty())
		{
			return;
		}
		Iterator<PlacedStructure> iterator = active.iterator();
		while (iterator.hasNext())
		{
			PlacedStructure structure = iterator.next();
			if (structure.containsChunk(cx, cz))
			{
				if (!structure.isPlaced(cx, cz))
				{
					structure.placePart(world, cx, cz);
					structure.markPlaced(cx, cz);
				}
				if (structure.isComplete())
				{
					iterator.remove();
				}
			}
		}
	}

	private void placePreviouslyPopulatedChunks(World world, PlacedStructure structure, int currentCx, int currentCz)
	{
		for (int x = structure.chunkMinX; x <= structure.chunkMaxX; x++)
		{
			for (int z = structure.chunkMinZ; z <= structure.chunkMaxZ; z++)
			{
				if ((x == currentCx && z == currentCz) || structure.isPlaced(x, z))
				{
					continue;
				}
				// 只处理已经加载且已生成的区块，避免在 populate 阶段加载区块引发级联生成/递归
				Chunk chunk = world.getChunkProvider().getLoadedChunk(x, z);
				if (chunk == null || !chunk.isTerrainPopulated())
				{
					continue;
				}
				structure.placePart(world, x, z);
				structure.markPlaced(x, z);
			}
		}
	}

	/**
	 * 区块从磁盘加载时补全已保存但尚未放置的结构分片（例如结构创建之前就已生成的邻居区块）。
	 */
	public void onChunkLoad(World world, int cx, int cz)
	{
		if (active.isEmpty())
		{
			return;
		}
		Chunk chunk = world.getChunkProvider().getLoadedChunk(cx, cz);
		if (chunk == null || !chunk.isTerrainPopulated())
		{
			return;
		}
		Iterator<PlacedStructure> iterator = active.iterator();
		while (iterator.hasNext())
		{
			PlacedStructure structure = iterator.next();
			if (!structure.containsChunk(cx, cz))
			{
				continue;
			}
			if (!structure.isPlaced(cx, cz))
			{
				structure.placePart(world, cx, cz);
				structure.markPlaced(cx, cz);
			}
			if (structure.isComplete())
			{
				iterator.remove();
			}
		}
	}

	private PlacedStructure tryCreate(World world, SetDef def, Random random, int cx, int cz)
	{
		int centerX = (cx << 4) + 8;
		int centerZ = (cz << 4) + 8;
		for (SubDef sub : def.subs)
		{
			if (sub.entries.length == 0)
			{
				continue;
			}
			Entry entry = pickEntry(sub.entries, random);
			StructureNBT nbt = getTemplate(entry.template);
			if (nbt == null || !nbt.hasTemplate())
			{
				continue;
			}
			Rotation rotation = Rotation.values()[random.nextInt(4)];
			int height = nbt.getSize(rotation).getY();
			if (height <= 0)
			{
				continue;
			}
			int originY = findOriginY(world, sub.placement, centerX, centerZ, height, entry.offsetY);
			if (originY == Integer.MIN_VALUE)
			{
				continue;
			}
			String biome = biomeIdAt(world, centerX, originY + 1, centerZ);
			if (biome == null || !sub.biomes.contains(biome))
			{
				continue;
			}
			return new PlacedStructure(entry.template, nbt, rotation, new BlockPos(centerX, originY, centerZ), sub.keepAir);
		}
		return null;
	}

	private static Entry pickEntry(Entry[] entries, Random random)
	{
		float total = 0F;
		for (Entry entry : entries)
		{
			total += entry.weight;
		}
		float value = random.nextFloat() * total;
		for (Entry entry : entries)
		{
			value -= entry.weight;
			if (value <= 0F)
			{
				return entry;
			}
		}
		return entries[entries.length - 1];
	}

	private static StructureNBT getTemplate(String name)
	{
		StructureNBT nbt = TEMPLATES.get(name);
		if (nbt == null)
		{
			nbt = new StructureNBT(name);
			TEMPLATES.put(name, nbt);
		}
		return nbt;
	}

	private static int findOriginY(World world, Placement placement, int x, int z, int height, int offsetY)
	{
		if (placement == Placement.SURFACE || placement == Placement.SURFACE_FLAT_2 || placement == Placement.SURFACE_FLAT_4)
		{
			int surface = findFloor(world, x, z);
			if (surface <= 0)
			{
				return Integer.MIN_VALUE;
			}
			if (placement != Placement.SURFACE)
			{
				int radius = placement == Placement.SURFACE_FLAT_2 ? 2 : 4;
				for (int dx = -radius; dx <= radius; dx++)
				{
					for (int dz = -radius; dz <= radius; dz++)
					{
						int h = findFloor(world, x + dx, z + dz);
						if (h <= 0 || Math.abs(h - surface) > radius)
						{
							return Integer.MIN_VALUE;
						}
					}
				}
			}
			int originY = surface + 1 + offsetY;
			int topY = originY + height - 1;
			if (originY < 4 || topY > 124)
			{
				return Integer.MIN_VALUE;
			}
			for (int y = surface + 1; y <= topY; y++)
			{
				if (!world.isAirBlock(new BlockPos(x, y, z)))
				{
					return Integer.MIN_VALUE;
				}
			}
			return originY;
		}
		if (placement == Placement.CEIL)
		{
			int ceiling = findCeiling(world, x, z);
			if (ceiling <= 0)
			{
				return Integer.MIN_VALUE;
			}
			int originY = ceiling - height + offsetY;
			if (originY < 4)
			{
				return Integer.MIN_VALUE;
			}
			for (int y = originY; y <= ceiling - 1; y++)
			{
				if (!world.isAirBlock(new BlockPos(x, y, z)))
				{
					return Integer.MIN_VALUE;
				}
			}
			return originY;
		}
		if (placement == Placement.LAVA)
		{
			int lava = findLavaSurface(world, x, z);
			if (lava <= 0)
			{
				return Integer.MIN_VALUE;
			}
			int originY = lava + offsetY;
			if (originY < 4 || originY + height - 1 > 124)
			{
				return Integer.MIN_VALUE;
			}
			if (!world.isAirBlock(new BlockPos(x, lava + 1, z)))
			{
				return Integer.MIN_VALUE;
			}
			return originY;
		}
		return Integer.MIN_VALUE;
	}

	private static int findFloor(World world, int x, int z)
	{
		int floor = -1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = 5; y <= 100; y++)
		{
			pos.setPos(x, y, z);
			Block block = world.getBlockState(pos).getBlock();
			if (isAutoTerrain(block))
			{
				floor = y;
			}
			else if (floor > 0)
			{
				break;
			}
		}
		return floor;
	}

	private static int findCeiling(World world, int x, int z)
	{
		int ceiling = -1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = 124; y >= 28; y--)
		{
			pos.setPos(x, y, z);
			Block block = world.getBlockState(pos).getBlock();
			if (isAutoTerrain(block))
			{
				ceiling = y;
			}
			else if (ceiling > 0)
			{
				break;
			}
		}
		return ceiling;
	}

	private static int findLavaSurface(World world, int x, int z)
	{
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = 35; y >= 5; y--)
		{
			pos.setPos(x, y, z);
			IBlockState state = world.getBlockState(pos);
			if (state.getMaterial().isLiquid())
			{
				return y;
			}
		}
		return -1;
	}

	private static boolean isAutoTerrain(Block block)
	{
		return TerrainShaper.isNaturalTerrain(block);
	}

	private static String biomeIdAt(World world, int x, int y, int z)
	{
		NetherBiome biome = BNWorldGenerator.getBiome(world, new BlockPos(x, y, z));
		if (biome == null)
		{
			return null;
		}
		for (Map.Entry<String, NetherBiome> entry : BiomeRegister.BIOME_REGISTRY.entrySet())
		{
			if (entry.getValue() == biome)
			{
				return entry.getKey();
			}
		}
		return null;
	}

	private static long cellSeed(long worldSeed, int salt, int gx, int gz)
	{
		long h = worldSeed ^ ((long) salt * 0x9E3779B97F4A7C15L);
		h ^= (long) gx * 0xBF58476D1CE4E5B9L;
		h ^= (long) gz * 0x94D049BB133111EBL;
		h ^= (h >>> 30) * 0xBF58476D1CE4E5B9L;
		return h;
	}

	public void load(World world)
	{
		active.clear();
		File file = new File(getSavePath(world));
		if (!file.exists())
		{
			return;
		}
		try (FileInputStream in = new FileInputStream(file))
		{
			NBTTagCompound root = CompressedStreamTools.readCompressed(in);
			NBTTagList list = root.getTagList("structures", 10);
			for (int i = 0; i < list.tagCount(); i++)
			{
				NBTTagCompound tag = list.getCompoundTagAt(i);
				String name = tag.getString("name");
				Rotation rotation = Rotation.values()[Math.max(0, Math.min(3, tag.getInteger("rotation")))];
				int[] center = tag.getIntArray("center");
				if (center.length < 3)
				{
					continue;
				}
				StructureNBT nbt = getTemplate(name);
				if (nbt == null || !nbt.hasTemplate())
				{
					continue;
				}
				PlacedStructure structure = new PlacedStructure(name, nbt, rotation,
						new BlockPos(center[0], center[1], center[2]), tag.getBoolean("keep_air"));
				int[] placed = tag.getIntArray("placed");
				for (int j = 0; j + 1 < placed.length; j += 2)
				{
					structure.markPlaced(placed[j], placed[j + 1]);
				}
				if (!structure.isComplete())
				{
					active.add(structure);
				}
			}
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}

	public void save(World world)
	{
		File file = new File(getSavePath(world));
		File parent = file.getParentFile();
		if (parent != null && !parent.exists())
		{
			parent.mkdirs();
		}
		NBTTagCompound root = new NBTTagCompound();
		NBTTagList list = new NBTTagList();
		for (PlacedStructure structure : active)
		{
			NBTTagCompound tag = new NBTTagCompound();
			tag.setString("name", structure.templateName);
			tag.setInteger("rotation", structure.rotation.ordinal());
			tag.setIntArray("center", new int[] {
					structure.center.getX(), structure.center.getY(), structure.center.getZ()
			});
			tag.setBoolean("keep_air", structure.keepAir);
			int[] placed = new int[structure.placedChunks.size() * 2];
			int index = 0;
			for (Long key : structure.placedChunks)
			{
				placed[index++] = (int) (long) key;
				placed[index++] = (int) (long) (key >> 32);
			}
			tag.setIntArray("placed", placed);
			list.appendTag(tag);
		}
		root.setTag("structures", list);
		try (FileOutputStream out = new FileOutputStream(file))
		{
			CompressedStreamTools.writeCompressed(root, out);
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}

	private static String getSavePath(World world)
	{
		return world.getSaveHandler().getWorldDirectory().getAbsolutePath() + "/data/bn_structures.nbt";
	}
}
