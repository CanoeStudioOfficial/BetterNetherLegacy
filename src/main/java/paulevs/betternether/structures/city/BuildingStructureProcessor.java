package paulevs.betternether.structures.city;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.template.ITemplateProcessor;
import net.minecraft.world.gen.structure.template.Template;
import paulevs.betternether.blocks.BNWall;
import paulevs.betternether.blocks.BlockBNPot;
import paulevs.betternether.blocks.BlockPottedPlant;
import paulevs.betternether.blocks.BlockSmallLantern;
import paulevs.betternether.structures.city.palette.CityPalette;

/**
 * 1.12.2 移植高版本 BuildingStructureProcessor：
 * 按方块类别将城市建筑模板方块替换为 CityPalette 对应方块，并保留楼梯/台阶/门等状态。
 */
public class BuildingStructureProcessor implements ITemplateProcessor
{
	protected final CityPalette palette;

	public BuildingStructureProcessor(CityPalette palette)
	{
		this.palette = palette;
	}

	@Override
	public Template.BlockInfo processBlock(World world, BlockPos worldPos, Template.BlockInfo info)
	{
		if (info == null || info.blockState == null)
		{
			return info;
		}
		IBlockState state = info.blockState;
		if (state.getBlock() == Blocks.AIR)
		{
			return info;
		}
		Block block = state.getBlock();
		String name = block.getRegistryName() == null ? "" : block.getRegistryName().getPath();

		if (name.startsWith("roof_tile") || name.startsWith("wart_roof") || name.startsWith("willow_roof"))
		{
			if (block instanceof BlockStairs)
			{
				return setState(palette.getRoofStair(state), info);
			}
			else if (block instanceof BlockSlab)
			{
				return setState(palette.getRoofSlab(state), info);
			}
			return setState(palette.getRoofBlock(state), info);
		}
		else if (name.contains("nether") && name.contains("brick"))
		{
			if (block instanceof BlockStairs)
			{
				return setState(palette.getFoundationStair(state), info);
			}
			else if (block instanceof BlockSlab)
			{
				return setState(palette.getFoundationSlab(state), info);
			}
			else if (block instanceof BNWall)
			{
				return setState(palette.getFoundationWall(state), info);
			}
			return setState(palette.getFoundationBlock(state), info);
		}
		else if (name.contains("plank") || name.contains("reed") || name.endsWith("_planks")
				|| block instanceof net.minecraft.block.BlockPlanks
				|| (block.getRegistryName() != null && block.getRegistryName().getPath().contains("planks")))
		{
			if (block instanceof BlockStairs)
			{
				return setState(palette.getPlanksStair(state), info);
			}
			else if (block instanceof BlockSlab)
			{
				return setState(palette.getPlanksSlab(state), info);
			}
			return setState(palette.getPlanksBlock(state), info);
		}
		else if (name.contains("glass") || name.contains("frame"))
		{
			if (block instanceof BlockPane)
			{
				return setState(palette.getGlassPane(state), info);
			}
			return setState(palette.getGlassBlock(state), info);
		}
		else if (block instanceof BlockRotatedPillar)
		{
			if (name.contains("log"))
			{
				return setState(palette.getLog(state), info);
			}
			return setState(palette.getBark(state), info);
		}
		else if (block instanceof BlockStairs)
		{
			return setState(palette.getStoneStair(state), info);
		}
		else if (block instanceof BlockSlab)
		{
			return setState(palette.getStoneSlab(state), info);
		}
		else if (block instanceof BNWall)
		{
			return setState(palette.getWall(state), info);
		}
		else if (block instanceof BlockFence)
		{
			return setState(palette.getFence(state), info);
		}
		else if (block instanceof BlockFenceGate)
		{
			return setState(palette.getGate(state), info);
		}
		else if (block instanceof BlockDoor)
		{
			return setState(palette.getDoor(state), info);
		}
		else if (block instanceof BlockTrapDoor)
		{
			return setState(palette.getTrapdoor(state), info);
		}
		else if (block instanceof BlockPressurePlate)
		{
			if (block.getSoundType(state, world, worldPos, null) == net.minecraft.block.SoundType.WOOD)
			{
				return setState(palette.getWoodenPlate(state), info);
			}
			return setState(palette.getStonePlate(state), info);
		}
		else if (block instanceof BlockSmallLantern)
		{
			if (state.getValue(BlockSmallLantern.FACING) == net.minecraft.util.EnumFacing.UP)
			{
				return setState(palette.getCeilingLight(state), info);
			}
			else if (state.getValue(BlockSmallLantern.FACING) != net.minecraft.util.EnumFacing.DOWN)
			{
				return setState(palette.getWallLight(state), info);
			}
			return setState(palette.getFloorLight(state), info);
		}
		else if (block instanceof BlockBNPot)
		{
			return setState(palette.getPot(state), info);
		}
		else if (block instanceof BlockPottedPlant)
		{
			return setState(palette.getPlant(state), info);
		}
		else if (block == Blocks.STRUCTURE_BLOCK)
		{
			return setState(Blocks.AIR.getDefaultState(), info);
		}
		else if (!name.contains("nether") && !name.contains("mycelium")
				&& state.isOpaqueCube() && state.isFullCube()
				&& !(block instanceof net.minecraft.block.BlockContainer))
		{
			if (state.getLightValue() > 0)
			{
				return setState(palette.getGlowingBlock(state), info);
			}
			return setState(palette.getStoneBlock(state), info);
		}

		return info;
	}

	private Template.BlockInfo setState(IBlockState state, Template.BlockInfo info)
	{
		return new Template.BlockInfo(info.pos, state, info.tileentityData);
	}
}
