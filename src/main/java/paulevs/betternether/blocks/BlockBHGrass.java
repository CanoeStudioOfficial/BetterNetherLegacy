package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import paulevs.betternether.BetterNether;

public class BlockBHGrass extends BlockBush
{
	private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1D, 0.0D, 0.1D, 0.9D, 0.8D, 0.9D);
	private final String otherDropName;
	private final boolean explosionDrops;

	public BlockBHGrass(String name, MapColor color)
	{
		this(name, color, null, false);
	}

	public BlockBHGrass(String name, MapColor color, String otherDropName)
	{
		this(name, color, otherDropName, false);
	}

	public BlockBHGrass(String name, MapColor color, String otherDropName, boolean explosionDrops)
	{
		super(Material.PLANTS);
		this.otherDropName = otherDropName;
		this.explosionDrops = explosionDrops;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.PLANT);
		this.setHardness(0.0F);
	}

	@Override
	public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos)
	{
		return AABB;
	}

	@Override
	protected void checkAndDropBlock(World worldIn, BlockPos pos, IBlockState state)
	{
		if (!this.canBlockStay(worldIn, pos, state))
		{
			worldIn.setBlockToAir(pos);
		}
	}

	@Override
	protected boolean canSustainBush(IBlockState state)
	{
		Block block = state.getBlock();
		if (block == Blocks.NETHERRACK || block == Blocks.SOUL_SAND || block == Blocks.MYCELIUM || block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.FARMLAND)
		{
			return true;
		}
		Material material = state.getMaterial();
		return state.isFullBlock() && (material == Material.ROCK || material == Material.GROUND || material == Material.GRASS || material == Material.SAND);
	}

	private Item getOtherDropItem()
	{
		if (this.otherDropName == null)
		{
			return Items.AIR;
		}
		Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("betternether", this.otherDropName));
		if (block == null || block == Blocks.AIR)
		{
			return Items.AIR;
		}
		return Item.getItemFromBlock(block);
	}

	/**
	 * 高版本 NetherLoot.netherGrass：仅剪刀或精准采集时掉落自身；
	 * 高版本 NetherLoot.dropOther（wart_roots 等）：始终掉落目标物品。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		if (this.otherDropName != null)
		{
			Item item = this.getOtherDropItem();
			if (item != Items.AIR)
			{
				spawnAsEntity(worldIn, pos, new ItemStack(item));
			}
			return;
		}
		boolean validTool = false;
		if (stack != null && stack.getItem() != null)
		{
			validTool = stack.getItem() instanceof ItemShears
					|| stack.getItem() == Items.SHEARS
					|| EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
		}
		if (validTool)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(this));
		}
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		if (this.otherDropName != null)
		{
			Item item = this.getOtherDropItem();
			if (item != Items.AIR)
			{
				drops.add(new ItemStack(item));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return this.explosionDrops;
	}

	@Override
	public Item getItemDropped(IBlockState state, java.util.Random rand, int fortune)
	{
		return Item.getItemFromBlock(this);
	}
}
