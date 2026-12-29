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

package com.skd.regaliaslotsapi.api.items;

import com.skd.regaliaslotsapi.api.util.ValueIOSerializable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Fabric replacement for NeoForge's ItemStackHandler, using the
 * 26.1.2 {@link ValueOutput}/{@link ValueInput} serialization API.
 */
public class ItemStackHandler implements IItemHandler, IItemHandlerModifiable, ValueIOSerializable {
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
    if (stack.isEmpty() || !this.isItemValid(slot, stack)) {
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
  public void serialize(ValueOutput output) {
    ValueOutput.TypedOutputList<ItemStackWithSlot> list = output.list("Items", ItemStackWithSlot.CODEC);
    for (int i = 0; i < this.stacks.size(); i++) {
      ItemStack stack = this.stacks.get(i);
      if (!stack.isEmpty()) {
        list.add(new ItemStackWithSlot(i, stack));
      }
    }
    output.putInt("Size", this.stacks.size());
  }

  @Override
  public void deserialize(ValueInput input) {
    this.setSize(input.getIntOr("Size", this.stacks.size()));
    input.listOrEmpty("Items", ItemStackWithSlot.CODEC).forEach(item -> {
      if (item.isValidInContainer(this.stacks.size())) {
        this.stacks.set(item.slot(), item.stack());
      }
    });
    this.onLoad();
  }

  /**
   * Legacy NBT bridge, kept for callers that still exchange {@link CompoundTag}s.
   */
  @Deprecated
  public CompoundTag serializeNBT(HolderLookup.Provider provider) {
    ListTag nbtTagList = new ListTag();
    for (int i = 0; i < this.stacks.size(); i++) {
      ItemStack stack = this.stacks.get(i);
      if (!stack.isEmpty()) {
        CompoundTag itemTag = new CompoundTag();
        itemTag.putInt("Slot", i);
        ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, stack).ifSuccess(tag -> itemTag.put("Stack", tag));
        nbtTagList.add(itemTag);
      }
    }
    CompoundTag nbt = new CompoundTag();
    nbt.put("Items", nbtTagList);
    nbt.putInt("Size", this.stacks.size());
    return nbt;
  }

  /**
   * Legacy NBT bridge, kept for callers that still exchange {@link CompoundTag}s.
   */
  @Deprecated
  public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
    this.setSize(nbt.getIntOr("Size", this.stacks.size()));
    nbt.getListOrEmpty("Items").compoundStream().forEach(itemTags -> {
      int slot = itemTags.getIntOr("Slot", -1);
      if (slot >= 0 && slot < this.stacks.size()) {
        ItemStack[] stack = {ItemStack.EMPTY};
        Tag tag = itemTags.get("Stack");
        if (tag != null) {
          ItemStack.CODEC.decode(NbtOps.INSTANCE, tag).ifSuccess(result -> stack[0] = result.getFirst());
        }
        this.stacks.set(slot, stack[0]);
      }
    });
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
