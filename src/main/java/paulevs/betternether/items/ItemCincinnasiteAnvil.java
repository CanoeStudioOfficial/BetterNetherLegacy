package paulevs.betternether.items;

import net.minecraft.block.Block;
import net.minecraft.item.ItemAnvilBlock;
import net.minecraft.item.ItemStack;

/**
 * 参照 BetterEnd Legacy 的 EndAnvilItem / 原版 ItemAnvilBlock：
 * 物品 metadata 0/1/2 对应正常、轻度损坏、重度损坏，放置时由 BlockAnvil 读取 metadata 还原损坏阶段。
 */
public class ItemCincinnasiteAnvil extends ItemAnvilBlock
{
	public ItemCincinnasiteAnvil(Block block)
	{
		super(block);
	}

	@Override
	public String getTranslationKey(ItemStack stack)
	{
		return this.getTranslationKey();
	}
}
