package paulevs.betternether.entities.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityNagaProjectile;

/**
 * Full 1.12.2 port of high-version RenderNagaProjectile:
 * camera-facing animated billboard using textures/entity/naga_projectile.png (4 vertical frames).
 */
public class RenderNagaProjectile extends Render<EntityNagaProjectile>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/naga_projectile.png");

	public RenderNagaProjectile(RenderManager renderManagerIn)
	{
		super(renderManagerIn);
	}

	@Override
	public void doRender(EntityNagaProjectile entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
		this.bindTexture(TEXTURE);
		GlStateManager.pushMatrix();
		GlStateManager.translate((float) x, (float) y, (float) z);
		GlStateManager.scale(2.0F, 2.0F, 2.0F);
		GlStateManager.rotate(-this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
		GlStateManager.rotate((this.renderManager.options.thirdPersonView == 2 ? -1 : 1) * this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
		GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
		GlStateManager.disableLighting();
		GlStateManager.disableCull();
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

		int frame = (int) (System.currentTimeMillis() / 150L) & 3;
		float start = frame * 0.25F;
		float end = start + 0.25F;

		Tessellator tessellator = Tessellator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();
		buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
		buffer.pos(-0.5D, -0.25D, 0.0D).tex(0.0D, end).color(255, 255, 255, 255).endVertex();
		buffer.pos(0.5D, -0.25D, 0.0D).tex(1.0D, end).color(255, 255, 255, 255).endVertex();
		buffer.pos(0.5D, 0.75D, 0.0D).tex(1.0D, start).color(255, 255, 255, 255).endVertex();
		buffer.pos(-0.5D, 0.75D, 0.0D).tex(0.0D, start).color(255, 255, 255, 255).endVertex();
		tessellator.draw();

		GlStateManager.disableBlend();
		GlStateManager.enableCull();
		GlStateManager.enableLighting();
		GlStateManager.popMatrix();
		super.doRender(entity, x, y, z, entityYaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityNagaProjectile entity)
	{
		return TEXTURE;
	}
}
