package paulevs.betternether.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import paulevs.betternether.blocks.BlocksRegister;
import paulevs.betternether.config.ConfigLoader;
import paulevs.betternether.blocks.FunctionalBlocksRegister;
import paulevs.betternether.blocks.PlantsBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.noise.OpenSimplexNoise;

/**
 * High-version lava pits, magma blobs, flooded pits, lava swamps/terraces and the
 * Gloomwood MegaLavaLake (port of MegaLavaLakeStructure + LavaLakePiece).
 */
public final class LavaFeatures
{
	private static final IBlockState LAVA = Blocks.LAVA.getDefaultState();
	private static final IBlockState MAGMA = Blocks.MAGMA.getDefaultState();
	private static final IBlockState NETHERRACK = Blocks.NETHERRACK.getDefaultState();
	private static final IBlockState BASALT = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("retrofuturenetherupdate", "basalt")) != null ? net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation("retrofuturenetherupdate", "basalt")).getDefaultState() : Blocks.NETHERRACK.getDefaultState();
	private static final IBlockState AIR = Blocks.AIR.getDefaultState();
	private static final IBlockState SOUL_SAND = Blocks.SOUL_SAND.getDefaultState();
	private static final IBlockState MOLTEN = FunctionalBlocksRegister.MOLTEN_GLOOMSCULK.getDefaultState();
	private static final IBlockState VEINED = FunctionalBlocksRegister.VEINED_GLOOMSCULK.getDefaultState();
	private static final IBlockState BLEACHED = FunctionalBlocksRegister.BLEACHED_GLOOMSCULK.getDefaultState();

	// MegaLavaLake placement (high version random_spread: spacing 24, separation 8, salt 353194681)
	private static final int LAKE_SPACING = 24;
	private static final int LAKE_SEPARATION = 8;
	private static final long LAKE_SALT = 353194681L;
	private static final int MIN_RADIUS = 10;
	private static final int MAX_RADIUS = 18;
	private static final int MIN_DEPTH = 3;
	private static final int MAX_DEPTH = 6;
	private static final double RIM_PROBE_REACH = 1.3D;
	private static final int MAX_RIM_DROP = 8;

	// LavaLakePiece constants
	private static final int SHORE_WIDTH = 8;
	private static final double APRON = 0.4D;
	private static final int APRON_FILL_DEPTH = 8;
	private static final int BED_SHELL = 3;
	private static final int HEADROOM = 5;
	private static final double OUTLINE_WOBBLE = 0.18D;
	private static final double MOLTEN_AT_WATER = 0.20D;
	private static final double MOLTEN_FADE = 0.40D;
	private static final double SCULK_PATCH_THRESHOLD = 0.305D;
	private static final double MAX_FLOWER_SHARE = 0.3D;

	private LavaFeatures() {}

	// ------------------------------------------------------------------
	// Mega lava lake
	// ------------------------------------------------------------------

	private static final class Lake
	{
		final int centerX;
		final int centerY;
		final int centerZ;
		final int radius;
		final int depth;
		final int seed;
		final OpenSimplexNoise noise;
		final double[] lobeX;
		final double[] lobeZ;
		final double[] lobeR;

		Lake(int centerX, int centerY, int centerZ, int radius, int depth, int seed)
		{
			this.centerX = centerX;
			this.centerY = centerY;
			this.centerZ = centerZ;
			this.radius = radius;
			this.depth = depth;
			this.seed = seed;
			this.noise = new OpenSimplexNoise(seed);
			Random random = new Random(seed);
			double angle = random.nextDouble() * Math.PI * 2D;
			int count = random.nextBoolean() ? 3 : 2;
			this.lobeX = new double[count];
			this.lobeZ = new double[count];
			this.lobeR = new double[count];
			this.lobeX[0] = 0;
			this.lobeZ[0] = 0;
			this.lobeR[0] = radius;
			double d1 = radius * (0.45D + random.nextDouble() * 0.15D);
			double r1 = radius * (0.55D + random.nextDouble() * 0.15D);
			this.lobeX[1] = Math.cos(angle) * d1;
			this.lobeZ[1] = Math.sin(angle) * d1;
			this.lobeR[1] = r1;
			if (count == 3)
			{
				double a2 = angle + Math.PI * (0.5D + random.nextDouble() * 0.5D);
				double d2 = radius * (0.4D + random.nextDouble() * 0.15D);
				double r2 = radius * (0.45D + random.nextDouble() * 0.15D);
				this.lobeX[2] = Math.cos(a2) * d2;
				this.lobeZ[2] = Math.sin(a2) * d2;
				this.lobeR[2] = r2;
			}
		}

		double reach()
		{
			double max = 0;
			for (int i = 0; i < lobeR.length; i++)
			{
				max = Math.max(max, Math.sqrt(lobeX[i] * lobeX[i] + lobeZ[i] * lobeZ[i]) + lobeR[i]);
			}
			return Math.ceil(max * (1D + OUTLINE_WOBBLE)) + SHORE_WIDTH + 1;
		}

		double[] shapeAt(int x, int z)
		{
			double wobble = noise.eval(x * 0.07D, z * 0.07D) * radius * OUTLINE_WOBBLE;
			double bestT = Double.MAX_VALUE;
			double bestRadius = radius;
			for (int i = 0; i < lobeR.length; i++)
			{
				double dx = x - centerX - lobeX[i];
				double dz = z - centerZ - lobeZ[i];
				double t = (Math.sqrt(dx * dx + dz * dz) - wobble) / lobeR[i];
				if (t < bestT)
				{
					bestT = t;
					bestRadius = lobeR[i];
				}
			}
			return new double[] { bestT, (bestT - 1D) * bestRadius };
		}
	}

	private static Lake getLakeForChunk(World world, int cx, int cz)
	{
		int cellX = Math.floorDiv(cx, LAKE_SPACING);
		int cellZ = Math.floorDiv(cz, LAKE_SPACING);
		for (int ox = -1; ox <= 1; ox++)
		{
			for (int oz = -1; oz <= 1; oz++)
			{
				Random random = new Random(world.getSeed() ^ ((long) (cellX + ox) * 341873128712L)
						^ ((long) (cellZ + oz) * 132897987541L) ^ LAKE_SALT);
				int offsetX = LAKE_SEPARATION + random.nextInt(LAKE_SPACING - LAKE_SEPARATION);
				int offsetZ = LAKE_SEPARATION + random.nextInt(LAKE_SPACING - LAKE_SEPARATION);
				int lakeChunkX = (cellX + ox) * LAKE_SPACING + offsetX;
				int lakeChunkZ = (cellZ + oz) * LAKE_SPACING + offsetZ;
				int radius = MIN_RADIUS + random.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
				int depth = MIN_DEPTH + random.nextInt(MAX_DEPTH - MIN_DEPTH + 1);
				int seed = random.nextInt();
				int centerX = (lakeChunkX << 4) + 8;
				int centerZ = (lakeChunkZ << 4) + 8;
				int surfaceY = findLakeSurface(world, centerX, centerZ);
				if (surfaceY == Integer.MIN_VALUE) continue;
				int reach = (int) (Math.ceil(radius * 1.3D * (1D + OUTLINE_WOBBLE)) + SHORE_WIDTH + 2);
				int minChunkX = (centerX - reach) >> 4;
				int maxChunkX = (centerX + reach) >> 4;
				int minChunkZ = (centerZ - reach) >> 4;
				int maxChunkZ = (centerZ + reach) >> 4;
				if (cx < minChunkX || cx > maxChunkX || cz < minChunkZ || cz > maxChunkZ)
				{
					continue;
				}
				// Only generate in the Gloomwood
				BlockPos probe = new BlockPos(centerX, surfaceY, centerZ);
				if (!"Gloomwood".equals(BNWorldGenerator.getBiome(world, probe).getName()))
				{
					continue;
				}
				if (!checkLakeRim(world, centerX, surfaceY, centerZ, radius))
				{
					continue;
				}
				return new Lake(centerX, surfaceY, centerZ, radius, depth, seed);
			}
		}
		return null;
	}

	private static boolean checkLakeRim(World world, int centerX, int surfaceY, int centerZ, int radius)
	{
		int reach = (int) (radius * RIM_PROBE_REACH);
		int diagonal = (int) (reach * 0.7071F);
		int probeY = surfaceY - MAX_RIM_DROP;
		int[][] columns = new int[][] {
				{ -reach, 0 }, { reach, 0 }, { 0, -reach }, { 0, reach },
				{ -diagonal, -diagonal }, { diagonal, -diagonal },
				{ -diagonal, diagonal }, { diagonal, diagonal }
		};
		BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
		for (int i = 0; i < columns.length; i++)
		{
			int x = centerX + columns[i][0];
			int z = centerZ + columns[i][1];
			probe.setPos(x, probeY, z);
			if (!world.isBlockLoaded(probe))
			{
				continue;
			}
			if (paulevs.betternether.world.WorldUtils.getBlockState(world, probe).getBlock() == Blocks.AIR)
			{
				return false;
			}
		}
		return true;
	}

	private static int findLakeSurface(World world, int x, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int y = 108; y >= 8; y--)
		{
			cursor.setPos(x, y, z);
			IBlockState floor = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor);
			if (!TerrainShaper.isNaturalTerrain(floor.getBlock()) && !floor.getMaterial().isSolid()) continue;
			if (floor.getMaterial() == net.minecraft.block.material.Material.LAVA) continue;
			boolean room = true;
			for (int i = 1; i <= HEADROOM; i++)
			{
				cursor.setPos(x, y + i, z);
				Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
				if (block != Blocks.AIR)
				{
					room = false;
					break;
				}
			}
			if (room) return y;
		}
		return Integer.MIN_VALUE;
	}

	public static void generateMegaLake(World world, int cx, int cz)
	{
		Lake lake = getLakeForChunk(world, cx, cz);
		if (lake == null)
		{
			return;
		}
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int minX = cx << 4;
		int minZ = cz << 4;
		int maxX = minX + 15;
		int maxZ = minZ + 15;
		for (int x = minX; x <= maxX; x++)
		{
			for (int z = minZ; z <= maxZ; z++)
			{
				double[] shape = lake.shapeAt(x, z);
				double t = shape[0];
				double dOut = shape[1];
				if (dOut >= SHORE_WIDTH)
				{
					continue;
				}
				if (overburden(world, cursor, lake, x, z) > HEADROOM)
				{
					continue;
				}
				if (t < 1D)
				{
					carveBowl(world, cursor, lake, x, z, t);
				}
				else
				{
					buildShore(world, cursor, lake, x, z, dOut / SHORE_WIDTH);
				}
			}
		}
	}

	private static int overburden(World world, BlockPos.MutableBlockPos cursor, Lake lake, int x, int z)
	{
		for (int i = 1; i <= HEADROOM + 1; i++)
		{
			cursor.setPos(x, lake.centerY + i, z);
			if (isOpen(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor)))
			{
				return i - 1;
			}
		}
		return HEADROOM + 1;
	}

	private static boolean isOpen(IBlockState state)
	{
		return state.getBlock() == Blocks.AIR || state.getMaterial().isReplaceable();
	}

	private static void carveBowl(World world, BlockPos.MutableBlockPos cursor, Lake lake, int x, int z, double t)
	{
		int surfaceY = lake.centerY;
		int bowl = (int) Math.round(lake.depth * (1D - t * t));
		int bedY = surfaceY - bowl;
		for (int y = surfaceY; y > bedY; y--)
		{
			cursor.setPos(x, y, z);
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, LAVA, 18);
		}
		cursor.setPos(x, bedY, z);
		paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, bowl > 0 ? MAGMA : MOLTEN, 18);
		for (int y = bedY - 1; y >= bedY - BED_SHELL; y--)
		{
			cursor.setPos(x, y, z);
			if (!isOpen(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor)))
			{
				break;
			}
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, NETHERRACK, 18);
		}
		clearAbove(world, cursor, lake, x, z);
	}

	private static void clearAbove(World world, BlockPos.MutableBlockPos cursor, Lake lake, int x, int z)
	{
		for (int y = lake.centerY + 1; y <= lake.centerY + HEADROOM; y++)
		{
			cursor.setPos(x, y, z);
			if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() == Blocks.AIR)
			{
				continue;
			}
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, AIR, 18);
		}
	}

	private static void buildShore(World world, BlockPos.MutableBlockPos cursor, Lake lake, int x, int z, double s)
	{
		Random random = new Random((long) x * 341873128712L ^ (long) z * 132897987541L ^ lake.seed);
		int surfaceY = lake.centerY;
		int groundY;
		if (s < APRON)
		{
			clearAbove(world, cursor, lake, x, z);
			if (!fillDownToGround(world, cursor, x, z, surfaceY))
			{
				return;
			}
			groundY = surfaceY;
		}
		else
		{
			double fade = (s - APRON) / (1D - APRON);
			if (random.nextDouble() < fade)
			{
				return;
			}
			groundY = findSurface(world, cursor, x, z, surfaceY + 3, surfaceY - 3);
			if (groundY == Integer.MIN_VALUE)
			{
				return;
			}
		}

		cursor.setPos(x, groundY, z);
		IBlockState ground = shoreGround(lake, x, z, s);
		paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, ground, 18);
		if (random.nextDouble() < 1D - 0.75D * s)
		{
			vegetate(world, cursor, random, s, ground);
		}
	}

	private static boolean fillDownToGround(World world, BlockPos.MutableBlockPos cursor, int x, int z, int fromY)
	{
		int groundY = Integer.MIN_VALUE;
		for (int y = fromY - 1; y >= fromY - APRON_FILL_DEPTH; y--)
		{
			cursor.setPos(x, y, z);
			IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor);
			if (!isOpen(state) && state.getMaterial().isSolid())
			{
				groundY = y;
				break;
			}
		}
		if (groundY == Integer.MIN_VALUE)
		{
			return false;
		}
		for (int y = fromY - 2; y > groundY; y--)
		{
			cursor.setPos(x, y, z);
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, NETHERRACK, 18);
		}
		if (fromY - 1 > groundY)
		{
			cursor.setPos(x, fromY - 1, z);
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, VEINED, 18);
		}
		return true;
	}

	private static int findSurface(World world, BlockPos.MutableBlockPos cursor, int x, int z, int topY, int bottomY)
	{
		for (int y = topY; y >= bottomY; y--)
		{
			cursor.setPos(x, y, z);
			IBlockState state = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor);
			if (!isOpen(state) && state.getMaterial().isSolid())
			{
				return y;
			}
		}
		return Integer.MIN_VALUE;
	}

	private static IBlockState shoreGround(Lake lake, int x, int z, double s)
	{
		double heat = lake.noise.eval(x * 0.09D, z * 0.09D, 60D);
		if (heat > MOLTEN_AT_WATER + s * MOLTEN_FADE)
		{
			return MOLTEN;
		}
		return lake.noise.eval(x * 0.12D, z * 0.12D, -60D) > SCULK_PATCH_THRESHOLD ? VEINED : BLEACHED;
	}

	private static void vegetate(World world, BlockPos.MutableBlockPos ground, Random random, double s, IBlockState groundState)
	{
		BlockPos above = ground.up();
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, above).getBlock() != Blocks.AIR)
		{
			return;
		}
		if (random.nextInt(20) == 0)
		{
			int height = 2 + random.nextInt(3);
			boolean clear = true;
			for (int i = 0; i < height; i++)
			{
				if (paulevs.betternether.world.WorldUtils.getBlockState(world, above.up(i)).getBlock() != Blocks.AIR)
				{
					clear = false;
					break;
				}
			}
			if (clear)
			{
				IBlockState stalk = VinesPlantsBlocksRegister.GLOOMWISP_VINE.getDefaultState();
				for (int i = 0; i < height; i++)
				{
					paulevs.betternether.world.WorldUtils.setBlockState(world, above.up(i), stalk, 18);
				}
				return;
			}
		}
		IBlockState plant;
		if (random.nextDouble() < MAX_FLOWER_SHARE * (1D - s))
		{
			plant = BlocksRegister.BLOCK_MAGMA_FLOWER.getDefaultState();
		}
		else
		{
			plant = (groundState == BLEACHED ? PlantsBlocksRegister.PALE_GLOOMGRASS
					: PlantsBlocksRegister.GLOOMGRASS).getDefaultState();
		}
		paulevs.betternether.world.WorldUtils.setBlockState(world, above, plant, 18);
	}

	// ------------------------------------------------------------------
	// Lava pits / magma blobs / flooded deltas / swamps / terraces
	// ------------------------------------------------------------------

	public static void placeLavaFeature(String id, World world, int x, int y, int z, Random random)
	{
		if ("flooded_lava_pit".equals(id))
		{
			placeFloodedPit(world, x, y, z, random);
		}
		else if ("lava_pits_sparse".equals(id) || "lava_pits_dense".equals(id)
				|| "lava_swamp".equals(id) || "lava_terrace".equals(id))
		{
			placeBasinLava(world, x, y, z);
		}
		else if ("magma_blob".equals(id))
		{
			placeMagmaBlob(world, x, y, z, random, 2 + random.nextInt(2));
		}
		else if ("molten_gloomsculk".equals(id))
		{
			placeMoltenPatch(world, x, y, z, random, 2 + random.nextInt(2));
		}
		else if ("molten_gloomsculk_near_lava".equals(id))
		{
			placeMoltenNearLava(world, x, y, z, random);
		}
	}

	private static boolean isGroundOrLava(Block b)
	{
		return b == Blocks.LAVA || b == Blocks.FLOWING_LAVA || b == Blocks.NETHERRACK
				|| b == Blocks.SOUL_SAND || b == Blocks.GRAVEL || b == Blocks.MAGMA
				|| TerrainShaper.isNaturalTerrain(b) || ConfigLoader.isGenTerrain(b);
	}

	private static boolean isBasin(World world, int x, int y, int z)
	{
		BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
		for (EnumFacing dir : EnumFacing.HORIZONTALS)
		{
			probe.setPos(x + dir.getXOffset(), y, z + dir.getZOffset());
			if (!isGroundOrLava(paulevs.betternether.world.WorldUtils.getBlockState(world, probe).getBlock()))
			{
				return false;
			}
		}
		for (EnumFacing dir : EnumFacing.HORIZONTALS)
		{
			boolean found = false;
			for (int d = 1; d <= 3; d++)
			{
				probe.setPos(x + dir.getXOffset() * d, y + 1, z + dir.getZOffset() * d);
				if (isGroundOrLava(paulevs.betternether.world.WorldUtils.getBlockState(world, probe).getBlock()))
				{
					found = true;
					break;
				}
			}
			if (!found) return false;
		}
		return true;
	}

	private static void placeBasinLava(World world, int x, int y, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int floorY = findGround(world, cursor, x, y, z);
		if (floorY == Integer.MIN_VALUE) return;
		placeBasinLavaAtFloor(world, x, floorY, z);
	}

	public static void placeBasinLavaAtFloor(World world, int x, int floorY, int z)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		cursor.setPos(x, floorY, z);
		Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
		if (!TerrainShaper.isNaturalTerrain(block)) return;
		cursor.setPos(x, floorY + 1, z);
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() != Blocks.AIR) return;
		if (!isBasin(world, x, floorY, z)) return;
		cursor.setPos(x, floorY, z);
		paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, LAVA, 18);
	}

	private static void placeFloodedPit(World world, int x, int y, int z, Random random)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		int floorY = findGround(world, cursor, x, y, z);
		if (floorY == Integer.MIN_VALUE) return;
		placeFloodedPitAtFloor(world, x, floorY, z, random);
	}

	public static void placeFloodedPitAtFloor(World world, int x, int floorY, int z, Random random)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		cursor.setPos(x, floorY, z);
		Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
		if (block == Blocks.LAVA || !TerrainShaper.isNaturalTerrain(block)) return;
		int length = 1 + random.nextInt(3);
		for (int i = 1; i <= length; i++)
		{
			cursor.setPos(x, floorY - i, z);
			Block below = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
			if (TerrainShaper.isNaturalTerrain(below) || below == Blocks.LAVA)
			{
				paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, BASALT, 18);
			}
		}
		cursor.setPos(x, floorY + 1, z);
		if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() != Blocks.AIR) return;
		cursor.setPos(x, floorY, z);
		if (isBasin(world, x, floorY, z))
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, LAVA, 18);
		}
		else
		{
			paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, random.nextBoolean() ? BASALT : AIR, 18);
		}
	}

	private static void carvePit(World world, int x, int y, int z, Random random, int radius, int depth, boolean rim)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				double d = Math.sqrt(dx * dx + dz * dz) / radius;
				if (d > 1D)
				{
					continue;
				}
				int wx = x + dx;
				int wz = z + dz;
				int floorY = findGround(world, cursor, wx, y, wz);
				if (floorY == Integer.MIN_VALUE)
				{
					continue;
				}
				int pitDepth = (int) Math.round(depth * (1D - d * d));
				for (int i = 0; i < pitDepth; i++)
				{
					cursor.setPos(wx, floorY - i, wz);
					if (TerrainShaper.isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, LAVA, 18);
					}
				}
				if (rim && d > 0.65D)
				{
					cursor.setPos(wx, floorY + 1, wz);
					if (paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock() == Blocks.AIR)
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, SOUL_SAND, 18);
					}
				}
			}
		}
	}

	private static void carveTerrace(World world, int x, int y, int z, Random random, int radius)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				double d = Math.sqrt(dx * dx + dz * dz) / radius;
				if (d > 1D)
				{
					continue;
				}
				int wx = x + dx;
				int wz = z + dz;
				int floorY = findGround(world, cursor, wx, y, wz);
				if (floorY == Integer.MIN_VALUE)
				{
					continue;
				}
				int level = d < 0.45D ? 2 : (d < 0.75D ? 1 : 0);
				for (int i = 0; i < level; i++)
				{
					cursor.setPos(wx, floorY - i, wz);
					if (TerrainShaper.isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
					{
						paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, i == 0 ? LAVA : SOUL_SAND, 18);
					}
				}
			}
		}
	}

	private static void placeMagmaBlob(World world, int x, int y, int z, Random random, int radius)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				if (dx * dx + dz * dz > radius * radius)
				{
					continue;
				}
				int wx = x + dx;
				int wz = z + dz;
				int floorY = findGround(world, cursor, wx, y, wz);
				if (floorY == Integer.MIN_VALUE)
				{
					continue;
				}
				cursor.setPos(wx, floorY, wz);
				if (TerrainShaper.isNaturalTerrain(paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock()))
				{
					paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, MAGMA, 18);
				}
			}
		}
	}

	private static void placeMoltenPatch(World world, int x, int y, int z, Random random, int radius)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++)
		{
			for (int dz = -radius; dz <= radius; dz++)
			{
				if (dx * dx + dz * dz > radius * radius)
				{
					continue;
				}
				int wx = x + dx;
				int wz = z + dz;
				int floorY = findGround(world, cursor, wx, y, wz);
				if (floorY == Integer.MIN_VALUE)
				{
					continue;
				}
				cursor.setPos(wx, floorY, wz);
				Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
				if (block == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK
						|| block == FunctionalBlocksRegister.VEINED_GLOOMSCULK
						|| block == Blocks.NETHERRACK)
				{
					paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, MOLTEN, 18);
				}
			}
		}
	}

	private static void placeMoltenNearLava(World world, int x, int y, int z, Random random)
	{
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -3; dx <= 3; dx++)
		{
			for (int dz = -3; dz <= 3; dz++)
			{
				int wx = x + dx;
				int wz = z + dz;
				for (int wy = y - 3; wy <= y + 3; wy++)
				{
					cursor.setPos(wx, wy, wz);
					Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
					if (block == FunctionalBlocksRegister.BLEACHED_GLOOMSCULK
							|| block == FunctionalBlocksRegister.VEINED_GLOOMSCULK)
					{
						if (random.nextInt(4) == 0)
						{
							paulevs.betternether.world.WorldUtils.setBlockState(world, cursor, MOLTEN, 18);
						}
						break;
					}
				}
			}
		}
	}

	private static int findGround(World world, BlockPos.MutableBlockPos cursor, int x, int startY, int z)
	{
		int top = Math.min(124, startY + 4);
		for (int y = top; y >= 5; y--)
		{
			cursor.setPos(x, y, z);
			Block block = paulevs.betternether.world.WorldUtils.getBlockState(world, cursor).getBlock();
			if (TerrainShaper.isNaturalTerrain(block))
			{
				return y;
			}
		}
		return Integer.MIN_VALUE;
	}
}
