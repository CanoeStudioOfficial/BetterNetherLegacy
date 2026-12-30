package paulevs.betternether.entities;

import java.util.Calendar;

import javax.annotation.Nullable;

import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;

/**
 * Jungle skeleton ported from BetterNether 26.3.
 * Extends the vanilla skeleton so bow/melee combat AI follows the high-version Skeleton.
 */
public class EntityJungleSkeleton extends EntitySkeleton
{
	public EntityJungleSkeleton(World worldIn)
	{
		super(worldIn);
		this.isImmuneToFire = true;
		this.experienceValue = 5;
	}

	@Nullable
	@Override
	public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData livingdata)
	{
		livingdata = super.onInitialSpawn(difficulty, livingdata);
		this.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, this.getHandItem());
		this.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, this.getRandomOffhandItem());
		this.setEnchantmentBasedOnDifficulty(difficulty);
		this.setCombatTask();
		this.setCanPickUpLoot(this.rand.nextFloat() < 0.55F * difficulty.getClampedAdditionalDifficulty());
		if (this.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty())
		{
			Calendar calendar = this.world.getCurrentDate();
			if (calendar.get(Calendar.MONTH) + 1 == 10 && calendar.get(Calendar.DAY_OF_MONTH) == 31 && this.rand.nextFloat() < 0.25F)
			{
				this.setItemStackToSlot(EntityEquipmentSlot.HEAD,
						new ItemStack(this.rand.nextFloat() < 0.1F ? Blocks.LIT_PUMPKIN : Blocks.PUMPKIN));
				this.setDropChance(EntityEquipmentSlot.HEAD, 0.0F);
			}
		}
		return livingdata;
	}

	private ItemStack getHandItem()
	{
		int n = this.rand.nextInt(3);
		switch (n)
		{
			case 0:
			default:
				return new ItemStack(this.rand.nextBoolean() ? Items.WOODEN_SWORD : Items.STONE_SWORD);
			case 1:
				return new ItemStack(Items.BOW);
			case 2:
				return ItemStack.EMPTY;
		}
	}

	private ItemStack getRandomOffhandItem()
	{
		return this.rand.nextInt(8) == 0 ? new ItemStack(Items.SHIELD) : ItemStack.EMPTY;
	}

	@Override
	protected void dropLoot(boolean wasRecentlyHit, int lootingModifier, DamageSource source)
	{
		paulevs.betternether.loot.BNLootTables.drop(this, paulevs.betternether.loot.BNLootTables.JUNGLE_SKELETON, lootingModifier, source);
	}

	@Override
	protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier)
	{
		int arrows = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier);
		for (int i = 0; i < arrows; i++) this.entityDropItem(new ItemStack(Items.ARROW), 0.0F);
		int bones = this.rand.nextInt(3) + this.rand.nextInt(1 + lootingModifier * 2);
		for (int i = 0; i < bones; i++) this.entityDropItem(new ItemStack(Items.BONE), 0.0F);
	}
}
