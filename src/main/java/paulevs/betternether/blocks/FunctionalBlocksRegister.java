package paulevs.betternether.blocks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;
import paulevs.betternether.items.ItemCincinnasiteAnvil;

/**
 * Functional decor blocks from BetterNether 26.3 (batch 7):
 * pots, farmland, veined sand, gloomsculk blocks, anvil, lantern and fire bowls.
 */
public class FunctionalBlocksRegister
{
	public static Block BRICK_POT;
	public static Block VEINED_SAND;
	public static Block FARMLAND;
	public static Block MOLTEN_GLOOMSCULK;
	public static Block VEINED_GLOOMSCULK;
	public static Block BLEACHED_GLOOMSCULK;
	public static Block GLOOMSCULK_GEODE;
	public static Block GLOOMSCULK_LAMP;
	public static Block CINCINNASITE_ANVIL;
	public static Block CINCINNASITE_LANTERN_SMALL;
	public static Block BRICKS_FIRE_BOWL;
	public static Block BRICKS_FIRE_BOWL_SOUL;
	public static Block CINCINNASITE_FIRE_BOWL_SOUL;
	public static Block NETHERITE_FIRE_BOWL;
	public static Block NETHERITE_FIRE_BOWL_SOUL;

	private static final List<Block> RENDERS = new ArrayList<Block>();

	public static void register()
	{
		BRICK_POT = registerBlock(new BlockBNPot("brick_pot", Material.ROCK, MapColor.RED, SoundType.STONE, 2.0F, 6.0F));
		VEINED_SAND = registerBlock(new BlockVeinedSand("veined_sand"));
		FARMLAND = registerBlock(new BlockFarmland());
		MOLTEN_GLOOMSCULK = registerBlock(new BlockMoltenGloomsculk());
		VEINED_GLOOMSCULK = registerBlock(new BlockSimple("veined_gloomsculk", Material.ROCK, MapColor.BLACK, SoundType.STONE, 0.4F, 0.4F, 3, net.minecraft.init.Blocks.NETHERRACK));
		BLEACHED_GLOOMSCULK = registerBlock(new BlockSimple("bleached_gloomsculk", Material.ROCK, MapColor.QUARTZ, SoundType.STONE, 0.4F, 0.4F, net.minecraft.init.Blocks.NETHERRACK, "retrofuturethewildupdate:sculk"));
		GLOOMSCULK_GEODE = registerBlock(new BlockGloomsculkGeode());
		GLOOMSCULK_LAMP = registerBlock(new BlockSimple("gloomsculk_lamp", Material.GLASS, MapColor.CYAN, SoundType.GLASS, 0.5F, 0.5F, 15));
		Block anvil = new BlockCincinnasiteAnvil();
		CINCINNASITE_ANVIL = registerBlock(anvil, new ItemCincinnasiteAnvil(anvil));
		CINCINNASITE_LANTERN_SMALL = registerBlock(new BlockSmallLantern("cincinnasite_lantern_small"));

		BRICKS_FIRE_BOWL = registerBlock(new BlockBHFireBowl("bricks_fire_bowl", MapColor.RED, SoundType.STONE, 2.0F, 3.0F, false));
		BRICKS_FIRE_BOWL_SOUL = registerBlock(new BlockBHFireBowl("bricks_fire_bowl_soul", MapColor.BROWN, SoundType.STONE, 2.0F, 3.0F, true));
		CINCINNASITE_FIRE_BOWL_SOUL = registerBlock(new BlockBHFireBowl("cincinnasite_fire_bowl_soul", MapColor.BROWN, SoundType.METAL, 2.0F, 3.0F, true));
		NETHERITE_FIRE_BOWL = registerBlock(new BlockBHFireBowl("netherite_fire_bowl", MapColor.BLACK, SoundType.METAL, 3.0F, 6.0F, false));
		NETHERITE_FIRE_BOWL_SOUL = registerBlock(new BlockBHFireBowl("netherite_fire_bowl_soul", MapColor.BROWN, SoundType.METAL, 3.0F, 6.0F, true));
	}

	@SideOnly(Side.CLIENT)
	public static void registerRender()
	{
		for (Block block : RENDERS)
		{
			Item item = Item.getItemFromBlock(block);
			if (item != null && item != Items.AIR)
			{
				Minecraft.getMinecraft().getRenderItem().getItemModelMesher().register(item, 0, new ModelResourceLocation(block.getRegistryName(), "inventory"));
			}
		}
	}

	/**
	 * 必须在 ModelRegistryEvent（preInit 阶段、ModelManager 首次烘焙之前）注册，
	 * 否则损坏铁砧 meta 1/2 不会进入物品模型烘焙/ItemModelMesher，导致黑紫。
	 */
	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void registerModels(ModelRegistryEvent event)
	{
		Item item = Item.getItemFromBlock(CINCINNASITE_ANVIL);
		if (item != null && item != Items.AIR)
		{
			ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(CINCINNASITE_ANVIL.getRegistryName(), "inventory"));
			for (int meta = 1; meta <= 2; meta++)
			{
				ModelLoader.setCustomModelResourceLocation(item, meta,
						new ModelResourceLocation(new ResourceLocation("betternether", "cincinnasite_anvil_" + meta), "inventory"));
			}
		}
	}

	private static Block registerBlock(Block block)
	{
		ForgeRegistries.BLOCKS.register(block);
		ForgeRegistries.ITEMS.register(new ItemBlock(block)
				.setRegistryName(block.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(block);
		return block;
	}

	private static Block registerBlock(Block block, Item item)
	{
		ForgeRegistries.BLOCKS.register(block);
		ForgeRegistries.ITEMS.register(item
				.setRegistryName(block.getRegistryName())
				.setCreativeTab(BetterNether.BN_TAB));
		RENDERS.add(block);
		return block;
	}
}
