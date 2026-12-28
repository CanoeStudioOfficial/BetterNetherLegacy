package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockSimple extends Block
{
	private Block nonSilkDrop;
	private String nonSilkDropId;
	private boolean silkDropsSelf = true;
	private boolean explosionDrops = true;

	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance)
	{
		super(material, color);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(sound);
		this.setHardness(hardness);
		this.setResistance(resistance);
	}

	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light)
	{
		this(name, material, color, sound, hardness, resistance);
		this.setLightLevel(light / 15.0F);
	}

	/**
	 * 高版本 NetherLoot.terrain：精准采集掉落自身，否则掉落 base。
	 */
	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, Block terrainBase)
	{
		this(name, material, color, sound, hardness, resistance);
		this.nonSilkDrop = terrainBase;
		this.silkDropsSelf = true;
		this.explosionDrops = false;
	}

	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light, Block terrainBase)
	{
		this(name, material, color, sound, hardness, resistance, light);
		this.nonSilkDrop = terrainBase;
		this.silkDropsSelf = true;
		this.explosionDrops = false;
	}

	/**
	 * 高版本 NetherLoot.terrain：精准采集掉落自身，否则优先使用 RetroFuture 现代基底方块，缺失时回退 fallback。
	 */
	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, Block fallbackBase, String modernBaseId)
	{
		this(name, material, color, sound, hardness, resistance, 0, fallbackBase, modernBaseId);
	}

	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, int light, Block fallbackBase, String modernBaseId)
	{
		this(name, material, color, sound, hardness, resistance, light);
		this.nonSilkDrop = fallbackBase;
		this.nonSilkDropId = modernBaseId;
		this.silkDropsSelf = true;
		this.explosionDrops = false;
	}

	/**
	 * 高版本 NetherLoot.dropOther：始终掉落指定方块，精准采集也不例外。
	 */
	public BlockSimple(String name, Material material, MapColor color, SoundType sound, float hardness, float resistance, Block dropOther, boolean silkDropsSelf)
	{
		this(name, material, color, sound, hardness, resistance);
		this.nonSilkDrop = dropOther;
		this.silkDropsSelf = silkDropsSelf;
		this.explosionDrops = false;
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return this.silkDropsSelf;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		Block drop = this.nonSilkDrop;
		if (this.nonSilkDropId != null)
		{
			Block modern = net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new net.minecraft.util.ResourceLocation(this.nonSilkDropId));
			if (modern != null && modern != net.minecraft.init.Blocks.AIR)
			{
				drop = modern;
			}
		}
		if (drop != null)
		{
			drops.add(new ItemStack(drop));
		}
		else
		{
			super.getDrops(drops, world, pos, state, fortune);
		}
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return this.explosionDrops;
	}
}
