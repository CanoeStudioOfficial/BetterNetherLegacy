package paulevs.betternether.blocks;

import net.minecraft.block.BlockAnvil;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BlockCincinnasiteAnvil extends BlockAnvil
{
	public BlockCincinnasiteAnvil()
	{
		super();
		this.setRegistryName("cincinnasite_anvil");
		this.setTranslationKey("cincinnasite_anvil");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setHardness(5.0F);
		this.setResistance(10.0F);
		this.setSoundType(SoundType.ANVIL);
	}

	/**
	 * 高版本 NetherLoot.cincinnasiteAnvil：只有用镐（pickaxe）破坏才掉落自身。
	 */
	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack stack)
	{
		if (worldIn.isRemote)
		{
			return;
		}
		boolean pickaxe = stack != null && stack.getItem() != null
				&& (stack.getItem() instanceof ItemPickaxe || stack.getItem().getToolClasses(stack).contains("pickaxe"));
		if (pickaxe)
		{
			spawnAsEntity(worldIn, pos, new ItemStack(this, 1, state.getValue(BlockAnvil.DAMAGE)));
		}
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
	}

	@Override
	public boolean canDropFromExplosion(Explosion explosionIn)
	{
		return false;
	}
}
