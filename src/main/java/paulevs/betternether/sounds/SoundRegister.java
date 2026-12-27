package paulevs.betternether.sounds;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class SoundRegister
{
	public static final SoundEvent AMBIENT_MUSHROOM_FOREST = registerBNSound("betternether.ambient.mushroom_forest");
	public static final SoundEvent AMBIENT_GRAVEL_DESERT = registerBNSound("betternether.ambient.gravel_desert");
	public static final SoundEvent AMBIENT_NETHER_JUNGLE = registerBNSound("betternether.ambient.nether_jungle");
	public static final SoundEvent AMBIENT_SWAMPLAND = registerBNSound("betternether.ambient.swampland");

	public static final SoundEvent MUSIC_GLOOMWOOD = registerBNSound("betternether.music.gloomwood");

	public static final SoundEvent MUSIC_DISC_GLOOM_WOODS = registerBNSound("betternether.music_disc.gloom_woods");
	public static final SoundEvent MUSIC_DISC_GLOOM_WISPS = registerBNSound("betternether.music_disc.gloom_wisps");
	public static final SoundEvent MUSIC_DISC_GLOOMSCULK = registerBNSound("betternether.music_disc.gloomsculk");

	public static final SoundEvent BLOCK_GLOOMWISP_CHIME = registerBNSound("betternether.block.gloomwisp_chime");
	public static final SoundEvent BLOCK_GLOOMWISP_BOON = registerBNSound("betternether.block.gloomwisp_boon");

	public static final SoundEvent MOB_FIREFLY_FLY = registerBNSound("betternether.mob.firefly.fly");
	public static final SoundEvent MOB_JELLYFISH = registerBNSound("betternether.mob.jellyfish");
	public static final SoundEvent MOB_NAGA_IDLE = registerBNSound("betternether.mob.naga_idle");
	public static final SoundEvent MOB_NAGA_ATTACK = registerBNSound("betternether.mob.naga_attack");
	public static final SoundEvent MOB_SKULL_FLIGHT = registerBNSound("betternether.mob.skull_flight");

	public static void register()
	{
		ForgeRegistries.SOUND_EVENTS.register(AMBIENT_MUSHROOM_FOREST);
		ForgeRegistries.SOUND_EVENTS.register(AMBIENT_GRAVEL_DESERT);
		ForgeRegistries.SOUND_EVENTS.register(AMBIENT_NETHER_JUNGLE);
		ForgeRegistries.SOUND_EVENTS.register(AMBIENT_SWAMPLAND);
		ForgeRegistries.SOUND_EVENTS.register(MUSIC_GLOOMWOOD);
		ForgeRegistries.SOUND_EVENTS.register(MUSIC_DISC_GLOOM_WOODS);
		ForgeRegistries.SOUND_EVENTS.register(MUSIC_DISC_GLOOM_WISPS);
		ForgeRegistries.SOUND_EVENTS.register(MUSIC_DISC_GLOOMSCULK);
		ForgeRegistries.SOUND_EVENTS.register(BLOCK_GLOOMWISP_CHIME);
		ForgeRegistries.SOUND_EVENTS.register(BLOCK_GLOOMWISP_BOON);
		ForgeRegistries.SOUND_EVENTS.register(MOB_FIREFLY_FLY);
		ForgeRegistries.SOUND_EVENTS.register(MOB_JELLYFISH);
		ForgeRegistries.SOUND_EVENTS.register(MOB_NAGA_IDLE);
		ForgeRegistries.SOUND_EVENTS.register(MOB_NAGA_ATTACK);
		ForgeRegistries.SOUND_EVENTS.register(MOB_SKULL_FLIGHT);
	}

	private static SoundEvent registerBNSound(String name)
	{
		return new SoundEvent(new ResourceLocation("betternether", name)).setRegistryName(name);
	}
}
