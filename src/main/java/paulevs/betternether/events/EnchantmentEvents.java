package paulevs.betternether.events;

import net.minecraft.block.Block;
import net.minecraft.block.BlockObsidian;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import paulevs.betternether.BetterNether;
import paulevs.betternether.enchantments.EnchantmentsRegister;

@Mod.EventBusSubscriber(modid = BetterNether.MODID)
public class EnchantmentEvents
{
	@SubscribeEvent
	public static void onBreakSpeed(PlayerEvent.BreakSpeed event)
	{
		ItemStack stack = event.getEntityPlayer().getHeldItemMainhand();
		int level = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.OBSIDIAN_BREAKER, stack);
		if (level > 0)
		{
			IBlockState state = event.getState();
			Block block = state.getBlock();
			if (block instanceof BlockObsidian || block.getRegistryName() != null && block.getRegistryName().getPath().contains("obsidian"))
			{
				event.setNewSpeed(event.getOriginalSpeed() * (1.0F + level * 2.0F));
			}
		}
	}

	@SubscribeEvent
	public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event)
	{
		if (event.getHarvester() == null || event.isSilkTouching())
		{
			return;
		}
		ItemStack tool = event.getHarvester().getHeldItemMainhand();
		if (EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, tool) <= 0)
		{
			return;
		}
		for (int i = 0; i < event.getDrops().size(); i++)
		{
			ItemStack drop = event.getDrops().get(i);
			ItemStack smelted = FurnaceRecipes.instance().getSmeltingResult(drop);
			if (!smelted.isEmpty())
			{
				event.getDrops().set(i, smelted.copy());
			}
		}
	}

	@SubscribeEvent
	public static void onLivingHurt(LivingHurtEvent event)
	{
		if (event.getSource().getTrueSource() instanceof EntityLivingBase)
		{
			EntityLivingBase attacker = (EntityLivingBase) event.getSource().getTrueSource();
			ItemStack tool = attacker.getHeldItemMainhand();
			int level = EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, tool);
			if (level > 0)
			{
				event.setAmount(event.getAmount() + level);
				event.getEntityLiving().setFire(level * 2);
			}
		}
		if (event.getEntityLiving() != null)
		{
			int armorLevel = 0;
			for (ItemStack armor : event.getEntityLiving().getArmorInventoryList())
			{
				armorLevel += EnchantmentHelper.getEnchantmentLevel(EnchantmentsRegister.RUBY_FIRE, armor);
			}
			if (armorLevel > 0 && event.getSource().getTrueSource() instanceof EntityLivingBase)
			{
				event.getSource().getTrueSource().setFire(armorLevel * 2);
			}
		}
	}
}
