package paulevs.betternether.portals;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Allows lighting arbitrary BNPortalShape portals with flint and steel on any obsidian-like frame.
 */
public final class PortalEventHandler
{
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		World world = event.getWorld();
		if (world.isRemote || event.getHand() != EnumHand.MAIN_HAND)
		{
			return;
		}
		EntityPlayer player = event.getEntityPlayer();
		ItemStack stack = player.getHeldItem(event.getHand());
		if (stack.isEmpty() || !(stack.getItem() instanceof ItemFlintAndSteel))
		{
			return;
		}
		BlockPos clicked = event.getPos();
		IBlockState clickedState = world.getBlockState(clicked);
		if (!isFrame(clickedState.getBlock()))
		{
			return;
		}
		for (EnumFacing facing : EnumFacing.values())
		{
			BlockPos candidate = clicked.offset(facing);
			Block block = world.getBlockState(candidate).getBlock();
			if (block != Blocks.AIR && block != Blocks.FIRE)
			{
				continue;
			}
			for (EnumFacing.Axis axis : new EnumFacing.Axis[] { EnumFacing.Axis.X, EnumFacing.Axis.Z })
			{
				BNPortalShape shape = new BNPortalShape(world, candidate, axis);
				if (shape.isValid() && shape.calculateWidth() >= 2 && shape.calculateHeight() >= 3)
				{
					shape.createPortalBlocks(world);
					if (!player.capabilities.isCreativeMode)
					{
						stack.damageItem(1, player);
					}
					world.playSound(null, candidate, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F,
							world.rand.nextFloat() * 0.4F + 0.8F);
					event.setCanceled(true);
					return;
				}
			}
		}
	}

	private static boolean isFrame(Block block)
	{
		if (block == Blocks.OBSIDIAN)
		{
			return true;
		}
		net.minecraft.util.ResourceLocation id = block.getRegistryName();
		if (id == null)
		{
			return false;
		}
		String path = id.getPath();
		return path.contains("crying_obsidian") || path.contains("weeping_obsidian");
	}
}
