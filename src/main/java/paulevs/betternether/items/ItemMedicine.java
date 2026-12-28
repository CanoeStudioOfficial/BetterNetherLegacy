package paulevs.betternether.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemMedicine extends ItemSoupStandart
{
	private final int duration;
	private final int amplifier;

	public ItemMedicine(String name, int duration, int amplifier)
	{
		super(name, 0, 0.0F);
		this.duration = duration;
		this.amplifier = amplifier;
		this.setMaxStackSize(16);
		this.setAlwaysEdible();
	}

	@Override
	protected void onFoodEaten(ItemStack stack, World worldIn, EntityPlayer player)
	{
		if (!worldIn.isRemote)
		{
			player.addPotionEffect(new PotionEffect(Potion.getPotionById(10), this.duration, this.amplifier));
		}
	}
}
