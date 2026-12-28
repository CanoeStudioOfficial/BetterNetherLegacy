package paulevs.betternether.blocks;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import paulevs.betternether.BetterNether;

public class BlockBHGiantLucis extends Block
{
	public static final PropertyBool NORTH = PropertyBool.create("north");
	public static final PropertyBool EAST = PropertyBool.create("east");
	public static final PropertyBool SOUTH = PropertyBool.create("south");
	public static final PropertyBool WEST = PropertyBool.create("west");
	public static final PropertyBool UP = PropertyBool.create("up");
	public static final PropertyBool DOWN = PropertyBool.create("down");

	public BlockBHGiantLucis(String name)
	{
		super(Material.WOOD, MapColor.YELLOW);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.WOOD);
		this.setHardness(0.5F);
		this.setLightLevel(1.0F);
		this.setDefaultState(this.blockState.getBaseState()
				.withProperty(NORTH, true).withProperty(EAST, true).withProperty(SOUTH, true)
				.withProperty(WEST, true).withProperty(UP, true).withProperty(DOWN, true));
	}

	@Override
	protected BlockStateContainer createBlockState()
	{
		return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	@Override
	public IBlockState getStateFromMeta(int meta)
	{
		return this.getDefaultState()
				.withProperty(DOWN, (meta & 1) > 0)
				.withProperty(UP, (meta & 2) > 0)
				.withProperty(NORTH, (meta & 4) > 0)
				.withProperty(SOUTH, (meta & 8) > 0)
				.withProperty(WEST, (meta & 16) > 0)
				.withProperty(EAST, (meta & 32) > 0);
	}

	@Override
	public int getMetaFromState(IBlockState state)
	{
		int meta = 0;
		if (state.getValue(DOWN)) meta |= 1;
		if (state.getValue(UP)) meta |= 2;
		if (state.getValue(NORTH)) meta |= 4;
		if (state.getValue(SOUTH)) meta |= 8;
		if (state.getValue(WEST)) meta |= 16;
		if (state.getValue(EAST)) meta |= 32;
		return meta;
	}

	@Override
	protected boolean canSilkHarvest()
	{
		return true;
	}

	@Override
	public void getDrops(net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> drops, net.minecraft.world.IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		java.util.Random rand = world instanceof net.minecraft.world.World ? ((net.minecraft.world.World) world).rand : RANDOM;
		if (rand.nextInt(2) > 0)
		{
			drops.add(new net.minecraft.item.ItemStack(net.minecraft.item.Item.getItemFromBlock(BlocksRegister.BLOCK_LUCIS_SPORE)));
		}
		net.minecraft.item.Item pile = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("betternether", "glowstone_pile"));
		if (pile != null && pile != net.minecraft.init.Items.AIR)
		{
			int count = rand.nextInt(3);
			if (count > 0)
			{
				drops.add(new net.minecraft.item.ItemStack(pile, count));
			}
		}
	}

	@Override
	public boolean canDropFromExplosion(net.minecraft.world.Explosion explosionIn)
	{
		return false;
	}
}
