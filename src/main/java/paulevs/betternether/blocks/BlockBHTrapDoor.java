package paulevs.betternether.blocks;

import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import paulevs.betternether.BetterNether;

public class BlockBHTrapDoor extends BlockTrapDoor
{
	private final MapColor color;

	public BlockBHTrapDoor(String name, MapColor color, SoundType sound)
	{
		super(Material.WOOD);
		this.color = color;
		this.setSoundType(sound == null ? SoundType.WOOD : sound);
		this.setHardness(3.0F);
		this.setResistance(3.0F);
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public MapColor getMapColor(IBlockState state, IBlockAccess worldIn, BlockPos pos)
	{
		return this.color;
	}
}
