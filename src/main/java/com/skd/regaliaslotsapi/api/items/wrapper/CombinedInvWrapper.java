package com.skd.regaliaslotsapi.api.items.wrapper;

import net.minecraft.world.item.ItemStack;
import com.skd.regaliaslotsapi.api.items.IItemHandlerModifiable;

public class CombinedInvWrapper implements IItemHandlerModifiable {
  protected final IItemHandlerModifiable[] itemHandler;
  protected final int[] baseIndex;
  protected final int slotCount;

  public CombinedInvWrapper(IItemHandlerModifiable... itemHandler) {
    this.itemHandler = itemHandler;
    this.baseIndex = new int[itemHandler.length];
    int index = 0;
    for (int i = 0; i < itemHandler.length; i++) {
      this.baseIndex[i] = index;
      index += itemHandler[i].getSlots();
    }
    this.slotCount = index;
  }

  protected int getIndexForSlot(int slot) {
    if (slot < 0) {
      return -1;
    }
    for (int i = 0; i < this.baseIndex.length; i++) {
      if (slot - this.baseIndex[i] < this.itemHandler[i].getSlots()) {
        return i;
      }
    }
    return -1;
  }

  protected IItemHandlerModifiable getHandlerFromIndex(int index) {
    if (index < 0 || index >= this.itemHandler.length) {
      return this.itemHandler.length > 0 ? this.itemHandler[0] : null;
    }
    return this.itemHandler[index];
  }

  protected int getSlotFromIndex(int slot, int index) {
    if (index <= 0 || index >= this.baseIndex.length) {
      return slot;
    }
    return slot - this.baseIndex[index];
  }

  @Override
  public void setStackInSlot(int slot, ItemStack stack) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler != null) {
      handler.setStackInSlot(this.getSlotFromIndex(slot, index), stack);
    }
  }

  @Override
  public int getSlots() {
    return this.slotCount;
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler == null) {
      return ItemStack.EMPTY;
    }
    return handler.getStackInSlot(this.getSlotFromIndex(slot, index));
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler == null) {
      return stack;
    }
    return handler.insertItem(this.getSlotFromIndex(slot, index), stack, simulate);
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler == null) {
      return ItemStack.EMPTY;
    }
    return handler.extractItem(this.getSlotFromIndex(slot, index), amount, simulate);
  }

  @Override
  public int getSlotLimit(int slot) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler == null) {
      return 0;
    }
    return handler.getSlotLimit(this.getSlotFromIndex(slot, index));
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    int index = this.getIndexForSlot(slot);
    IItemHandlerModifiable handler = this.getHandlerFromIndex(index);
    if (handler == null) {
      return false;
    }
    return handler.isItemValid(this.getSlotFromIndex(slot, index), stack);
  }
}
