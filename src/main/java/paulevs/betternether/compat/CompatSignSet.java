package paulevs.betternether.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

/**
 * 兼容层告示牌注册结果：主方块（站立/吸顶）、墙挂方块与告示牌物品。
 */
public final class CompatSignSet
{
	public final Block primary;
	public final Block secondary;
	public final Item item;

	public CompatSignSet(Block primary, Block secondary, Item item)
	{
		this.primary = primary;
		this.secondary = secondary;
		this.item = item;
	}
}
