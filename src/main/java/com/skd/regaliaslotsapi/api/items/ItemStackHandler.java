package com.skd.regaliaslotsapi.api.items;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import com.skd.regaliaslotsapi.api.util.INBTSerializable;

public class ItemStackHandler implements IItemHandler, IItemHandlerModifiable, INBTSerializable<CompoundTag> {
  protected NonNullList<ItemStack> stacks;

  public ItemStackHandler() {
    this(1);
  }

  public ItemStackHandler(int size) {
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
  }

  public ItemStackHandler(NonNullList<ItemStack> stacks) {
    this.stacks = stacks;
  }

  public void setSize(int size) {
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
  }

  @Override
  public void setStackInSlot(int slot, ItemStack stack) {
    this.validateSlotIndex(slot);
    this.stacks.set(slot, stack);
    this.onContentsChanged(slot);
  }

  @Override
  public int getSlots() {
    return this.stacks.size();
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    this.validateSlotIndex(slot);
    return this.stacks.get(slot);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    if (!this.isItemValid(slot, stack)) {
      return stack;
    }
    this.validateSlotIndex(slot);
    ItemStack existing = this.stacks.get(slot);
    int limit = this.getStackLimit(slot, stack);
    if (!existing.isEmpty()) {
      if (!ItemStack.isSameItemSameComponents(stack, existing)) {
        return stack;
      }
      limit -= existing.getCount();
    }
    if (limit <= 0) {
      return stack;
    }
    boolean reachedLimit = stack.getCount() > limit;
    if (!simulate) {
      if (existing.isEmpty()) {
        this.stacks.set(slot, reachedLimit ? stack.copyWithCount(limit) : stack.copy());
      } else {
        existing.grow(reachedLimit ? limit : stack.getCount());
      }
      this.onContentsChanged(slot);
    }
    return reachedLimit ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    if (amount <= 0) {
      return ItemStack.EMPTY;
    }
    this.validateSlotIndex(slot);
    ItemStack existing = this.stacks.get(slot);
    if (existing.isEmpty()) {
      return ItemStack.EMPTY;
    }
    int toExtract = Math.min(amount, existing.getMaxStackSize());
    if (existing.getCount() <= toExtract) {
      if (!simulate) {
        this.stacks.set(slot, ItemStack.EMPTY);
        this.onContentsChanged(slot);
        return existing;
      }
      return existing.copy();
    }
    if (!simulate) {
      this.stacks.set(slot, existing.copyWithCount(existing.getCount() - toExtract));
      this.onContentsChanged(slot);
    }
    return existing.copyWithCount(toExtract);
  }

  @Override
  public int getSlotLimit(int slot) {
    return 64;
  }

  protected int getStackLimit(int slot, ItemStack stack) {
    return Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return true;
  }

  @Override
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    ListTag listTag = new ListTag();
    for (int i = 0; i < this.stacks.size(); i++) {
      ItemStack stack = this.stacks.get(i);
      if (!stack.isEmpty()) {
        CompoundTag itemTag = new CompoundTag();
        itemTag.putInt("Slot", i);
        listTag.add(stack.save(provider, itemTag));
      }
    }
    CompoundTag nbt = new CompoundTag();
    nbt.put("Items", listTag);
    nbt.putInt("Size", this.stacks.size());
    return nbt;
  }

  @Override
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
    int size = nbt.contains("Size", Tag.TAG_INT) ? nbt.getInt("Size") : this.stacks.size();
    this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    ListTag listTag = nbt.getList("Items", Tag.TAG_COMPOUND);
    for (int i = 0; i < listTag.size(); i++) {
      CompoundTag itemTag = listTag.getCompound(i);
      int slot = itemTag.getInt("Slot");
      if (slot >= 0 && slot < this.stacks.size()) {
        ItemStack.parse(provider, itemTag).ifPresent(stack -> this.stacks.set(slot, stack));
      }
    }
    this.onLoad();
  }

  protected void validateSlotIndex(int slot) {
    if (slot < 0 || slot >= this.stacks.size()) {
      throw new RuntimeException("Slot " + slot + " not in valid range - [0," + this.stacks.size() + ")");
    }
  }

  protected void onLoad() {
  }

  protected void onContentsChanged(int slot) {
  }
}
