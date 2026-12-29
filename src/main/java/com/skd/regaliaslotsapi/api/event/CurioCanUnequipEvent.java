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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.NotNull;
import net.minecraft.util.TriState;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import com.skd.regaliaslotsapi.api.SlotContext;

/**
 * CurioCanUnequipEvent is fired when a curio item is about to be unequipped and allows an event
 * listener to specify whether it should or not.
 *
 * <p>This event is fired when
 * {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canUnequip(SlotContext)} is checked.
 *
 * <p>This event has a {@link TriState result}:
 * <ul><li>{@link TriState#TRUE} means the curio item can be unequipped.</li>
 * <li>{@link TriState#DEFAULT} means
 * {@link com.skd.regaliaslotsapi.api.type.capability.ICurio#canUnequip(SlotContext)}
 * determines the result.</li>
 * <li>{@link TriState#FALSE} means the curio item cannot be unequipped.</li></ul><br>
 *
 * <p>This event is fired on the {@link #EVENT}.
 */
public class CurioCanUnequipEvent extends RegaliaSlotsApiLivingEvent {

  @FunctionalInterface
  public interface Listener {
    void handle(CurioCanUnequipEvent event);
  }

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.handle(event);
        }
      });


  private final SlotContext slotContext;
  private final ItemStack stack;
  private final boolean originalResult;
  private TriState result;

  /**
   * A constructor that takes an ItemStack, SlotContext, and a boolean result.
   *
   * @param stack           The {@link ItemStack} that is attempting to be equipped.
   * @param slotContext     The {@link SlotContext} for the slot that is attempting to be equipped
   *                        into.
   * @param originalResult  The original result of the equip attempt before the event.
   */
  @ApiStatus.Internal
  public CurioCanUnequipEvent(ItemStack stack, @NotNull SlotContext slotContext,
                            boolean originalResult) {
    super(slotContext.entity());
    this.slotContext = slotContext;
    this.stack = stack;
    this.originalResult = originalResult;
    this.result = TriState.DEFAULT;
  }

  /**
   * A constructor that takes an ItemStack, SlotContext, and a default TriState result.
   *
   * @param stack       The {@link ItemStack} that is attempting to be unequipped.
   * @param slotContext The {@link SlotContext} for the slot that is attempting to be unequipped
   *                    into.
   * @param result      The default {@link TriState} to use if none are set by listeners.
   * @see CurioCanUnequipEvent#CurioCanUnequipEvent(ItemStack, SlotContext, boolean)
   * @deprecated Since 12.0.0, use {@link #CurioCanUnequipEvent(ItemStack, SlotContext, boolean)}
   *     instead. This constructor uses an unnecessary and misleading TriState parameter. This will
   *     be removed in 14.0.0.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public CurioCanUnequipEvent(ItemStack stack, SlotContext slotContext, TriState result) {
    super(slotContext.entity());
    this.slotContext = slotContext;
    this.stack = stack;
    this.originalResult = result.toBoolean(true);
    this.result = result;
  }

  public boolean getOriginalUnequipResult() {
    return this.originalResult;
  }

  public TriState getUnequipResult() {
    return this.result;
  }

  public void setUnequipResult(boolean result) {
    this.result = result ? TriState.TRUE : TriState.FALSE;
  }

  public void setUnequipResult(TriState result) {
    this.result = result;
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  public ItemStack getStack() {
    return this.stack;
  }
}
