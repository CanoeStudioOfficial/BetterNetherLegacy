package paulevs.betternether.client;

import java.io.IOException;

import git.jbredwards.nether_api.api.audio.ISoundAmbience;
import git.jbredwards.nether_api.api.audio.impl.SoundAmbience;
import git.jbredwards.nether_api.api.event.BiomeAmbienceEvent;
import git.jbredwards.nether_api.api.event.NetherAPIFogColorEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import paulevs.betternether.BetterNether;
import paulevs.betternether.biomes.NetherBiome;
import paulevs.betternether.biomes.NetherAPIBiomes;
import paulevs.betternether.config.BNConfig;

/**
 * Client-side high-version biome atmosphere: fog color, ambient loops, random
 * ambient sounds, ambient particles and per-biome music.
 */
@Mod.EventBusSubscriber(modid = BetterNether.MODID, value = Side.CLIENT)
public class AmbienceHandler
{
	private static SoundEvent currentMusic;
	private static ISound currentSound;
	private static Biome currentBiome;
	private static long currentMusicEnd;
	private static long nextMusicTick;
	private static int tickCounter;
	private static Boolean gloomwoodMusicAvailable;

	private static NetherBiome getBiome(Biome biome)
	{
		return NetherAPIBiomes.getNetherBiome(biome);
	}

	@SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
	public static void onFog(NetherAPIFogColorEvent.Nether event)
	{
		NetherBiome biome = getBiome(event.biome);
		if (biome != null && biome.getFogColor() >= 0)
		{
			int color = biome.getFogColor();
			event.fogR = ((color >> 16) & 255) / 255F;
			event.fogG = ((color >> 8) & 255) / 255F;
			event.fogB = (color & 255) / 255F;
			event.setCanceled(true);
		}
	}

	/**
	 * Mirrors high-version BetterNether.changeFogDensity / getFogStart / getFogEnd.
	 * Called from the EntityRenderer.setupFog ASM hook.
	 */
	public static void applyFogRange(float farPlaneDistance)
	{
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.world.provider == null
				|| mc.world.provider.getDimensionType() != DimensionType.NETHER)
		{
			return;
		}
		EntityPlayer player = mc.player;
		if (player == null || player.isInWater() || player.isInLava())
		{
			return;
		}
		float density = BNConfig.fogDensity;
		float fogStart = (-0.45F * density + 0.5F) * farPlaneDistance;
		float fogEnd = (-0.5F * density + 1.0F) * farPlaneDistance;
		GlStateManager.setFog(GlStateManager.FogMode.LINEAR);
		GlStateManager.setFogStart(fogStart);
		GlStateManager.setFogEnd(fogEnd);
	}

	@SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
	public static void onAmbientSound(BiomeAmbienceEvent<SoundEvent> event)
	{
		NetherBiome biome = getBiome(event.biome);
		if (biome != null && biome.getAmbientSound() != null)
		{
			event.ambience = biome.getAmbientSound();
			event.setCanceled(true);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
	public static void onRandomAmbient(BiomeAmbienceEvent<ISoundAmbience> event)
	{
		NetherBiome biome = getBiome(event.biome);
		if (biome != null && biome.getRandomAmbientSound() != null)
		{
			event.ambience = new SoundAmbience(biome.getRandomAmbientSound(), biome.getRandomAmbientChance());
			event.setCanceled(true);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
	public static void onAmbientParticles(BiomeAmbienceEvent<IParticleFactory[]> event)
	{
		NetherBiome biome = getBiome(event.biome);
		if (biome != null && biome.getAmbientParticle() != NetherBiome.PARTICLE_NONE && biome.getAmbientParticleChance() > 0F)
		{
			event.ambience = new IParticleFactory[] { new AmbientParticleFactory(biome.getAmbientParticle(), biome.getAmbientParticleChance()) };
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event)
	{
		if (event.phase != TickEvent.Phase.END)
		{
			return;
		}
		tickCounter++;
		if ((tickCounter & 7) != 0)
		{
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.world == null || mc.player == null || mc.world.provider.getDimensionType() != DimensionType.NETHER)
		{
			stopMusic(mc);
			currentBiome = null;
			return;
		}
		BlockPos pos = mc.player.getPosition();
		Biome biome = mc.world.getBiome(pos);
		NetherBiome netherBiome = getBiome(biome);
		if (netherBiome == null || netherBiome.getMusic() == null)
		{
			stopMusic(mc);
			currentBiome = biome;
			return;
		}
		if (biome != currentBiome)
		{
			currentBiome = biome;
			stopMusic(mc);
			nextMusicTick = tickCounter + 400 + mc.world.rand.nextInt(800);
		}
		if (currentMusic != null)
		{
			if (tickCounter >= currentMusicEnd)
			{
				stopMusic(mc);
				nextMusicTick = tickCounter + netherBiome.getMusicMinDelay();
			}
			return;
		}
		if (nextMusicTick <= 0)
		{
			nextMusicTick = tickCounter + 400 + mc.world.rand.nextInt(800);
		}
		if (tickCounter < nextMusicTick)
		{
			return;
		}
		SoundEvent music = resolveMusic(mc, netherBiome.getMusic());
		if (music != null)
		{
			currentSound = PositionedSoundRecord.getMusicRecord(music);
			mc.getSoundHandler().playSound(currentSound);
			currentMusic = music;
			int duration = 120 + mc.world.rand.nextInt(120);
			currentMusicEnd = tickCounter + duration * 20L;
		}
		else
		{
			nextMusicTick = tickCounter + 1200;
		}
	}

	private static SoundEvent resolveMusic(Minecraft mc, SoundEvent music)
	{
		if (music == SoundEvents.MUSIC_NETHER)
		{
			return music;
		}
		if (gloomwoodMusicAvailable == null)
		{
			try
			{
				ResourceLocation loc = new ResourceLocation(music.getSoundName().getNamespace(),
						"sounds/" + music.getSoundName().getPath() + ".ogg");
				gloomwoodMusicAvailable = mc.getResourceManager().getResource(loc) != null;
			}
			catch (IOException e)
			{
				gloomwoodMusicAvailable = Boolean.FALSE;
			}
		}
		return gloomwoodMusicAvailable ? music : SoundEvents.MUSIC_NETHER;
	}

	private static void stopMusic(Minecraft mc)
	{
		if (currentSound != null)
		{
			mc.getSoundHandler().stopSound(currentSound);
			currentSound = null;
		}
		currentMusic = null;
	}
}
