package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.BlockOre;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockNetherOre extends BlockOre
{
	private final Item drop;
	private String dropName;
	private final int dropMeta;
	private final int minCount;
	private final int maxCount;
	private final int minXp;
	private final int maxXp;

	public BlockNetherOre(String name, MapColor color, Item drop, int dropMeta, int minCount, int maxCount, int minXp, int maxXp)
	{
		super(color);
		this.drop = drop;
		this.dropMeta = dropMeta;
		this.minCount = minCount;
		this.maxCount = maxCount;
		this.minXp = minXp;
		this.maxXp = maxXp;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.STONE);
		this.setHardness(3.0F);
		this.setResistance(3.0F);
	}

	public BlockNetherOre(String name, MapColor color, String dropName, int dropMeta, int minCount, int maxCount, int minXp, int maxXp)
	{
		this(name, color, net.minecraft.init.Items.AIR, dropMeta, minCount, maxCount, minXp, maxXp);
		this.dropName = dropName;
	}

	@Override
	public Item getItemDropped(IBlockState state, Random rand, int fortune)
	{
		if (this.dropName != null)
		{
			Item item = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(this.dropName));
			if (item != null)
			{
				return item;
			}
		}
		return this.drop;
	}

	@Override
	public int damageDropped(IBlockState state)
	{
		return this.dropMeta;
	}

	@Override
	public int quantityDropped(Random random)
	{
		return this.maxCount > this.minCount ? this.minCount + random.nextInt(this.maxCount - this.minCount + 1) : this.minCount;
	}

	@Override
	public int quantityDroppedWithBonus(int fortune, Random random)
	{
		int count = this.quantityDropped(random);
		if (fortune > 0 && this.maxCount > 0)
		{
			int bonus = random.nextInt(fortune + 2) - 1;
			if (bonus < 0)
			{
				bonus = 0;
			}
			count *= (bonus + 1);
		}
		return count;
	}

	@Override
	public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune)
	{
		if (this.maxXp <= 0)
		{
			return 0;
		}
		Random random = world instanceof net.minecraft.world.World ? ((net.minecraft.world.World) world).rand : new Random();
		return this.maxXp > this.minXp ? this.minXp + random.nextInt(this.maxXp - this.minXp + 1) : this.minXp;
	}
}
