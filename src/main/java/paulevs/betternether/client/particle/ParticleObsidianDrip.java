package paulevs.betternether.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Full 1.12.2 port of the high-version obsidian tear/weep drip particle chain:
 * hanging drop -> falling drop -> landing splash.
 * Textures are custom sprites stitched into the block atlas, colors match high BNParticleProvider.
 */
@SideOnly(Side.CLIENT)
public class ParticleObsidianDrip extends Particle
{
	public enum Kind
	{
		HANG,
		FALL,
		LAND
	}

	public enum Variant
	{
		BLUE_TEAR,
		BLUE_WEEP,
		VANILLA_WEEP
	}

	private static final float BLUE_R = 0x12 / 255.0F;
	private static final float BLUE_G = 0x5a / 255.0F;
	private static final float BLUE_B = 0xf9 / 255.0F;
	private static final float WEEP_R = 0.51171875F;
	private static final float WEEP_G = 0.03125F;
	private static final float WEEP_B = 0.890625F;

	private final Kind kind;
	private final Variant variant;
	private final float dripGravity;
	private boolean customAtlas;

	public ParticleObsidianDrip(World world, double x, double y, double z, Kind kind, Variant variant)
	{
		super(world, x, y, z);
		this.kind = kind;
		this.variant = variant;
		this.motionX = 0.0D;
		this.motionY = 0.0D;
		this.motionZ = 0.0D;
		this.setSize(0.02F, 0.02F);
		this.particleScale = 1.0F;
		this.particleAlpha = 1.0F;

		// High version colors: blue tears use 0x12,0x5a,0xf9; vanilla weeping uses purple.
		if (variant == Variant.VANILLA_WEEP)
		{
			this.setRBGColorF(WEEP_R, WEEP_G, WEEP_B);
		}
		else
		{
			this.setRBGColorF(BLUE_R, BLUE_G, BLUE_B);
		}

		this.dripGravity = kind == Kind.FALL ? 0.01F : 0.0F;
		this.particleGravity = this.dripGravity;
		this.particleMaxAge = this.getLifetimeFor(kind, variant);

		TextureAtlasSprite sprite = ObsidianParticleSprites.getSprite(kind);
		if (sprite != null)
		{
			// RetroFuture patches Particle#setParticleTexture to require getFXLayer() == 1.
			this.customAtlas = true;
			this.setParticleTexture(sprite);
		}
		else
		{
			// Fallback to the 1.12 drip sprite if the custom atlas sprite is not ready.
			this.customAtlas = false;
			this.setParticleTextureIndex(113);
		}
	}

	private int getLifetimeFor(Kind kind, Variant variant)
	{
		if (kind == Kind.HANG)
		{
			if (variant == Variant.BLUE_TEAR)
			{
				return 100;
			}
			return 5 + this.rand.nextInt(10);
		}
		if (kind == Kind.FALL)
		{
			return (int) (64.0D / (this.rand.nextDouble() * 0.8D + 0.2D));
		}
		if (variant == Variant.BLUE_TEAR)
		{
			return (int) (28.0D / (this.rand.nextDouble() * 0.8D + 0.2D));
		}
		return 1 + this.rand.nextInt(10);
	}

	@Override
	public int getFXLayer()
	{
		return this.customAtlas ? 1 : 0;
	}

	@Override
	public int getBrightnessForRender(float partialTick)
	{
		// High version sets isGlowing = true for all obsidian tears.
		return 0xF000F0;
	}

	@Override
	public void onUpdate()
	{
		this.prevPosX = this.posX;
		this.prevPosY = this.posY;
		this.prevPosZ = this.posZ;
		this.particleAge++;

		if (this.kind == Kind.HANG)
		{
			if (this.particleAge >= this.particleMaxAge)
			{
				ObsidianParticleSprites.add(new ParticleObsidianDrip(this.world, this.posX, this.posY, this.posZ, Kind.FALL, this.variant));
				this.setExpired();
			}
			return;
		}

		if (this.kind == Kind.FALL)
		{
			this.motionY -= this.dripGravity;
			this.posY += this.motionY;

			if (this.isSolidBelow())
			{
				ObsidianParticleSprites.add(new ParticleObsidianDrip(this.world, this.posX, this.posY, this.posZ, Kind.LAND, this.variant));
				this.setExpired();
				return;
			}
			if (this.particleAge >= this.particleMaxAge || this.posY < 0.0D)
			{
				this.setExpired();
			}
			return;
		}

		// LAND
		if (this.particleAge >= this.particleMaxAge)
		{
			this.setExpired();
		}
	}

	private boolean isSolidBelow()
	{
		BlockPos pos = new BlockPos(this.posX, this.posY - 0.04D, this.posZ);
		return this.world.getBlockState(pos).getMaterial().isSolid();
	}
}
