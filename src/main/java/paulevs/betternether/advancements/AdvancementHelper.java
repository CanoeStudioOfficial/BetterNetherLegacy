package paulevs.betternether.advancements;

import net.minecraft.advancements.Advancement;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

public class AdvancementHelper
{
	public static void grant(EntityPlayer player, String advancementId, String criterion)
	{
		if (!(player instanceof EntityPlayerMP))
		{
			return;
		}
		EntityPlayerMP mp = (EntityPlayerMP) player;
		if (mp.getServer() == null)
		{
			return;
		}
		Advancement advancement = mp.getServer().getAdvancementManager().getAdvancement(new ResourceLocation("betternether", advancementId));
		if (advancement != null)
		{
			mp.getAdvancements().grantCriterion(advancement, criterion);
		}
	}
}
