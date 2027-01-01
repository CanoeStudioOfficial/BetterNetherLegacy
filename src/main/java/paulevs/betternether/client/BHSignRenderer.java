package paulevs.betternether.client;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.blocks.BlockBHCeilingHangingSign;
import paulevs.betternether.blocks.BlockBHHangingSign;
import paulevs.betternether.tileentities.TileEntityBHSign;

/**
 * 只渲染告示牌文字；牌面本身由资源文件中的方块模型渲染。
 */
@SideOnly(Side.CLIENT)
public class BHSignRenderer extends TileEntitySpecialRenderer<TileEntityBHSign>
{
	@Override
	public void render(TileEntityBHSign te, double x, double y, double z, float partialTicks, int destroyStage, float alpha)
	{
		if (te == null || te.getWorld() == null)
		{
			return;
		}
		Block block = te.getBlockType();
		IBlockState state = te.getWorld().getBlockState(te.getPos());
		boolean hanging = block instanceof BlockBHCeilingHangingSign || block instanceof BlockBHHangingSign;
		GlStateManager.pushMatrix();

		if (block instanceof BlockBHCeilingHangingSign)
		{
			GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
			int rotation = state.getBlock() instanceof BlockBHCeilingHangingSign
					? state.getValue(BlockBHCeilingHangingSign.ROTATION).intValue() : 0;
			float angle = rotation * 360.0F / 16.0F;
			GlStateManager.rotate(-angle, 0.0F, 1.0F, 0.0F);
			GlStateManager.translate(0.0F, -0.1875F, 0.063F);
		}
		else if (block instanceof BlockWallSign)
		{
			GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
			EnumFacing facing = state.getBlock() instanceof BlockWallSign
					? state.getValue(BlockWallSign.FACING) : EnumFacing.NORTH;
			float angle = facing == EnumFacing.SOUTH ? 0.0F
					: facing == EnumFacing.NORTH ? 180.0F
					: facing == EnumFacing.WEST ? 90.0F : -90.0F;
			GlStateManager.rotate(-angle, 0.0F, 1.0F, 0.0F);
			if (hanging)
			{
				GlStateManager.translate(0.0F, -0.1875F, 0.063F);
			}
			else
			{
				GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
			}
		}
		else if (block instanceof BlockStandingSign)
		{
			GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
			int rotation = state.getBlock() instanceof BlockStandingSign
					? state.getValue(BlockStandingSign.ROTATION).intValue() : 0;
			float angle = rotation * 360.0F / 16.0F;
			GlStateManager.rotate(-angle, 0.0F, 1.0F, 0.0F);
		}
		else
		{
			GlStateManager.translate((float) x + 0.5F, (float) y + 0.5F, (float) z + 0.5F);
		}

		if (!hanging && !(block instanceof BlockWallSign))
		{
			GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
		}
		else if (!hanging)
		{
			GlStateManager.translate(0.0F, 0.33333334F, 0.046666667F);
		}

		GlStateManager.scale(0.010416667F, -0.010416667F, 0.010416667F);
		GlStateManager.glNormal3f(0.0F, 0.0F, -0.010416667F);
		GlStateManager.depthMask(false);
		FontRenderer fontRenderer = this.getFontRenderer();

		if (destroyStage < 0)
		{
			for (int line = 0; line < te.signText.length; line++)
			{
				ITextComponent component = te.signText[line];
				if (component == null)
				{
					continue;
				}
				List<ITextComponent> parts = GuiUtilRenderComponents.splitText(component, 90, fontRenderer, false, true);
				String text = parts != null && !parts.isEmpty() ? parts.get(0).getFormattedText() : "";
				int offset = line * 10 - te.signText.length * 5;
				if (line == te.lineBeingEdited)
				{
					text = "> " + text + " <";
					fontRenderer.drawString(text, -fontRenderer.getStringWidth(text) / 2, offset, 0);
				}
				else
				{
					fontRenderer.drawString(text, -fontRenderer.getStringWidth(text) / 2, offset, 0);
				}
			}
		}

		GlStateManager.depthMask(true);
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.popMatrix();
	}
}
