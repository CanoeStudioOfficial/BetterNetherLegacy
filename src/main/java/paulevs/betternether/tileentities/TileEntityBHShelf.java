package paulevs.betternether.tileentities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;

public class TileEntityBHShelf extends TileEntity implements IInventory
{
	private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);

	public boolean addItem(ItemStack stack)
	{
		for (int i = 0; i < this.items.size(); i++)
		{
			if (this.items.get(i).isEmpty())
			{
				this.items.set(i, stack.copy());
				this.markDirty();
				return true;
			}
		}
		return false;
	}

	public ItemStack removeLast()
	{
		for (int i = this.items.size() - 1; i >= 0; i--)
		{
			if (!this.items.get(i).isEmpty())
			{
				ItemStack stack = this.items.get(i);
				this.items.set(i, ItemStack.EMPTY);
				this.markDirty();
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	public int getFilledSlots()
	{
		int count = 0;
		for (ItemStack stack : this.items)
		{
			if (!stack.isEmpty())
			{
				count++;
			}
		}
		return count;
	}

	@Override
	public int getSizeInventory()
	{
		return 3;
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
		return this.items.get(index);
	}

	@Override
	public ItemStack decrStackSize(int index, int count)
	{
		ItemStack stack = this.items.get(index);
		if (!stack.isEmpty())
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
				if (stack.isEmpty())
				{
					this.items.set(index, ItemStack.EMPTY);
				}
			}
			this.markDirty();
			return result;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeStackFromSlot(int index)
	{
		ItemStack stack = this.items.get(index);
		this.items.set(index, ItemStack.EMPTY);
		this.markDirty();
		return stack;
	}

	@Override
	public void setInventorySlotContents(int index, ItemStack stack)
	{
		this.items.set(index, stack);
		this.markDirty();
	}

	@Override
	public int getInventoryStackLimit()
	{
		return 64;
	}

	@Override
	public boolean isUsableByPlayer(EntityPlayer player)
	{
		return this.world.getTileEntity(this.pos) == this && player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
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
	public String getName()
	{
		return "shelf";
	}

	@Override
	public boolean hasCustomName()
	{
		return false;
	}

	@Override
	public ITextComponent getDisplayName()
	{
		return new TextComponentString(this.getName());
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound)
	{
		super.writeToNBT(compound);
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < this.items.size(); i++)
		{
			if (!this.items.get(i).isEmpty())
			{
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("Slot", (byte) i);
				this.items.get(i).writeToNBT(tag);
				list.appendTag(tag);
			}
		}
		compound.setTag("Items", list);
		return compound;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound)
	{
		super.readFromNBT(compound);
		this.clear();
		NBTTagList list = compound.getTagList("Items", 10);
		for (int i = 0; i < list.tagCount(); i++)
		{
			NBTTagCompound tag = list.getCompoundTagAt(i);
			int slot = tag.getByte("Slot") & 255;
			if (slot < this.items.size())
			{
				this.items.set(slot, new ItemStack(tag));
			}
		}
	}
}
