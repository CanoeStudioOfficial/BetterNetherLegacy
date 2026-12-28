package paulevs.betternether.entities.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.entities.EntitySkull;
import paulevs.betternether.entities.model.ModelSkull;

public class RenderSkull extends RenderLiving<EntitySkull>
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("betternether", "textures/entity/skull.png");
	private static final ResourceLocation TEXTURE_GLOW = new ResourceLocation("betternether", "textures/entity/skull_glow.png");

	public RenderSkull(RenderManager rendermanagerIn)
	{
		super(rendermanagerIn, new ModelSkull(), 0.7F);
		this.addLayer(new LayerSkullGlow());
	}

	@Override
	protected ResourceLocation getEntityTexture(EntitySkull entity)
	{
		return TEXTURE;
	}

	/**
	 * 1.12.2 移植高版本 RenderSkull 的 GlowFeatureRenderer 发光层。
	 */
	private class LayerSkullGlow implements LayerRenderer<EntitySkull>
	{
		@Override
		public void doRenderLayer(EntitySkull entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale)
		{
			ModelSkull model = (ModelSkull) RenderSkull.this.getMainModel();
			RenderSkull.this.bindTexture(TEXTURE_GLOW);
			GlStateManager.pushMatrix();
			GlStateManager.enableBlend();
			GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
			GlStateManager.disableLighting();
			GlStateManager.disableAlpha();
			GlStateManager.depthMask(false);
			GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
			model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
			GlStateManager.depthMask(true);
			GlStateManager.enableAlpha();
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
