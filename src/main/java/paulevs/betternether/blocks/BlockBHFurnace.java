package paulevs.betternether.blocks;

import net.minecraft.block.SoundType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import paulevs.betternether.tileentities.TileEntityNetherrackFurnace;

public class BlockBHFurnace extends BlockCincinnasiteForge
{
	public BlockBHFurnace(String name)
	{
		super(name);
		this.setHardness(3.5F);
		this.setResistance(10.0F);
		this.setSoundType(SoundType.STONE);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta)
	{
		return new TileEntityNetherrackFurnace();
	}
}
