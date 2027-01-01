package paulevs.betternether.items;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;
import paulevs.betternether.entities.EntityBHBBoatFFD;

public class ItemBHBBoatFFD extends Item
{
	private final String wood;
	private final boolean chest;

	public ItemBHBBoatFFD(String wood, boolean chest)
	{
		this.wood = wood;
		this.chest = chest;
		this.setMaxStackSize(1);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	public String getWood()
	{
		return this.wood;
	}

	public boolean hasChest()
	{
		return this.chest;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn)
	{
		ItemStack stack = playerIn.getHeldItem(handIn);
		float f = 1.0F;
		float pitch = playerIn.rotationPitch;
		float yaw = playerIn.rotationYaw;
		double x = playerIn.posX;
		double y = playerIn.posY + (double) playerIn.getEyeHeight();
		double z = playerIn.posZ;
		Vec3d vec3d = new Vec3d(x, y, z);
		float f1 = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
		float f2 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
		float f3 = -MathHelper.cos(-pitch * 0.017453292F);
		float f4 = MathHelper.sin(-pitch * 0.017453292F);
		float f5 = f2 * f3;
		float f6 = f1 * f3;
		double reach = 5.0D;
		Vec3d vec3d1 = vec3d.add((double) f5 * reach, (double) f4 * reach, (double) f6 * reach);
		RayTraceResult ray = worldIn.rayTraceBlocks(vec3d, vec3d1, true);

		if (ray == null)
		{
			return new ActionResult<ItemStack>(EnumActionResult.PASS, stack);
		}
		Vec3d look = playerIn.getLook(1.0F);
		boolean blocked = false;
		List<Entity> entities = worldIn.getEntitiesWithinAABBExcludingEntity(playerIn,
				playerIn.getEntityBoundingBox().expand(look.x * reach, look.y * reach, look.z * reach).grow(1.0D));
		for (Entity entity : entities)
		{
			if (entity.canBeCollidedWith())
			{
				AxisAlignedBB box = entity.getEntityBoundingBox().grow((double) entity.getCollisionBorderSize());
				if (box.contains(vec3d))
				{
					blocked = true;
				}
			}
		}
		if (blocked)
		{
			return new ActionResult<ItemStack>(EnumActionResult.PASS, stack);
		}
		if (ray.typeOfHit != RayTraceResult.Type.BLOCK)
		{
			return new ActionResult<ItemStack>(EnumActionResult.PASS, stack);
		}
		EntityBHBBoatFFD boat = new EntityBHBBoatFFD(worldIn, this.wood, this.chest);
		boat.setPosition(ray.hitVec.x, ray.hitVec.y, ray.hitVec.z);
		boat.rotationYaw = yaw;
		if (!worldIn.getCollisionBoxes(boat, boat.getEntityBoundingBox().grow(-0.1D)).isEmpty())
		{
			return new ActionResult<ItemStack>(EnumActionResult.FAIL, stack);
		}
		if (!worldIn.isRemote)
		{
			worldIn.spawnEntity(boat);
		}
		if (!playerIn.capabilities.isCreativeMode)
		{
			stack.shrink(1);
		}
		playerIn.addStat(StatList.getObjectUseStats(this));
		return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
	}
}
