package paulevs.betternether.items;

import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;

public final class BNToolMaterials
{
	public static final Item.ToolMaterial CINCINNASITE = add("CINCINNASITE", 2, 512, 6.2F, 2.5F, 16);
	public static final Item.ToolMaterial CINCINNASITE_DIAMOND = add("CINCINNASITE_DIAMOND", 3, 2061, 8.2F, 3.7F, 14);
	public static final Item.ToolMaterial NETHER_RUBY = add("NETHER_RUBY", 3, 2561, 7.1F, 3.1F, 18);
	public static final Item.ToolMaterial FLAMING_RUBY = add("FLAMING_RUBY", 4, 2861, 10.4F, 6.0F, 32);

	private BNToolMaterials() {}

	private static Item.ToolMaterial add(String name, int harvestLevel, int maxUses, float efficiency, float damage, int enchantability)
	{
		try
		{
			Item.ToolMaterial material = EnumHelper.addEnum(
					Item.ToolMaterial.class,
					name,
					new Class[] { int.class, int.class, float.class, float.class, int.class },
					harvestLevel,
					maxUses,
					efficiency,
					damage,
					enchantability);
			if (material != null)
			{
				return material;
			}
		}
		catch (Throwable ignored)
		{
		}
		return harvestLevel >= 3 ? Item.ToolMaterial.DIAMOND : Item.ToolMaterial.IRON;
	}
}
