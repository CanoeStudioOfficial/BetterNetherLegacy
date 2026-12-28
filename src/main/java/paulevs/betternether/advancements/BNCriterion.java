package paulevs.betternether.advancements;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.ICriterionTrigger;

/**
 * BetterNether custom criterion triggers registered in 1.12.2 Forge.
 */
public final class BNCriterion
{
	public static final BNCriterionTrigger BREW_BLUE = register(new BNCriterionTrigger("brew_blue"));
	public static final BNCriterionTrigger USED_FORGE = register(new BNCriterionTrigger("used_forge"));
	public static final BNCriterionTrigger DISTURBED_WISP = register(new BNCriterionTrigger("disturbed_wisp"));
	public static final BNCriterionTrigger BURNED_GLOOMSCULK_CRYSTAL = register(new BNCriterionTrigger("burned_gloomsculk_crystal"));
	public static final BNCriterionTrigger WISP_SHED_EXPERIENCE = register(new BNCriterionTrigger("wisp_shed_experience"));
	public static final ConvertByLightningTrigger CONVERT_BY_LIGHTNING = register(new ConvertByLightningTrigger());

	private BNCriterion() {}

	public static void init() {}

	private static <T extends ICriterionTrigger<?>> T register(T trigger)
	{
		CriteriaTriggers.register(trigger);
		return trigger;
	}
}
