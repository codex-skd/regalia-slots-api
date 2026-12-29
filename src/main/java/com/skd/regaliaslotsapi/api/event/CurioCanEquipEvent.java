/*
 * Copyright (c) 2018-2024 C4
 *
 * This file is part of Curios, a mod made for Minecraft.
 *
 * Curios is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Curios is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api.event;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import com.skd.regaliaslotsapi.api.SlotContext;

/**
 * CurioEquipEvent is fired when a curio item is about to be equipped and allows an event listener
 * to specify whether it should or not. <br>
 * This event is fired when ever the {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canEquip(SlotContext)}
 * is checked. <br>
 * <br>
 * This event has a result (int):
 * <ul><li>{@value #RESULT_TRUE} means the curio item can be equipped.</li>
 * <li>{@value #RESULT_DEFAULT} means the validators and {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canEquip(SlotContext)}
 * determines the result.</li>
 * <li>{@value #RESULT_FALSE} means the curio item cannot be equipped.</li></ul><br>
 * This event is fired on the {@link net.minecraftforge.common.MinecraftForge#EVENT_BUS}.
 */
public class CurioCanEquipEvent extends LivingEvent {

  private static final int RESULT_DEFAULT = 0;
  private static final int RESULT_TRUE = 1;
  private static final int RESULT_FALSE = 2;

  private final SlotContext slotContext;
  private final ItemStack stack;
  private int result;

  public CurioCanEquipEvent(ItemStack stack, SlotContext slotContext, int result) {
    super(slotContext.entity());
    this.slotContext = slotContext;
    this.stack = stack;
    this.result = result;
  }

  @Deprecated(forRemoval = true, since = "1.22")
  public CurioCanEquipEvent(ItemStack stack, SlotContext slotContext) {
    this(stack, slotContext, RESULT_DEFAULT);
  }

  public int getEquipResult() {
    return this.result;
  }

  public void setEquipResult(int result) {
    this.result = result;
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  public ItemStack getStack() {
    return this.stack;
  }
}