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

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ItemHandlerHelper {

  public ItemHandlerHelper() {
  }

  public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
    if (dest == null || stack.isEmpty()) {
      return stack;
    }
    for (int i = 0; i < dest.getSlots(); i++) {
      stack = dest.insertItem(i, stack, simulate);
      if (stack.isEmpty()) {
        return ItemStack.EMPTY;
      }
    }
    return stack;
  }

  public static ItemStack insertItemStacked(IItemHandler dest, ItemStack stack, boolean simulate) {
    if (dest == null || stack.isEmpty()) {
      return stack;
    }
    if (!stack.isStackable()) {
      return insertItem(dest, stack, simulate);
    }
    for (int i = 0; i < dest.getSlots(); i++) {
      ItemStack slotStack = dest.getStackInSlot(i);
      if (ItemStack.isSameItemSameComponents(slotStack, stack)) {
        stack = dest.insertItem(i, stack, simulate);
        if (stack.isEmpty()) {
          return ItemStack.EMPTY;
        }
      }
    }
    for (int i = 0; i < dest.getSlots(); i++) {
      if (dest.getStackInSlot(i).isEmpty()) {
        stack = dest.insertItem(i, stack, simulate);
        if (stack.isEmpty()) {
          return ItemStack.EMPTY;
        }
      }
    }
    return stack;
  }

  public static void giveItemToPlayer(Player player, ItemStack stack) {
    giveItemToPlayer(player, stack, -1);
  }

  public static void giveItemToPlayer(Player player, ItemStack stack, int preferredSlot) {
    if (stack.isEmpty()) {
      return;
    }
    ItemStack remainder = stack;
    if (preferredSlot >= 0 && preferredSlot < player.getInventory().getContainerSize()) {
      remainder = insertIntoPlayerInventory(player, remainder, preferredSlot, preferredSlot + 1);
    }
    if (!remainder.isEmpty()) {
      remainder = insertIntoPlayerInventory(player, remainder, 0, player.getInventory().getContainerSize());
    }
    if (!remainder.isEmpty() && !player.level().isClientSide()) {
      ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), remainder);
      entity.setNoPickUpDelay();
      player.level().addFreshEntity(entity);
    }
  }

  private static ItemStack insertIntoPlayerInventory(Player player, ItemStack stack, int start, int end) {
    ItemStack remaining = stack;
    for (int i = start; i < end && i < player.getInventory().getContainerSize(); i++) {
      ItemStack slotStack = player.getInventory().getItem(i);
      if (slotStack.isEmpty()) {
        int toMove = Math.min(remaining.getCount(), remaining.getMaxStackSize());
        player.getInventory().setItem(i, remaining.copyWithCount(toMove));
        remaining.shrink(toMove);
      } else if (ItemStack.isSameItemSameComponents(slotStack, remaining)) {
        int space = Math.min(player.getInventory().getMaxStackSize(), slotStack.getMaxStackSize()) - slotStack.getCount();
        if (space > 0) {
          int toMove = Math.min(space, remaining.getCount());
          slotStack.grow(toMove);
          remaining.shrink(toMove);
        }
      }
      if (remaining.isEmpty()) {
        Level level = player.level();
        if (!level.isClientSide()) {
          level.playSound(null, player.getX(), player.getY(), player.getZ(),
              SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
              ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
        return ItemStack.EMPTY;
      }
    }
    if (remaining.getCount() != stack.getCount()) {
      Level level = player.level();
      if (!level.isClientSide()) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
            SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
            ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
      }
    }
    return remaining;
  }

  public static int calcRedstoneFromInventory(IItemHandler inv) {
    if (inv == null) {
      return 0;
    }
    int itemsFound = 0;
    float proportion = 0.0F;
    for (int j = 0; j < inv.getSlots(); ++j) {
      ItemStack itemstack = inv.getStackInSlot(j);
      if (!itemstack.isEmpty()) {
        int max = Math.min(inv.getSlotLimit(j), itemstack.getMaxStackSize());
        proportion += (float) itemstack.getCount() / (float) max;
        ++itemsFound;
      }
    }
    if (inv.getSlots() == 0) {
      return 0;
    }
    proportion = proportion / (float) inv.getSlots();
    return net.minecraft.util.Mth.floor(proportion * 14.0F) + (itemsFound > 0 ? 1 : 0);
  }
}
