package paulevs.betternether.blocks;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.BetterNether;

/**
 * Full 1.12.2 port of high-version GloomsculkGeode:
 * random bud growth on exposed faces and lava left behind when broken without Silk Touch.
 */
public class BlockGloomsculkGeode extends Block
{
	private static final int GROW_CHANCE = 18;

	public BlockGloomsculkGeode()
	{
		super(Material.GLASS, MapColor.CYAN);
		this.setRegistryName("gloomsculk_geode");
		this.setTranslationKey("gloomsculk_geode");
		this.setCreativeTab(BetterNether.BN_TAB);
		this.setSoundType(SoundType.GLASS);
		this.setHardness(0.5F);
		this.setResistance(0.5F);
		this.setLightLevel(10.0F / 15.0F);
		this.setTickRandomly(true);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public BlockRenderLayer getRenderLayer()
	{
		return BlockRenderLayer.TRANSLUCENT;
	}

	@Override
	public boolean isOpaqueCube(IBlockState state)
	{
		return false;
	}

	@Override
	public boolean isFullCube(IBlockState state)
	{
		return false;
	}

	@Override
	public float getAmbientOcclusionLightValue(IBlockState state)
	{
		return 1.0F;
	}

	@Override
	public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune)
	{
		// Silk Touch drops are handled by vanilla harvestBlock via getSilkTouchDrop; no other drop.
	}

	@Override
	public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand)
	{
		if (worldIn.isRemote || rand.nextInt(GROW_CHANCE) != 0)
		{
			return;
		}
		Block crystalBlock = VinesPlantsBlocksRegister.GLOOMSCULK_GEODE_CRYSTAL;
		if (!(crystalBlock instanceof BlockGloomsculkCrystal))
		{
			return;
		}
		EnumFacing[] faces = EnumFacing.values().clone();
		for (int i = faces.length - 1; i > 0; i--)
		{
			int j = rand.nextInt(i + 1);
			EnumFacing tmp = faces[i];
			faces[i] = faces[j];
			faces[j] = tmp;
		}
		for (EnumFacing face : faces)
		{
			BlockPos target = pos.offset(face);
			if (!worldIn.isValid(target) || target.getY() < 0 || target.getY() >= 256)
			{
				continue;
			}
			if (!worldIn.isAirBlock(target))
			{
				continue;
			}
			IBlockState crystal = crystalBlock.getDefaultState().withProperty(BlockGloomsculkCrystal.FACING, face);
			if (((BlockGloomsculkCrystal) crystalBlock).canSurvive(worldIn, target, crystal))
			{
				worldIn.setBlockState(target, crystal, 3);
				break;
			}
		}
	}

	@Override
	public void harvestBlock(World worldIn, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack stack)
	{
		super.harvestBlock(worldIn, player, pos, state, te, stack);
		if (!worldIn.isRemote && worldIn.isAirBlock(pos))
		{
			int silk = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, stack);
			if (silk <= 0)
			{
				worldIn.setBlockState(pos, Blocks.LAVA.getDefaultState(), 3);
			}
		}
	}
}
