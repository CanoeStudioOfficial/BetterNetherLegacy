package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntityFirefly;
import paulevs.betternether.entities.models.ModelFirefly;

public class RenderFirefly extends RenderLiving<EntityFirefly>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/firefly.png");

	public RenderFirefly(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelFirefly(), 0.1F);
		this.addLayer(new LayerFireflyGlow());
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityFirefly entity)
	{
		return TEXTURE;
	}

	/**
	 * 1.12.2 port of high-version FireflyGlowFeatureRenderer:
	 * emissive colored glow cube + view-aligned glow halo.
	 */
	private class LayerFireflyGlow implements LayerRenderer<EntityFirefly>
	{
		@Override
		public void doRenderLayer(EntityFirefly entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale)
		{
			ModelFirefly model = (ModelFirefly) RenderFirefly.this.getMainModel();
			RenderFirefly.this.bindTexture(TEXTURE);

			// 1) emissive colored glow cube, rendered twice like the high-version layer.
			GlStateManager.pushMatrix();
			entity.transform();
			GlStateManager.enableBlend();
			GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			GlStateManager.disableLighting();
			GlStateManager.disableAlpha();
			GlStateManager.depthMask(false);
			entity.bindColor();
			model.renderGlow(scale);
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			GlStateManager.depthMask(true);
			GlStateManager.enableAlpha();
			GlStateManager.enableLighting();
			GlStateManager.disableBlend();
			GlStateManager.popMatrix();

			// 2) view-aligned glow halo using the lower half of firefly.png.
			GlStateManager.pushMatrix();
			entity.transform();
			GlStateManager.translate(0.0F, 1.25F, 0.0F);
			float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
			GlStateManager.rotate(-yaw, 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate(-RenderFirefly.this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
			GlStateManager.rotate((RenderFirefly.this.renderManager.options.thirdPersonView == 2 ? -1 : 1) * RenderFirefly.this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
			GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
			GlStateManager.enableBlend();
			GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
			GlStateManager.disableLighting();
			GlStateManager.disableCull();
			GlStateManager.depthMask(false);

			int r = entity.getRed();
			int g = entity.getGreen();
			int b = entity.getBlue();
			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder buffer = tessellator.getBuffer();
			buffer.begin(org.lwjgl.opengl.GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
			buffer.pos(-1.0D, -1.0D, 0.0D).tex(0.0D, 0.5D).color(r, g, b, 255).endVertex();
			buffer.pos(1.0D, -1.0D, 0.0D).tex(1.0D, 0.5D).color(r, g, b, 255).endVertex();
			buffer.pos(1.0D, 1.0D, 0.0D).tex(1.0D, 1.0D).color(r, g, b, 255).endVertex();
			buffer.pos(-1.0D, 1.0D, 0.0D).tex(0.0D, 1.0D).color(r, g, b, 255).endVertex();
			tessellator.draw();

			GlStateManager.depthMask(true);
			GlStateManager.enableCull();
			GlStateManager.enableLighting();
			GlStateManager.disableBlend();
			GlStateManager.popMatrix();
		}

		@Override
		public boolean shouldCombineTextures()
		{
			return false;
		}
	}
}
