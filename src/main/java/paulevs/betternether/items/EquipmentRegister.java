package paulevs.betternether.items;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Tools, armor, consumables, smithing templates and music discs from BetterNether 26.3 (batch 11).
 */
public class EquipmentRegister
{
	private static final List<Item> RENDERS = new ArrayList<Item>();

	public static void register()
	{
		// materials and consumables
		registerItem(new ItemStandart("agave_leaf"));
		registerItem(new ItemStandart("cincinnasite_ingot"));
		registerItem(new ItemStandart("glowstone_pile"));
		registerItem(new ItemStandart("lapis_pile"));
		registerItem(new BNItemFood("agave_medicine", 4, 0.6F, false));
		registerItem(new BNItemFood("herbal_medicine", 6, 0.8F, false));
		registerItem(new BNItemFood("hook_mushroom_cooked", 5, 0.6F, true));
		registerItem(new ItemStandart("bowl_upgrade_smithing_template"));
		registerItem(new ItemStandart("cincinnasite_diamond_upgrade_smithing_template"));
		registerItem(new ItemStandart("flaming_ruby_upgrade_smithing_template"));

		// cincinnasite tools
		registerItem(new BNItemHoe("cincinnasite_hoe", Item.ToolMaterial.IRON));
		registerItem(new BNItemHoe("cincinnasite_hoe_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpade("cincinnasite_shovel", Item.ToolMaterial.IRON));
		registerItem(new BNItemSpade("cincinnasite_shovel_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSword("cincinnasite_sword", Item.ToolMaterial.IRON));
		registerItem(new BNItemSword("cincinnasite_sword_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpear("cincinnasite_spear", Item.ToolMaterial.IRON));
		registerItem(new BNItemSpear("cincinnasite_spear_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemHammer("cincinnasite_hammer", Item.ToolMaterial.IRON));
		registerItem(new BNItemHammer("cincinnasite_hammer_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemExcavator("cincinnasite_excavator", Item.ToolMaterial.IRON));
		registerItem(new BNItemExcavator("cincinnasite_excavator_diamond", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemShears("cincinnasite_shears"));

		// nether ruby tools
		registerItem(new BNItemAxe("nether_ruby_axe", Item.ToolMaterial.DIAMOND, 2048, 1.5F));
		registerItem(new BNItemPickaxe("nether_ruby_pickaxe", Item.ToolMaterial.DIAMOND, 2048, 1.5F));
		registerItem(new BNItemHoe("nether_ruby_hoe", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpade("nether_ruby_shovel", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSword("nether_ruby_sword", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpear("nether_ruby_spear", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemHammer("nether_ruby_hammer", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemExcavator("nether_ruby_excavator", Item.ToolMaterial.DIAMOND));

		// flaming ruby tools
		registerItem(new BNItemAxe("flaming_ruby_axe", Item.ToolMaterial.DIAMOND, 2048, 1.5F));
		registerItem(new BNItemPickaxe("flaming_ruby_pickaxe", Item.ToolMaterial.DIAMOND, 2048, 1.5F));
		registerItem(new BNItemHoe("flaming_ruby_hoe", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpade("flaming_ruby_shovel", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSword("flaming_ruby_sword", Item.ToolMaterial.DIAMOND));
		registerItem(new BNItemSpear("flaming_ruby_spear", Item.ToolMaterial.DIAMOND));

		// armor
		registerArmor("cincinnasite", ItemArmor.ArmorMaterial.IRON, 1);
		registerArmor("nether_ruby", ItemArmor.ArmorMaterial.DIAMOND, 2);
		registerArmor("flaming_ruby", ItemArmor.ArmorMaterial.DIAMOND, 2);

		// music discs
		registerDisc("music_disc_gloom_woods", paulevs.betternether.sounds.SoundRegister.MUSIC_DISC_GLOOM_WOODS);
		registerDisc("music_disc_gloom_wisps", paulevs.betternether.sounds.SoundRegister.MUSIC_DISC_GLOOM_WISPS);
		registerDisc("music_disc_gloomsculk", paulevs.betternether.sounds.SoundRegister.MUSIC_DISC_GLOOMSCULK);

		// spawn eggs matching high-version item names
		registerItem(new BNItemSpawnEgg("spawn_egg_firefly", paulevs.betternether.entities.EntityFirefly.class));
		registerItem(new BNItemSpawnEgg("spawn_egg_flying_pig", paulevs.betternether.entities.EntityFlyingPig.class));
		registerItem(new BNItemSpawnEgg("spawn_egg_hydrogen_jellyfish", paulevs.betternether.entities.EntityHydrogenJellyfish.class));
		registerItem(new BNItemSpawnEgg("spawn_egg_jungle_skeleton", paulevs.betternether.entities.EntityJungleSkeleton.class));
		registerItem(new BNItemSpawnEgg("spawn_egg_naga", paulevs.betternether.entities.EntityNaga.class));
		registerItem(new BNItemSpawnEgg("spawn_egg_skull", paulevs.betternether.entities.EntitySkull.class));
	}

	private static void registerArmor(String prefix, ItemArmor.ArmorMaterial material, int renderIndex)
	{
		registerItem(new BNItemArmor(prefix + "_helmet", material, renderIndex, EntityEquipmentSlot.HEAD));
		registerItem(new BNItemArmor(prefix + "_chestplate", material, renderIndex, EntityEquipmentSlot.CHEST));
		registerItem(new BNItemArmor(prefix + "_leggings", material, renderIndex, EntityEquipmentSlot.LEGS));
		registerItem(new BNItemArmor(prefix + "_boots", material, renderIndex, EntityEquipmentSlot.FEET));
	}

	private static void registerDisc(String name, SoundEvent sound)
	{
		registerItem(new BNItemRecord(name, sound));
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
