package paulevs.betternether.advancements;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.blocks.BlockBNObsidian;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.world.BNWorldGenerator;

@Mod.EventBusSubscriber(modid = "betternether")
public class AdvancementEvents
{
	private static final int COAL_BURN_TICKS = 1600;
	private static final int COAL_BLOCK_BURN_TICKS = 16000;
	private static final ThreadLocal<Boolean> CRYSTAL_FUEL_USED = ThreadLocal.withInitial(() -> Boolean.FALSE);

	static
	{
		BNCriterion.init();
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END || event.player.world.isRemote)
		{
			return;
		}
		EntityPlayer player = event.player;
		if (player.ticksExisted % 20 == 0)
		{
			checkCity(player, player.world);
		}
	}

	private static void checkCity(EntityPlayer player, World world)
	{
		if (player.dimension != -1)
		{
			return;
		}
		if (BNWorldGenerator.isInsideCity(world, player.getPosition()))
		{
			AdvancementHelper.grant(player, "city", "ncity");
		}
	}

	@SubscribeEvent
	public static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event)
	{
		ItemStack stack = event.getItemStack();
		if (stack.isEmpty())
		{
			return;
		}
		Item crystal = Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_CRYSTAL);
		Item geode = Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL);
		int burnTime = 0;
		if (stack.getItem() == crystal)
		{
			burnTime = COAL_BURN_TICKS;
		}
		else if (stack.getItem() == geode)
		{
			burnTime = COAL_BLOCK_BURN_TICKS;
		}
		if (burnTime > 0)
		{
			CRYSTAL_FUEL_USED.set(Boolean.TRUE);
			if (event.getBurnTime() <= 0)
			{
				event.setBurnTime(burnTime);
			}
		}
	}

	@SubscribeEvent
	public static void onWorldTick(TickEvent.WorldTickEvent event)
	{
		if (event.phase == TickEvent.Phase.START)
		{
			CRYSTAL_FUEL_USED.set(Boolean.FALSE);
			return;
		}
		if (event.world.isRemote || !CRYSTAL_FUEL_USED.get().booleanValue())
		{
			return;
		}
		CRYSTAL_FUEL_USED.set(Boolean.FALSE);
		World world = event.world;
		for (TileEntity tile : world.loadedTileEntityList)
		{
			if (!(tile instanceof TileEntityFurnace))
			{
				continue;
			}
			TileEntityFurnace furnace = (TileEntityFurnace) tile;
			int burnTime = furnace.getField(0);
			int itemBurnTime = furnace.getField(1);
			if (burnTime > 0 && burnTime == itemBurnTime)
			{
				BlockPos pos = tile.getPos();
				EntityPlayer player = world.getClosestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8.0D, false);
				if (player instanceof EntityPlayerMP)
				{
					BNCriterion.BURNED_GLOOMSCULK_CRYSTAL.trigger((EntityPlayerMP) player);
				}
			}
		}
	}

	@SubscribeEvent
	public static void onFluidPlace(BlockEvent.FluidPlaceBlockEvent event)
	{
		if (event.getNewState().getBlock() != Blocks.OBSIDIAN)
		{
			return;
		}
		World world = event.getWorld();
		BlockPos pos = event.getPos();
		IBlockState below = world.getBlockState(pos.down());
		if (below.getBlock() == Blocks.SOUL_SAND || isSoulSoil(below))
		{
			event.setNewState(BuildingBlocksRegister.BLUE_OBSIDIAN.getDefaultState());
			AxisAlignedBB box = new AxisAlignedBB(pos).grow(10.0D, 5.0D, 10.0D);
			for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class, box))
			{
				if (player instanceof EntityPlayerMP)
				{
					BNCriterion.BREW_BLUE.trigger((EntityPlayerMP) player);
				}
			}
		}
	}

	private static boolean isSoulSoil(IBlockState state)
	{
		return "soul_soil".equals(state.getBlock().getRegistryName() != null ? state.getBlock().getRegistryName().getPath() : "");
	}

	@SubscribeEvent
	public static void onEntityJoin(EntityJoinWorldEvent event)
	{
		if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityLightningBolt))
		{
			return;
		}
		World world = event.getWorld();
		BlockPos strike = new BlockPos(event.getEntity());
		Block crying = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("retrofuturenetherupdate", "crying_obsidian"));
		if (crying == null)
		{
			crying = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("retrofuturecore", "crying_obsidian"));
		}
		for (BlockPos rod : BlockPos.getAllInBox(strike.add(-3, -3, -3), strike.add(3, 3, 3)))
		{
			if (!(world.getBlockState(rod).getBlock() instanceof com.canoestudio.retrofuturelushcave.copper.BlockLightningRod))
			{
				continue;
			}
			for (EnumFacing facing : EnumFacing.values())
			{
				BlockPos pos = rod.offset(facing);
				IBlockState state = world.getBlockState(pos);
				if (state.getBlock() == Blocks.OBSIDIAN && crying != null)
				{
					BlockBNObsidian.convertByLightning(world, pos, crying);
				}
				else if (crying != null && state.getBlock() == crying)
				{
					BlockBNObsidian.convertByLightning(world, pos, BuildingBlocksRegister.WEEPING_OBSIDIAN);
				}
				else if (state.getBlock() == BuildingBlocksRegister.BLUE_OBSIDIAN)
				{
					BlockBNObsidian.convertByLightning(world, pos, BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN);
				}
				else if (state.getBlock() == BuildingBlocksRegister.BLUE_CRYING_OBSIDIAN)
				{
					BlockBNObsidian.convertByLightning(world, pos, BuildingBlocksRegister.BLUE_WEEPING_OBSIDIAN);
				}
			}
		}
	}
}
