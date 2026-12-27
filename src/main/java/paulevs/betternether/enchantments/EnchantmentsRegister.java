package paulevs.betternether.enchantments;

import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class EnchantmentsRegister
{
	public static Enchantment OBSIDIAN_BREAKER;
	public static Enchantment RUBY_FIRE;

	public static void register()
	{
		OBSIDIAN_BREAKER = new ObsidianBreaker();
		RUBY_FIRE = new RubyFire();
		ForgeRegistries.ENCHANTMENTS.register(OBSIDIAN_BREAKER);
		ForgeRegistries.ENCHANTMENTS.register(RUBY_FIRE);
	}
}
