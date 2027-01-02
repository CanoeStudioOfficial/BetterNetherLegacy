package paulevs.betternether.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import paulevs.betternether.items.BoatsFFDRegister;
import xy177.farmersfuturedelight.common.entity.EntityFutureBoat;

/**
 * FFD 路径的 BN 船只实体：复用 FFD EntityFutureBoat 的物理/交互，支持自定义木材与箱子船储物。
 */
public class EntityBHBBoatFFD extends EntityFutureBoat implements IInventory
{
	private static final DataParameter<String> BN_WOOD = EntityDataManager.createKey(EntityBHBBoatFFD.class, DataSerializers.STRING);
	private static final DataParameter<Boolean> BN_CHEST = EntityDataManager.createKey(EntityBHBBoatFFD.class, DataSerializers.BOOLEAN);

	private final NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
	private final InvWrapper itemHandler = new InvWrapper(this);
	private boolean transferring;

	public EntityBHBBoatFFD(World worldIn)
	{
		super(worldIn);
	}

	public EntityBHBBoatFFD(World worldIn, String wood, boolean chest)
	{
		super(worldIn);
		this.setBnWood(wood);
		this.setBnChest(chest);
	}

	@Override
	protected void entityInit()
	{
		super.entityInit();
		this.dataManager.register(BN_WOOD, "oak");
		this.dataManager.register(BN_CHEST, Boolean.FALSE);
	}

	@Override
	public EntityFutureBoat.Wood getWood()
	{
		return BoatsFFDRegister.isRaft(this.getBnWood()) ? EntityFutureBoat.Wood.BAMBOO : EntityFutureBoat.Wood.OAK;
	}

	public String getBnWood()
	{
		String wood = this.dataManager.get(BN_WOOD);
		return wood == null ? "oak" : wood;
	}

	public void setBnWood(String wood)
	{
		this.dataManager.set(BN_WOOD, wood == null ? "oak" : wood);
	}

	public boolean hasChest()
	{
		return this.dataManager.get(BN_CHEST).booleanValue();
	}

	public void setBnChest(boolean chest)
	{
		this.dataManager.set(BN_CHEST, Boolean.valueOf(chest));
	}

	@Override
	public Item getItemBoat()
	{
		Item item = BoatsFFDRegister.getItem(this.getBnWood(), this.hasChest());
		return item != null ? item : super.getItemBoat();
	}

	@Override
	public ItemStack getPickedResult(RayTraceResult target)
	{
		Item item = this.getItemBoat();
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	@Override
	public ITextComponent getDisplayName()
	{
		if (this.hasCustomName())
		{
			return super.getDisplayName();
		}
		Item item = this.getItemBoat();
		if (item == null)
		{
			return super.getDisplayName();
		}
		return new TextComponentTranslation(new ItemStack(item).getTranslationKey() + ".name");
	}

	@Override
	protected boolean canFitPassenger(Entity passenger)
	{
		return this.getPassengers().isEmpty();
	}

	@Override
	public boolean processInitialInteract(EntityPlayer player, EnumHand hand)
	{
		if (!this.hasChest())
		{
			return super.processInitialInteract(player, hand);
		}
		if (player.isSneaking() || !this.canFitPassenger(player))
		{
			this.openStorage(player);
			return true;
		}
		return super.processInitialInteract(player, hand);
	}

	public void openStorage(EntityPlayer player)
	{
		if (!this.world.isRemote && this.isUsableByPlayer(player))
		{
			player.displayGUIChest(this);
		}
	}

	@Override
	public void setDead()
	{
		if (!this.world.isRemote && !this.isDead && !this.transferring && this.hasChest())
		{
			net.minecraft.inventory.InventoryHelper.dropInventoryItems(this.world, this, this);
			this.clear();
		}
		super.setDead();
	}

	@Override
	public Entity changeDimension(int dimensionIn, net.minecraftforge.common.util.ITeleporter teleporter)
	{
		this.transferring = true;
		try
		{
			return super.changeDimension(dimensionIn, teleporter);
		}
		finally
		{
			this.transferring = false;
		}
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound)
	{
		super.writeEntityToNBT(compound);
		compound.setString("BnWood", this.getBnWood());
		compound.setBoolean("BnChest", this.hasChest());
		if (this.hasChest())
		{
			net.minecraft.inventory.ItemStackHelper.saveAllItems(compound, this.items);
		}
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound)
	{
		super.readEntityFromNBT(compound);
		if (compound.hasKey("BnWood"))
		{
			this.setBnWood(compound.getString("BnWood"));
		}
		if (compound.hasKey("BnChest"))
		{
			this.setBnChest(compound.getBoolean("BnChest"));
		}
		if (compound.hasKey("Items", 9))
		{
			this.items.clear();
			net.minecraft.inventory.ItemStackHelper.loadAllItems(compound, this.items);
		}
	}

	// IInventory
	@Override
	public int getSizeInventory()
	{
		return this.items.size();
	}

	@Override
	public boolean isEmpty()
	{
		for (ItemStack stack : this.items)
		{
			if (!stack.isEmpty())
			{
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getStackInSlot(int index)
	{
		return index >= 0 && index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
	}

	@Override
	public ItemStack decrStackSize(int index, int count)
	{
		ItemStack stack = this.getStackInSlot(index);
		if (!stack.isEmpty() && count > 0)
		{
			ItemStack result;
			if (stack.getCount() <= count)
			{
				result = stack;
				this.items.set(index, ItemStack.EMPTY);
			}
			else
			{
				result = stack.splitStack(count);
			}
			this.markDirty();
			return result;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeStackFromSlot(int index)
	{
		ItemStack stack = this.getStackInSlot(index);
		if (!stack.isEmpty())
		{
			this.items.set(index, ItemStack.EMPTY);
			this.markDirty();
		}
		return stack;
	}

	@Override
	public void setInventorySlotContents(int index, ItemStack stack)
	{
		if (index >= 0 && index < this.items.size())
		{
			this.items.set(index, stack);
			this.markDirty();
		}
	}

	@Override
	public int getInventoryStackLimit()
	{
		return 64;
	}

	@Override
	public void markDirty()
	{
	}

	@Override
	public boolean isUsableByPlayer(EntityPlayer player)
	{
		return this.isEntityAlive() && player.getDistanceSq(this) <= 64.0D;
	}

	@Override
	public void openInventory(EntityPlayer player)
	{
	}

	@Override
	public void closeInventory(EntityPlayer player)
	{
	}

	@Override
	public boolean isItemValidForSlot(int index, ItemStack stack)
	{
		return true;
	}

	@Override
	public int getField(int id)
	{
		return 0;
	}

	@Override
	public void setField(int id, int value)
	{
	}

	@Override
	public int getFieldCount()
	{
		return 0;
	}

	@Override
	public void clear()
	{
		for (int i = 0; i < this.items.size(); i++)
		{
			this.items.set(i, ItemStack.EMPTY);
		}
	}

	@Override
	public boolean hasCapability(Capability<?> capability, EnumFacing facing)
	{
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
	}

	@Override
	public <T> T getCapability(Capability<T> capability, EnumFacing facing)
	{
		if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY)
		{
			return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this.itemHandler);
		}
		return super.getCapability(capability, facing);
	}
}
