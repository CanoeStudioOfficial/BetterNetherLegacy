package paulevs.betternether.items;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.client.SpearHeldModel;

/**
 * Tools, armor, consumables, smithing templates and music discs from BetterNether 26.3 (batch 11).
 */
public class EquipmentRegister
{
	private static final List<Item> RENDERS = new ArrayList<Item>();

	public static void register()
	{
		setupRepairMaterials();

		// materials and consumables
		registerItem(new ItemStandart("agave_leaf"));
		registerItem(new ItemStandart("cincinnasite_ingot"));
		registerItem(new ItemStandart("glowstone_pile"));
		registerItem(new ItemStandart("lapis_pile"));
		registerItem(new ItemMedicine("agave_medicine", 40, 2));
		registerItem(new ItemMedicine("herbal_medicine", 10, 5));
		registerItem(new BNItemFood("hook_mushroom_cooked", 4, 0.4F, true));
		if (paulevs.betternether.compat.ModernCompat.hasModernProvider())
		{
			// Smithing templates are a high-version vanilla feature supplied by RetroFuture
			// or Farmer's Future Delight (mutually exclusive backport providers).
			registerItem(new ItemBNSmithingTemplate("bowl_upgrade_smithing_template", "bowl_upgrade"));
			registerItem(new ItemBNSmithingTemplate("cincinnasite_diamond_upgrade_smithing_template", "cincinnasite_diamond_upgrade"));
			registerItem(new ItemBNSmithingTemplate("flaming_ruby_upgrade_smithing_template", "flaming_ruby_upgrade"));
		}

		// cincinnasite tools
		registerItem(new BNItemHoe("cincinnasite_hoe", BNToolMaterials.CINCINNASITE));
		registerItem(new BNItemHoe("cincinnasite_hoe_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		registerItem(new BNItemSpade("cincinnasite_shovel", BNToolMaterials.CINCINNASITE));
		registerItem(new BNItemSpade("cincinnasite_shovel_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		registerItem(new BNItemSword("cincinnasite_sword", BNToolMaterials.CINCINNASITE));
		registerItem(new BNItemSword("cincinnasite_sword_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		registerItem(new BNItemHammer("cincinnasite_hammer", BNToolMaterials.CINCINNASITE));
		registerItem(new BNItemHammer("cincinnasite_hammer_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		registerItem(new BNItemExcavator("cincinnasite_excavator", BNToolMaterials.CINCINNASITE));
		registerItem(new BNItemExcavator("cincinnasite_excavator_diamond", BNToolMaterials.CINCINNASITE_DIAMOND));
		registerItem(new BNItemShears("cincinnasite_shears"));

		// nether ruby tools
		registerItem(new BNItemAxe("nether_ruby_axe", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemPickaxe("nether_ruby_pickaxe", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemHoe("nether_ruby_hoe", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemSpade("nether_ruby_shovel", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemSword("nether_ruby_sword", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemHammer("nether_ruby_hammer", BNToolMaterials.NETHER_RUBY));
		registerItem(new BNItemExcavator("nether_ruby_excavator", BNToolMaterials.NETHER_RUBY));

		// flaming ruby tools
		registerItem(new BNItemAxe("flaming_ruby_axe", BNToolMaterials.FLAMING_RUBY));
		registerItem(new BNItemPickaxe("flaming_ruby_pickaxe", BNToolMaterials.FLAMING_RUBY));
		registerItem(new BNItemHoe("flaming_ruby_hoe", BNToolMaterials.FLAMING_RUBY));
		registerItem(new BNItemSpade("flaming_ruby_shovel", BNToolMaterials.FLAMING_RUBY));
		registerItem(new BNItemSword("flaming_ruby_sword", BNToolMaterials.FLAMING_RUBY));
		if (paulevs.betternether.compat.RetroFutureCompat.hasTrickyTrials())
		{
			SpearRegister.registerSpears();
		}
		else if (paulevs.betternether.compat.ModernCompat.isFarmerFutureDelight())
		{
			SpearRegisterFFD.registerSpears();
		}

		// armor
		registerArmor("cincinnasite", BNArmorMaterials.CINCINNASITE, 1);
		registerArmor("nether_ruby", BNArmorMaterials.NETHER_RUBY, 2);
		registerArmor("flaming_ruby", BNArmorMaterials.FLAMING_RUBY, 2);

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

	private static void setupRepairMaterials()
	{
		if (BNToolMaterials.CINCINNASITE != Item.ToolMaterial.IRON && BNToolMaterials.CINCINNASITE != Item.ToolMaterial.DIAMOND)
		{
			BNToolMaterials.CINCINNASITE.setRepairItem(new ItemStack(ItemsRegister.CINCINNASITE));
		}
		if (BNToolMaterials.CINCINNASITE_DIAMOND != Item.ToolMaterial.IRON && BNToolMaterials.CINCINNASITE_DIAMOND != Item.ToolMaterial.DIAMOND)
		{
			BNToolMaterials.CINCINNASITE_DIAMOND.setRepairItem(new ItemStack(Items.DIAMOND));
		}
		if (BNToolMaterials.NETHER_RUBY != Item.ToolMaterial.IRON && BNToolMaterials.NETHER_RUBY != Item.ToolMaterial.DIAMOND)
		{
			BNToolMaterials.NETHER_RUBY.setRepairItem(new ItemStack(ItemsRegister.NETHER_RUBY));
		}
		if (BNToolMaterials.FLAMING_RUBY != Item.ToolMaterial.IRON && BNToolMaterials.FLAMING_RUBY != Item.ToolMaterial.DIAMOND)
		{
			BNToolMaterials.FLAMING_RUBY.setRepairItem(new ItemStack(ItemsRegister.NETHER_RUBY));
		}
		if (BNArmorMaterials.CINCINNASITE != ItemArmor.ArmorMaterial.IRON && BNArmorMaterials.CINCINNASITE != ItemArmor.ArmorMaterial.DIAMOND)
		{
			BNArmorMaterials.CINCINNASITE.setRepairItem(new ItemStack(ItemsRegister.CINCINNASITE));
		}
		if (BNArmorMaterials.NETHER_RUBY != ItemArmor.ArmorMaterial.IRON && BNArmorMaterials.NETHER_RUBY != ItemArmor.ArmorMaterial.DIAMOND)
		{
			BNArmorMaterials.NETHER_RUBY.setRepairItem(new ItemStack(ItemsRegister.NETHER_RUBY));
		}
		if (BNArmorMaterials.FLAMING_RUBY != ItemArmor.ArmorMaterial.IRON && BNArmorMaterials.FLAMING_RUBY != ItemArmor.ArmorMaterial.DIAMOND)
		{
			BNArmorMaterials.FLAMING_RUBY.setRepairItem(new ItemStack(ItemsRegister.NETHER_RUBY));
		}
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

	static void registerItem(Item item)
	{
		ForgeRegistries.ITEMS.register(item);
		RENDERS.add(item);
	}

	public static List<Item> getArmorItems()
	{
		List<Item> armor = new ArrayList<Item>();
		for (Item item : RENDERS)
		{
			if (item instanceof ItemArmor)
			{
				armor.add(item);
			}
		}
		return armor;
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

	/**
	 * 参照 RetroFuture SpearClient：为长矛注册图标与手持两套物品模型，
	 * 并在 ModelBakeEvent 中按视角切换，避免手持时显示扁平的 GUI 图标。
	 */
	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerSpearModels(ModelRegistryEvent event)
	{
		for (Item item : RENDERS)
		{
			if (item != null && item instanceof BNSpearItem && item.getRegistryName() != null)
			{
				ResourceLocation name = item.getRegistryName();
				ModelLoader.registerItemVariants(item,
						new ResourceLocation(name.getNamespace(), name.getPath()),
						new ResourceLocation(name.getNamespace(), name.getPath() + "_in_hand"));
			}
		}
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void bakeSpearModels(ModelBakeEvent event)
	{
		IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();
		for (Item item : RENDERS)
		{
			if (item != null && item instanceof BNSpearItem && item.getRegistryName() != null)
			{
				ResourceLocation name = item.getRegistryName();
				ModelResourceLocation iconLoc = new ModelResourceLocation(name, "inventory");
				ModelResourceLocation heldLoc = new ModelResourceLocation(new ResourceLocation(name.getNamespace(), name.getPath() + "_in_hand"), "inventory");
				IBakedModel icon = registry.getObject(iconLoc);
				IBakedModel held = registry.getObject(heldLoc);
				if (icon != null && held != null && !(icon instanceof SpearHeldModel))
				{
					registry.putObject(iconLoc, new SpearHeldModel(icon, held));
				}
			}
		}
	}
}
