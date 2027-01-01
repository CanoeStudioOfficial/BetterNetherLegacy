package paulevs.betternether.client;

import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import paulevs.betternether.entities.EntityBHBBoatFFD;
import paulevs.betternether.items.BoatsFFDRegister;
import xy177.farmersfuturedelight.client.model.ModelFutureBoat;

@SideOnly(Side.CLIENT)
public class RenderBHBBoatFFD extends RenderBoat
{
	private final ModelFutureBoat boat = new ModelFutureBoat(false, false);
	private final ModelFutureBoat chestBoat = new ModelFutureBoat(false, true);
	private final ModelFutureBoat raft = new ModelFutureBoat(true, false);
	private final ModelFutureBoat chestRaft = new ModelFutureBoat(true, true);

	public RenderBHBBoatFFD(RenderManager manager)
	{
		super(manager);
	}

	private void selectModel(EntityBHBBoatFFD entity)
	{
		boolean raftShape = BoatsFFDRegister.isRaft(entity.getBnWood());
		if (raftShape)
		{
			this.modelBoat = entity.hasChest() ? this.chestRaft : this.raft;
		}
		else
		{
			this.modelBoat = entity.hasChest() ? this.chestBoat : this.boat;
		}
	}

	@Override
	public void doRender(EntityBoat entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
		if (entity instanceof EntityBHBBoatFFD)
		{
			this.selectModel((EntityBHBBoatFFD) entity);
		}
		super.doRender(entity, x, y, z, entityYaw, partialTicks);
	}

	@Override
	public void renderMultipass(EntityBoat entity, double x, double y, double z, float entityYaw, float partialTicks)
	{
		if (entity instanceof EntityBHBBoatFFD)
		{
			this.selectModel((EntityBHBBoatFFD) entity);
		}
		super.renderMultipass(entity, x, y, z, entityYaw, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityBoat entity)
	{
		if (entity instanceof EntityBHBBoatFFD)
		{
			EntityBHBBoatFFD boat = (EntityBHBBoatFFD) entity;
			String suffix = BoatsFFDRegister.isRaft(boat.getBnWood()) ? "raft" : "boat";
			if (boat.hasChest())
			{
				return new ResourceLocation("betternether",
						"textures/entity/chest_boat/" + boat.getBnWood() + "_chest_" + suffix + ".png");
			}
			return new ResourceLocation("betternether",
					"textures/entity/boat/" + boat.getBnWood() + "_" + suffix + ".png");
		}
		return super.getEntityTexture(entity);
	}
}
