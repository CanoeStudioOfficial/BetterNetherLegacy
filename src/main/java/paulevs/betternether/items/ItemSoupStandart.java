package paulevs.betternether.items;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class ItemSoupStandart extends ItemFood
{
	public ItemSoupStandart(String name, int amount, float saturation)
	{
		super(amount, saturation, false);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setMaxStackSize(16);
	}

	@Override
	public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityLivingBase entityLiving)
	{
		ItemStack result = super.onItemUseFinish(stack, worldIn, entityLiving);
		if (result.isEmpty())
		{
			return new ItemStack(ItemsRegister.STALAGNATE_BOWL);
		}
		if (entityLiving instanceof EntityPlayer && !worldIn.isRemote)
		{
			EntityPlayer player = (EntityPlayer) entityLiving;
			ItemStack bowl = new ItemStack(ItemsRegister.STALAGNATE_BOWL);
			if (!player.inventory.addItemStackToInventory(bowl))
			{
				player.dropItem(bowl, false);
			}
		}
		return result;
	}
}
