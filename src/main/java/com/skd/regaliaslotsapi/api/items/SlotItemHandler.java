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

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Fabric replacement for NeoForge's SlotItemHandler, adapted to the
 * 26.1.2 {@link Slot} API.
 */
public class SlotItemHandler extends Slot {
  private static final Container EMPTY = new SimpleContainer(0);
  private final IItemHandler itemHandler;
  protected final int index;
  private Identifier background;

  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
    super(EMPTY, index, xPosition, yPosition);
    this.itemHandler = itemHandler;
    this.index = index;
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return this.itemHandler.isItemValid(this.index, stack);
  }

  @Override
  public ItemStack getItem() {
    return this.itemHandler.getStackInSlot(this.index);
  }

  @Override
  public void set(ItemStack stack) {
    if (this.itemHandler instanceof IItemHandlerModifiable modifiable) {
      modifiable.setStackInSlot(this.index, stack);
    }
    this.setChanged();
  }

  public void initialize(ItemStack stack) {
    if (this.itemHandler instanceof IItemHandlerModifiable modifiable) {
      modifiable.setStackInSlot(this.index, stack);
    }
    this.setChanged();
  }

  @Override
  public void onQuickCraft(ItemStack oldStack, ItemStack newStack) {
  }

  @Override
  public int getMaxStackSize() {
    return this.itemHandler.getSlotLimit(this.index);
  }

  @Override
  public int getMaxStackSize(ItemStack stack) {
    ItemStack maxAdd = stack.copy();
    maxAdd.setCount(stack.getMaxStackSize());
    ItemStack current = this.itemHandler.getStackInSlot(this.index);
    if (this.itemHandler instanceof IItemHandlerModifiable modifiable) {
      modifiable.setStackInSlot(this.index, ItemStack.EMPTY);
      ItemStack remainder = this.itemHandler.insertItem(this.index, maxAdd, true);
      modifiable.setStackInSlot(this.index, current);
      return stack.getMaxStackSize() - remainder.getCount();
    }
    return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
  }

  @Override
  public boolean mayPickup(Player player) {
    return !this.itemHandler.extractItem(this.index, 1, true).isEmpty();
  }

  @Override
  public ItemStack remove(int amount) {
    return this.itemHandler.extractItem(this.index, amount, false);
  }

  public IItemHandler getItemHandler() {
    return this.itemHandler;
  }

  /**
   * @return the index of this slot in its item handler
   */
  public int getSlotIndex() {
    return this.index;
  }

  /**
   * Sets the icon drawn when this slot is empty.
   */
  public Slot setBackground(Identifier sprite) {
    this.background = sprite;
    return this;
  }

  @Override
  public Identifier getNoItemIcon() {
    return this.background != null ? this.background : super.getNoItemIcon();
  }
}
