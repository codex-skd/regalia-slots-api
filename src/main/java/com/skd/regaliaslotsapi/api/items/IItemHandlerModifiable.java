package com.skd.regaliaslotsapi.api.items;

import net.minecraft.world.item.ItemStack;

public interface IItemHandlerModifiable extends IItemHandler {
  void setStackInSlot(int slot, ItemStack stack);
}
