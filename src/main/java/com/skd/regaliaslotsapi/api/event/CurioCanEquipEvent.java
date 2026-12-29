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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.world.item.ItemStack;
import com.skd.regaliaslotsapi.api.SlotContext;

/**
 * CurioEquipEvent is fired when a curio item is about to be equipped and allows an event listener
 * to specify whether it should or not. <br>
 * This event is fired when ever the {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canEquip(SlotContext)}
 * is checked. <br>
 * <br>
 * This event has a {@link TriState result}:
 * <ul><li>{@link TriState#TRUE} means the curio item can be equipped.</li>
 * <li>{@link TriState#DEFAULT} means the validators and {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canEquip(SlotContext)}
 * determines the result.</li>
 * <li>{@link TriState#FALSE} means the curio item cannot be equipped.</li></ul><br>
 * This event is fired on the {@link #EVENT} field.
 */
public class CurioCanEquipEvent extends RegaliaSlotsApiLivingEvent {

  @FunctionalInterface
  public interface Listener {
    void handle(CurioCanEquipEvent event);
  }

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.handle(event);
        }
      });

  private final SlotContext slotContext;
  private final ItemStack stack;
  private TriState result;

  public CurioCanEquipEvent(ItemStack stack, SlotContext slotContext, TriState result) {
    super(slotContext.entity());
    this.slotContext = slotContext;
    this.stack = stack;
    this.result = result;
  }

  @Deprecated(forRemoval = true, since = "1.22")
  public CurioCanEquipEvent(ItemStack stack, SlotContext slotContext) {
    this(stack, slotContext, TriState.DEFAULT);
  }

  public TriState getEquipResult() {
    return this.result;
  }

  public void setEquipResult(TriState result) {
    this.result = result;
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  public ItemStack getStack() {
    return this.stack;
  }
}
