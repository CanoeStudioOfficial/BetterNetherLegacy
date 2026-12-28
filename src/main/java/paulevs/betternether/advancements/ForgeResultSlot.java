package paulevs.betternether.advancements;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;

/**
 * Furnace output slot that fires the used_forge criterion when a player takes a smelted result.
 */
public class ForgeResultSlot extends SlotFurnaceOutput
{
	public ForgeResultSlot(EntityPlayer player, IInventory inventoryIn, int slotIndex, int xPosition, int yPosition)
	{
		super(player, inventoryIn, slotIndex, xPosition, yPosition);
	}

	@Override
	public ItemStack onTake(EntityPlayer thePlayer, ItemStack stack)
	{
		ItemStack result = super.onTake(thePlayer, stack);
		if (thePlayer instanceof EntityPlayerMP)
		{
			BNCriterion.USED_FORGE.trigger((EntityPlayerMP) thePlayer);
		}
		return result;
	}
}
