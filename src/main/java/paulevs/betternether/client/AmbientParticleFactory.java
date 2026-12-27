package paulevs.betternether.client;

import java.util.Random;

import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.World;
import paulevs.betternether.biomes.NetherBiome;

/**
 * Ambient biome particle factory for the high-version spore/ash/mycelium particles.
 */
public class AmbientParticleFactory implements IParticleFactory
{
	private final int kind;
	private final float chance;
	private final Random random = new Random();

	public AmbientParticleFactory(int kind, float chance)
	{
		this.kind = kind;
		this.chance = chance;
	}

	@Override
	public Particle createParticle(int particleID, World world, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, int... parameters)
	{
		if (this.chance > 0F && this.chance < 1F && this.random.nextFloat() > this.chance)
		{
			return null;
		}
		return new AmbientParticle(world, x, y, z, xSpeed, ySpeed, zSpeed, this.kind);
	}

	public static class AmbientParticle extends Particle
	{
		private final int kind;

		public AmbientParticle(World world, double x, double y, double z,
				double vx, double vy, double vz, int kind)
		{
			super(world, x, y, z, 0D, 0D, 0D);
			this.kind = kind;
			this.motionX = vx * 0.2D + (world.rand.nextDouble() - 0.5D) * 0.02D;
			this.motionY = vy * 0.2D + (world.rand.nextDouble() - 0.5D) * 0.02D;
			this.motionZ = vz * 0.2D + (world.rand.nextDouble() - 0.5D) * 0.02D;
			this.particleMaxAge = 20 + world.rand.nextInt(40);
			this.particleGravity = 0F;
			this.particleScale = 0.12F + world.rand.nextFloat() * 0.08F;
			switch (kind)
			{
				case NetherBiome.PARTICLE_CRIMSON_SPORE:
					this.setParticleTextureIndex(1);
					this.setRBGColorF(0.72F, 0.05F, 0.08F);
					break;
				case NetherBiome.PARTICLE_WARPED_SPORE:
					this.setParticleTextureIndex(1);
					this.setRBGColorF(0.25F, 0.72F, 0.68F);
					break;
				case NetherBiome.PARTICLE_WHITE_ASH:
					this.setParticleTextureIndex(7);
					this.setRBGColorF(0.85F, 0.85F, 0.85F);
					break;
				case NetherBiome.PARTICLE_ASH:
					this.setParticleTextureIndex(7);
					this.setRBGColorF(0.35F, 0.35F, 0.35F);
					break;
				case NetherBiome.PARTICLE_MYCELIUM:
					this.setParticleTextureIndex(0);
					this.setRBGColorF(0.85F, 0.65F, 0.8F);
					break;
				case NetherBiome.PARTICLE_PORTAL:
					this.setParticleTextureIndex(0);
					this.setRBGColorF(0.75F, 0.45F, 0.9F);
					break;
				default:
					this.setParticleTextureIndex(0);
					this.setRBGColorF(1F, 1F, 1F);
					break;
			}
		}

		@Override
		public void onUpdate()
		{
			this.prevPosX = this.posX;
			this.prevPosY = this.posY;
			this.prevPosZ = this.posZ;
			if (this.particleAge++ >= this.particleMaxAge)
			{
				this.setExpired();
				return;
			}
			this.motionY -= 0.001D * this.particleGravity;
			this.move(this.motionX, this.motionY, this.motionZ);
			this.motionX *= 0.98D;
			this.motionY *= 0.98D;
			this.motionZ *= 0.98D;
			this.particleAlpha = 1F - (float) this.particleAge / (float) this.particleMaxAge;
		}
	}
}
