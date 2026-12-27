package paulevs.betternether.items;

import java.util.ArrayList;
import java.util.List;

import com.canoestudio.retrofuturecore.boat.BoatWood;
import com.canoestudio.retrofuturecore.boat.ItemWoodBoat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.blocks.WoodsBlocksRegister;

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

	public static void register()
	{
		for (final String wood : BOAT_WOODS)
		{
			boolean raft = "nether_reed".equals(wood);
			BoatWood boatWood = BoatWood.register(new ResourceLocation("betternether", wood), () -> {
				WoodsBlocksRegister.WoodBundle bundle = WoodsBlocksRegister.WOODS.get(wood);
				return bundle != null ? new ItemStack(bundle.planks) : new ItemStack(Blocks.PLANKS, 1, 2);
			}, raft);

			String boatSuffix = raft ? "raft" : "boat";
			String boatName = wood + "_" + boatSuffix;
			String chestName = wood + "_chest_" + boatSuffix;

			boatWood.setTextures(
					new ResourceLocation("betternether", "textures/entity/boat/" + boatName + ".png"),
					new ResourceLocation("betternether", "textures/entity/chest_boat/" + chestName + ".png"));

			Item boat = new ItemWoodBoat(boatWood, false)
					.setRegistryName(boatName)
					.setTranslationKey(boatName)
					.setCreativeTab(BetterNether.BN_TAB);
			boatWood.setBoatItem(boat);
			registerItem(boat);

			Item chestBoat = new ItemWoodBoat(boatWood, true)
					.setRegistryName(chestName)
					.setTranslationKey(chestName)
					.setCreativeTab(BetterNether.BN_TAB);
			boatWood.setChestBoatItem(chestBoat);
			registerItem(chestBoat);
		}
	}

	private static void registerItem(Item item)
	{
		ForgeRegistries.ITEMS.register(item);
		RENDERS.add(item);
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
