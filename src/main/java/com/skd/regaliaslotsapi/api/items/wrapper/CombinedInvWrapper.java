/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of RegaliaSlotsApi, a mod made for Minecraft.
 *
 * RegaliaSlotsApi is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * RegaliaSlotsApi is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api.items.wrapper;

import com.skd.regaliaslotsapi.api.items.IItemHandlerModifiable;
import net.minecraft.world.item.ItemStack;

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
