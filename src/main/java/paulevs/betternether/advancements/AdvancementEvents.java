package paulevs.betternether.advancements;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import paulevs.betternether.blocks.BlockBNObsidian;
import paulevs.betternether.blocks.BuildingBlocksRegister;
import paulevs.betternether.blocks.VinesPlantsBlocksRegister;
import paulevs.betternether.sounds.SoundRegister;
import paulevs.betternether.world.BNWorldGenerator;

@Mod.EventBusSubscriber(modid = "betternether")
public class AdvancementEvents
{
	private static final Map<UUID, Long> LAST_WISP = new HashMap<UUID, Long>();

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END || event.player.world.isRemote)
		{
			return;
		}
		EntityPlayer player = event.player;
		World world = player.world;
		long time = world.getTotalWorldTime();

		if (player.ticksExisted % 20 == 0)
		{
			checkCity(player, world);
			checkCrystalFuel(player, world);
		}
		checkWisp(player, world, time);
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

	private static void checkCrystalFuel(EntityPlayer player, World world)
	{
		Item crystal = Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_CRYSTAL);
		Item geode = Item.getItemFromBlock(VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL);
		BlockPos center = player.getPosition();
		for (BlockPos pos : BlockPos.getAllInBox(center.add(-8, -4, -8), center.add(8, 4, 8)))
		{
			TileEntity tile = world.getTileEntity(pos);
			if (!(tile instanceof TileEntityFurnace))
			{
				continue;
			}
			TileEntityFurnace furnace = (TileEntityFurnace) tile;
			if (!furnace.isBurning())
			{
				continue;
			}
			ItemStack fuel = furnace.getStackInSlot(1);
			if (!fuel.isEmpty() && (fuel.getItem() == crystal || fuel.getItem() == geode))
			{
				AdvancementHelper.grant(player, "burned_gloomsculk_crystal", "burned_crystal");
				return;
			}
		}
	}

	private static void checkWisp(EntityPlayer player, World world, long time)
	{
		if (player.motionX * player.motionX + player.motionZ * player.motionZ < 0.001D)
		{
			return;
		}
		UUID id = player.getUniqueID();
		Long last = LAST_WISP.get(id);
		if (last != null && time - last < 20L)
		{
			return;
		}
		AxisAlignedBB box = player.getEntityBoundingBox().grow(0.15D, 0.0D, 0.15D);
		BlockPos min = new BlockPos(Math.floor(box.minX), Math.floor(box.minY), Math.floor(box.minZ));
		BlockPos max = new BlockPos(Math.floor(box.maxX), Math.floor(box.maxY), Math.floor(box.maxZ));
		for (BlockPos pos : BlockPos.getAllInBox(min, max))
		{
			if (world.getBlockState(pos).getBlock() != VinesPlantsBlocksRegister.GLOOMWISP_VINE)
			{
				continue;
			}
			LAST_WISP.put(id, time);
			disturbWisp(player, world, pos);
			return;
		}
	}

	private static void disturbWisp(EntityPlayer player, World world, BlockPos pos)
	{
		AdvancementHelper.grant(player, "disturbed_wisp", "disturbed_wisp");
		if (player.getRNG().nextFloat() < 0.35F)
		{
			world.playSound(null, pos, SoundRegister.BLOCK_GLOOMWISP_CHIME, SoundCategory.BLOCKS, 0.35F, 0.75F + player.getRNG().nextFloat() * 0.6F);
		}
		if (player.getRNG().nextInt(14) == 0)
		{
			BlockPos top = pos.up();
			for (int i = 0; i < 8 && world.getBlockState(top).getBlock() == VinesPlantsBlocksRegister.GLOOMWISP_VINE; i++)
			{
				top = top.up();
			}
			int count = 2 + player.getRNG().nextInt(3);
			for (int i = 0; i < count; i++)
			{
				double dx = top.getX() + 0.5D + (player.getRNG().nextDouble() - 0.5D) * 0.7D;
				double dy = top.getY() + 0.4D + player.getRNG().nextDouble() * 0.5D;
				double dz = top.getZ() + 0.5D + (player.getRNG().nextDouble() - 0.5D) * 0.7D;
				world.spawnEntity(new EntityXPOrb(world, dx, dy, dz, 1));
			}
			world.playSound(null, top, SoundRegister.BLOCK_GLOOMWISP_BOON, SoundCategory.BLOCKS, 0.45F, 0.8F + player.getRNG().nextFloat() * 0.4F);
			AdvancementHelper.grant(player, "wisp_shed_experience", "wisp_shed_experience");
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
				AdvancementHelper.grant(player, "blue_obsidian", "completed");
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
		if (event.getWorld().isRemote || !(event.getEntity() instanceof net.minecraft.entity.effect.EntityLightningBolt))
		{
			return;
		}
		World world = event.getWorld();
		BlockPos strike = new BlockPos(event.getEntity());
		Block crying = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(
				new net.minecraft.util.ResourceLocation("retrofuturenetherupdate", "crying_obsidian"));
		if (crying == null)
		{
			crying = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(
					new net.minecraft.util.ResourceLocation("retrofuturecore", "crying_obsidian"));
		}
		for (BlockPos rod : BlockPos.getAllInBox(strike.add(-3, -3, -3), strike.add(3, 3, 3)))
		{
			if (!(world.getBlockState(rod).getBlock() instanceof com.canoestudio.retrofuturelushcave.copper.BlockLightningRod))
			{
				continue;
			}
			for (net.minecraft.util.EnumFacing facing : net.minecraft.util.EnumFacing.values())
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
			}
		}
	}
}
