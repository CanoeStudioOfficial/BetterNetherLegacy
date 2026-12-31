package paulevs.betternether.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Registers and stores the custom drip particle sprites in the block texture atlas.
 */
@SideOnly(Side.CLIENT)
public final class ObsidianParticleSprites
{
	private static final ResourceLocation DRIP_HANG = new ResourceLocation("betternether", "particle/drip_hang");
	private static final ResourceLocation DRIP_FALL = new ResourceLocation("betternether", "particle/drip_fall");
	private static final ResourceLocation DRIP_LAND = new ResourceLocation("betternether", "particle/drip_land");

	private static TextureAtlasSprite hangSprite;
	private static TextureAtlasSprite fallSprite;
	private static TextureAtlasSprite landSprite;

	@SubscribeEvent
	public static void onTextureStitchPre(TextureStitchEvent.Pre event)
	{
		if (event.getMap() == Minecraft.getMinecraft().getTextureMapBlocks())
		{
			event.getMap().registerSprite(DRIP_HANG);
			event.getMap().registerSprite(DRIP_FALL);
			event.getMap().registerSprite(DRIP_LAND);
		}
	}

	@SubscribeEvent
	public static void onTextureStitchPost(TextureStitchEvent.Post event)
	{
		if (event.getMap() == Minecraft.getMinecraft().getTextureMapBlocks())
		{
			hangSprite = event.getMap().getAtlasSprite(DRIP_HANG.toString());
			fallSprite = event.getMap().getAtlasSprite(DRIP_FALL.toString());
			landSprite = event.getMap().getAtlasSprite(DRIP_LAND.toString());
		}
	}

	public static TextureAtlasSprite getSprite(ParticleObsidianDrip.Kind kind)
	{
		switch (kind)
		{
			case HANG:
				return hangSprite;
			case FALL:
				return fallSprite;
			case LAND:
				return landSprite;
			default:
				return null;
		}
	}

	public static void spawnHang(World world, double x, double y, double z, int variantId)
	{
		if (!paulevs.betternether.config.BNConfig.weepingParticles && variantId != 0)
		{
			variantId = 0;
		}
		// 原版垂泪黑曜石在 RetroFuture 存在时复用其哭泣黑曜石泪滴粒子。
		if (variantId == 2)
		{
			paulevs.betternether.compat.RetroFutureCompat.spawnTear(world, x, y, z);
			if (paulevs.betternether.compat.RetroFutureCompat.hasNetherUpdate())
			{
				return;
			}
		}
		ParticleObsidianDrip.Variant variant;
		switch (variantId)
		{
			case 1:
				variant = ParticleObsidianDrip.Variant.BLUE_WEEP;
				break;
			case 2:
				variant = ParticleObsidianDrip.Variant.VANILLA_WEEP;
				break;
			default:
				variant = ParticleObsidianDrip.Variant.BLUE_TEAR;
				break;
		}
		add(new ParticleObsidianDrip(world, x, y, z, ParticleObsidianDrip.Kind.HANG, variant));
	}

	public static void add(ParticleObsidianDrip particle)
	{
		Minecraft.getMinecraft().effectRenderer.addEffect(particle);
	}
}
