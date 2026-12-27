package paulevs.betternether.items;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import paulevs.betternether.BetterNether;

public class BNItemSpawnEgg extends Item
{
	private final Class<? extends Entity> entityClass;

	public BNItemSpawnEgg(String name, Class<? extends Entity> entityClass)
	{
		this.entityClass = entityClass;
		this.setRegistryName(name);
		this.setTranslationKey(name);
		this.setCreativeTab(BetterNether.BN_TAB);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn)
	{
		ItemStack stack = playerIn.getHeldItem(handIn);
		if (!worldIn.isRemote)
		{
			try
			{
				Entity entity = this.entityClass.getConstructor(World.class).newInstance(worldIn);
				Vec3d look = playerIn.getLookVec();
				entity.setLocationAndAngles(playerIn.posX + look.x * 2.0D, playerIn.posY, playerIn.posZ + look.z * 2.0D, playerIn.rotationYaw, 0.0F);
				worldIn.spawnEntity(entity);
				if (!playerIn.isCreative())
				{
					stack.shrink(1);
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
		}
		return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
	}
}
