package paulevs.betternether.tileentities;

import net.minecraft.tileentity.TileEntitySign;

/**
 * BetterNether 告示牌 TileEntity，直接继承原版 TileEntitySign，
 * 由独立的 BHSignRenderer 渲染文字，不依赖 RetroFuture / FFD 的告示牌类。
 */
public class TileEntityBHSign extends TileEntitySign
{
}
