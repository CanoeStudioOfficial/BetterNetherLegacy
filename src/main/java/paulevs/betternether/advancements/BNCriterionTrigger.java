package paulevs.betternether.advancements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;

import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

/**
 * Generic BetterNether criterion trigger without additional conditions.
 */
public class BNCriterionTrigger implements ICriterionTrigger<BNCriterionTrigger.Instance>
{
	private final ResourceLocation id;
	private final Map<PlayerAdvancements, List<ICriterionTrigger.Listener<Instance>>> listeners = new HashMap<PlayerAdvancements, List<ICriterionTrigger.Listener<Instance>>>();

	public BNCriterionTrigger(String name)
	{
		this.id = new ResourceLocation("betternether", name);
	}

	@Override
	public ResourceLocation getId()
	{
		return this.id;
	}

	@Override
	public void addListener(PlayerAdvancements playerAdvancementsIn, ICriterionTrigger.Listener<Instance> listener)
	{
		List<ICriterionTrigger.Listener<Instance>> list = this.listeners.get(playerAdvancementsIn);
		if (list == null)
		{
			list = new ArrayList<ICriterionTrigger.Listener<Instance>>();
			this.listeners.put(playerAdvancementsIn, list);
		}
		list.add(listener);
	}

	@Override
	public void removeListener(PlayerAdvancements playerAdvancementsIn, ICriterionTrigger.Listener<Instance> listener)
	{
		List<ICriterionTrigger.Listener<Instance>> list = this.listeners.get(playerAdvancementsIn);
		if (list != null)
		{
			list.remove(listener);
			if (list.isEmpty())
			{
				this.listeners.remove(playerAdvancementsIn);
			}
		}
	}

	@Override
	public void removeAllListeners(PlayerAdvancements playerAdvancementsIn)
	{
		this.listeners.remove(playerAdvancementsIn);
	}

	@Override
	public Instance deserializeInstance(JsonObject json, JsonDeserializationContext context)
	{
		return new Instance(this.id);
	}

	public void trigger(EntityPlayerMP player)
	{
		List<ICriterionTrigger.Listener<Instance>> list = this.listeners.get(player.getAdvancements());
		if (list == null || list.isEmpty())
		{
			return;
		}
		List<ICriterionTrigger.Listener<Instance>> matched = new ArrayList<ICriterionTrigger.Listener<Instance>>(list);
		for (ICriterionTrigger.Listener<Instance> listener : matched)
		{
			listener.grantCriterion(player.getAdvancements());
		}
	}

	public static class Instance extends AbstractCriterionInstance
	{
		public Instance(ResourceLocation criterionIn)
		{
			super(criterionIn);
		}

		@Override
		public boolean equals(Object object)
		{
			if (this == object)
			{
				return true;
			}
			if (object == null || this.getClass() != object.getClass())
			{
				return false;
			}
			Instance other = (Instance) object;
			return this.getId().equals(other.getId());
		}

		@Override
		public int hashCode()
		{
			return this.getId().hashCode();
		}
	}
}
