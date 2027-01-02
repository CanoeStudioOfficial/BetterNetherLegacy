package paulevs.betternether.advancements;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.minecraft.advancements.ICriterionTrigger;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.advancements.critereon.AbstractCriterionInstance;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import paulevs.betternether.compat.ModernCompat;

/**
 * BetterNether criterion trigger fired when obsidian is converted by a lightning rod.
 */
public class ConvertByLightningTrigger implements ICriterionTrigger<ConvertByLightningTrigger.Instance>
{
	public static final ResourceLocation ID = new ResourceLocation("betternether", "convert_by_lightning");
	private final Map<PlayerAdvancements, List<ICriterionTrigger.Listener<Instance>>> listeners = new HashMap<PlayerAdvancements, List<ICriterionTrigger.Listener<Instance>>>();

	@Override
	public ResourceLocation getId()
	{
		return ID;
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
		MatchTarget target = MatchTarget.ANY;
		if (json != null && json.has("item") && !json.get("item").isJsonNull())
		{
			target = parseTarget(json.get("item"));
		}
		return new Instance(ID, target);
	}

	private static MatchTarget parseTarget(JsonElement element)
	{
		if (element.isJsonPrimitive())
		{
			return MatchTarget.of(new ResourceLocation(element.getAsString()));
		}
		if (!element.isJsonObject())
		{
			throw new JsonSyntaxException("Expected item predicate to be a JSON object");
		}
		JsonObject object = element.getAsJsonObject();
		if (object.has("items"))
		{
			List<ResourceLocation> ids = new ArrayList<ResourceLocation>();
			JsonElement items = object.get("items");
			if (items.isJsonPrimitive())
			{
				ids.add(new ResourceLocation(items.getAsString()));
			}
			else if (items.isJsonArray())
			{
				JsonArray array = items.getAsJsonArray();
				for (JsonElement item : array)
				{
					ids.add(new ResourceLocation(item.getAsString()));
				}
			}
			if (!ids.isEmpty())
			{
				return MatchTarget.of(ids);
			}
		}
		try
		{
			ItemPredicate predicate = ItemPredicate.deserialize(object);
			ResourceLocation id = object.has("item") ? new ResourceLocation(JsonUtils.getString(object, "item")) : null;
			return MatchTarget.of(predicate, id);
		}
		catch (JsonSyntaxException exception)
		{
			if (object.has("item"))
			{
				return MatchTarget.of(new ResourceLocation(JsonUtils.getString(object, "item")));
			}
			throw exception;
		}
	}

	public void trigger(EntityPlayerMP player, ItemStack stack)
	{
		List<ICriterionTrigger.Listener<Instance>> list = this.listeners.get(player.getAdvancements());
		if (list == null || list.isEmpty())
		{
			return;
		}
		List<ICriterionTrigger.Listener<Instance>> matched = new ArrayList<ICriterionTrigger.Listener<Instance>>();
		for (ICriterionTrigger.Listener<Instance> listener : list)
		{
			if (listener.getCriterionInstance().test(stack))
			{
				matched.add(listener);
			}
		}
		for (ICriterionTrigger.Listener<Instance> listener : matched)
		{
			listener.grantCriterion(player.getAdvancements());
		}
	}

	public static class Instance extends AbstractCriterionInstance
	{
		private final MatchTarget target;

		public Instance(ResourceLocation criterionIn, MatchTarget target)
		{
			super(criterionIn);
			this.target = target;
		}

		public boolean test(ItemStack stack)
		{
			return this.target.test(stack);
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
			return this.getId().equals(other.getId()) && this.target.equals(other.target);
		}

		@Override
		public int hashCode()
		{
			return this.getId().hashCode() * 31 + this.target.hashCode();
		}
	}

	private static class MatchTarget
	{
		public static final MatchTarget ANY = new MatchTarget(null, null, null);
		private final ItemPredicate predicate;
		private final ResourceLocation id;
		private final List<ResourceLocation> ids;

		private MatchTarget(ItemPredicate predicate, ResourceLocation id, List<ResourceLocation> ids)
		{
			this.predicate = predicate;
			this.id = id;
			this.ids = ids;
		}

		public static MatchTarget of(ResourceLocation id)
		{
			return new MatchTarget(null, id, null);
		}

		public static MatchTarget of(List<ResourceLocation> ids)
		{
			return new MatchTarget(null, null, ids);
		}

		public static MatchTarget of(ItemPredicate predicate, ResourceLocation id)
		{
			return new MatchTarget(predicate, id, null);
		}

		public boolean test(ItemStack stack)
		{
			if (this == ANY)
			{
				return true;
			}
			if (stack == null || stack.isEmpty())
			{
				return false;
			}
			if (this.predicate != null && this.predicate.test(stack))
			{
				return true;
			}
			if (this.id != null && matches(stack.getItem(), this.id))
			{
				return true;
			}
			if (this.ids != null)
			{
				for (ResourceLocation target : this.ids)
				{
					if (matches(stack.getItem(), target))
					{
						return true;
					}
				}
			}
			return false;
		}

		private static boolean matches(Item item, ResourceLocation target)
		{
			ResourceLocation id = item.getRegistryName();
			if (id == null)
			{
				return false;
			}
			if (id.equals(target))
			{
				return true;
			}
			if (target.getPath().equals("crying_obsidian") && id.getPath().equals("crying_obsidian"))
			{
				return isRetroFutureNamespace(id.getNamespace()) || "minecraft".equals(id.getNamespace()) || "minecraft".equals(target.getNamespace());
			}
			return isRetroFutureNamespace(id.getNamespace()) && isRetroFutureNamespace(target.getNamespace())
					&& id.getPath().equals(target.getPath());
		}

		private static boolean isRetroFutureNamespace(String namespace)
		{
			return ModernCompat.isRetroFutureNamespace(namespace)
					|| "farmers_future_delight".equals(namespace);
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
			MatchTarget other = (MatchTarget) object;
			return String.valueOf(this.id).equals(String.valueOf(other.id))
					&& String.valueOf(this.ids).equals(String.valueOf(other.ids))
					&& this.predicate == other.predicate;
		}

		@Override
		public int hashCode()
		{
			int result = this.id != null ? this.id.hashCode() : 0;
			result = 31 * result + (this.ids != null ? this.ids.hashCode() : 0);
			return result;
		}
	}
}
