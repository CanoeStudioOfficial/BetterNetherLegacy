package paulevs.betternether.client;

import java.util.List;

import javax.vecmath.Matrix4f;

import org.apache.commons.lang3.tuple.Pair;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

/**
 * 参照 RetroFuture 的 SpearClient.ByPerspective：
 * 物品栏/掉落物/展示框使用 GUI 图标模型，手持（第一/第三人称）使用 *_in_hand 长矛模型。
 */
public class SpearHeldModel implements IBakedModel
{
	private final IBakedModel icon;
	private final IBakedModel held;

	public SpearHeldModel(IBakedModel icon, IBakedModel held)
	{
		this.icon = icon;
		this.held = held;
	}

	private static boolean flat(TransformType type)
	{
		return type == TransformType.GUI || type == TransformType.GROUND || type == TransformType.FIXED;
	}

	@Override
	public Pair<? extends IBakedModel, Matrix4f> handlePerspective(TransformType cameraTransformType)
	{
		return (flat(cameraTransformType) ? icon : held).handlePerspective(cameraTransformType);
	}

	@Override
	public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand)
	{
		return icon.getQuads(state, side, rand);
	}

	@Override
	public boolean isAmbientOcclusion()
	{
		return icon.isAmbientOcclusion();
	}

	@Override
	public boolean isGui3d()
	{
		return false;
	}

	@Override
	public boolean isBuiltInRenderer()
	{
		return false;
	}

	@Override
	public TextureAtlasSprite getParticleTexture()
	{
		return icon.getParticleTexture();
	}

	@Override
	public ItemOverrideList getOverrides()
	{
		return icon.getOverrides();
	}

	@Override
	public net.minecraft.client.renderer.block.model.ItemCameraTransforms getItemCameraTransforms()
	{
		return icon.getItemCameraTransforms();
	}
}
