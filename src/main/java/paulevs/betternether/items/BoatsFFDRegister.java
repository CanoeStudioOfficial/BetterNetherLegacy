package paulevs.betternether.items;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.client.RenderBHBBoatFFD;
import paulevs.betternether.entities.EntityBHBBoatFFD;

/**
 * FFD 路径的 BN 船只注册：不依赖 RetroFutureCore 的 BoatWood/ItemWoodBoat。
 */
public final class BoatsFFDRegister
{
	public static final String[] BOAT_WOODS = {
			"anchor_tree", "crimson", "gloomwood", "mushroom_fir", "nether_mushroom", "nether_reed",
			"nether_sakura", "rubeus", "stalagnate", "warped", "wart", "willow"
	};

	private static final Map<String, Item> ITEMS = new HashMap<String, Item>();
	private static final List<Item> RENDERS = new ArrayList<Item>();

	private static final IBehaviorDispenseItem DISPENSE_BOAT = new BehaviorDefaultDispenseItem()
	{
		@Override
		protected ItemStack dispenseStack(IBlockSource source, ItemStack stack)
		{
			if (!(stack.getItem() instanceof ItemBHBBoatFFD))
			{
				return super.dispenseStack(source, stack);
			}
			ItemBHBBoatFFD item = (ItemBHBBoatFFD) stack.getItem();
			EnumFacing facing = source.getBlockState().getValue(BlockDispenser.FACING);
			BlockPos target = source.getBlockPos().offset(facing);
			World world = source.getWorld();
			double yOffset;
			if (world.getBlockState(target).getMaterial() == Material.WATER)
			{
				yOffset = 1.0D;
			}
			else if (world.isAirBlock(target) && world.getBlockState(target.down()).getMaterial() == Material.WATER)
			{
				yOffset = 0.0D;
			}
			else
			{
				return super.dispenseStack(source, stack);
			}
			double x = source.getX() + facing.getXOffset() * 1.25D;
			double y = source.getY() + facing.getYOffset() * 1.125D + yOffset;
			double z = source.getZ() + facing.getZOffset() * 1.25D;
			EntityBHBBoatFFD boat = new EntityBHBBoatFFD(world, item.getWood(), item.hasChest());
			boat.setPosition(x, y, z);
			boat.rotationYaw = facing.getHorizontalAngle();
			if (!world.isRemote)
			{
				world.spawnEntity(boat);
			}
			stack.shrink(1);
			return stack;
		}
	};

	private BoatsFFDRegister() {}

	public static void register()
	{
		if (!ITEMS.isEmpty())
		{
			return;
		}
		EntityRegistry.registerModEntity(new ResourceLocation("betternether", "boat"), EntityBHBBoatFFD.class,
				"betternether.boat", 5000, BetterNether.getMod(), 64, 1, true);
		for (String wood : BOAT_WOODS)
		{
			boolean raft = "nether_reed".equals(wood);
			String suffix = raft ? "raft" : "boat";
			String boatName = wood + "_" + suffix;
			String chestName = wood + "_chest_" + suffix;
			Item boat = new ItemBHBBoatFFD(wood, false).setRegistryName(boatName).setTranslationKey(boatName);
			Item chest = new ItemBHBBoatFFD(wood, true).setRegistryName(chestName).setTranslationKey(chestName);
			ForgeRegistries.ITEMS.register(boat);
			ForgeRegistries.ITEMS.register(chest);
			ITEMS.put(key(wood, false), boat);
			ITEMS.put(key(wood, true), chest);
			BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(boat, DISPENSE_BOAT);
			BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(chest, DISPENSE_BOAT);
			RENDERS.add(boat);
			RENDERS.add(chest);
		}
	}

	private static String key(String wood, boolean chest)
	{
		return wood + (chest ? ":chest" : "");
	}

	public static Item getItem(String wood, boolean chest)
	{
		return ITEMS.get(key(wood, chest));
	}

	public static boolean isRaft(String wood)
	{
		return "nether_reed".equals(wood);
	}

	@SideOnly(Side.CLIENT)
	public static void registerRender()
	{
		RenderingRegistry.registerEntityRenderingHandler(EntityBHBBoatFFD.class, new IRenderFactory<EntityBHBBoatFFD>()
		{
			@Override
			public Render<? super EntityBHBBoatFFD> createRenderFor(RenderManager manager)
			{
				return new RenderBHBBoatFFD(manager);
			}
		});
		for (Item item : RENDERS)
		{
			if (item != null && item != net.minecraft.init.Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0,
						new ModelResourceLocation(item.getRegistryName(), "inventory"));
			}
		}
	}
}
