package paulevs.betternether.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

/**
 * 兼容层注册结果：提供方返回的自定义方块与对应物品。
 */
public final class CompatBlockItem
{
	public final Block block;
	public final Item item;

	public CompatBlockItem(Block block, Item item)
	{
		this.block = block;
		this.item = item;
	}
}
