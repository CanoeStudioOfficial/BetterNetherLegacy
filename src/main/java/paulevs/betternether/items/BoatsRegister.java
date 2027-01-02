package paulevs.betternether.items;

import java.util.ArrayList;
import java.util.List;

import com.canoestudio.retrofuturecore.api.BoatItem;
import com.canoestudio.retrofuturecore.boat.BoatWood;
import com.canoestudio.retrofuturecore.boat.EntityWoodBoat;
import com.canoestudio.retrofuturecore.boat.ItemWoodBoat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.WoodsBlocksRegister;
import paulevs.betternether.compat.ModernCompat;

/**
 * Boats and chest boats ported from BetterNether 26.3 using RetroFutureCore boat entities (batch 14).
 */
public class BoatsRegister
{
	private static final String[] BOAT_WOODS = {
			"anchor_tree", "crimson", "gloomwood", "mushroom_fir", "nether_mushroom", "nether_reed",
			"nether_sakura", "rubeus", "stalagnate", "warped", "wart", "willow"
	};

	private static final List<Item> RENDERS = new ArrayList<Item>();

	private static final IBehaviorDispenseItem DISPENSE_BOAT = new BehaviorDefaultDispenseItem()
	{
		@Override
		protected ItemStack dispenseStack(IBlockSource source, ItemStack stack)
		{
			if (!BoatItem.isBoat(stack))
			{
				return super.dispenseStack(source, stack);
			}
			ItemWoodBoat item = (ItemWoodBoat) stack.getItem();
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
			EntityWoodBoat boat = item.create(world, x, y, z, facing.getHorizontalAngle());
			if (!world.isRemote)
			{
				world.spawnEntity(boat);
			}
			stack.shrink(1);
			return stack;
		}
	};

	public static void register()
	{
		RegistryEvent.Register<Item> event = ModernCompat.registerEvent(ForgeRegistries.ITEMS);
		for (final String wood : BOAT_WOODS)
		{
			boolean raft = "nether_reed".equals(wood);
			BoatWood boatWood = BoatWood.register(new ResourceLocation("betternether", wood), () -> {
				WoodsBlocksRegister.WoodBundle bundle = WoodsBlocksRegister.WOODS.get(wood);
				if (bundle != null && bundle.planks != null)
				{
					return new ItemStack(bundle.planks);
				}
				Block planks = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", wood + "_planks"));
				if (planks != null && planks != Blocks.AIR)
				{
					return new ItemStack(planks);
				}
				Block rfPlanks = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("retrofuturecore", wood + "_planks"));
				if (rfPlanks != null && rfPlanks != Blocks.AIR)
				{
					return new ItemStack(rfPlanks);
				}
				return new ItemStack(Blocks.PLANKS, 1, 2);
			}, raft);

			String boatSuffix = raft ? "raft" : "boat";
			String boatName = wood + "_" + boatSuffix;
			String chestName = wood + "_chest_" + boatSuffix;

			boatWood.setTextures(
					new ResourceLocation("betternether", "textures/entity/boat/" + boatName + ".png"),
					new ResourceLocation("betternether", "textures/entity/chest_boat/" + chestName + ".png"));

			ItemWoodBoat boat = BoatItem.register(event, new ResourceLocation(BetterNether.MODID, boatName), boatWood, false);
			if (boat != null)
			{
				boat.setTranslationKey(boatName);
				boat.setCreativeTab(BetterNether.BN_TAB);
				boatWood.setBoatItem(boat);
				RENDERS.add(boat);
				BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(boat, DISPENSE_BOAT);
			}

			ItemWoodBoat chestBoat = BoatItem.register(event, new ResourceLocation(BetterNether.MODID, chestName), boatWood, true);
			if (chestBoat != null)
			{
				chestBoat.setTranslationKey(chestName);
				chestBoat.setCreativeTab(BetterNether.BN_TAB);
				boatWood.setChestBoatItem(chestBoat);
				RENDERS.add(chestBoat);
				BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(chestBoat, DISPENSE_BOAT);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	public static void registerRender()
	{
		for (Item item : RENDERS)
		{
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
			}
		}
	}
}
