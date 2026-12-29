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
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.api.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * {@link CurioChangeEvent} is fired when the Curio of a LivingEntity changes. <br> This event is
 * fired whenever changes in curios are detected in
 * <br> {@link net.neoforged.neoforge.event.tick.EntityTickEvent}.
 * <br> This also includes entities joining the World, as well as being cloned. <br> This event is
 * fired on server-side only. <br>
 * <br>
 * {@link #type} contains the affected {@link com.skd.regaliaslotsapi.api.type.ISlotType}. <br>
 * {@link #from} contains the {@link ItemStack} that was equipped previously.
 * <br>
 * {@link #to} contains the {@link ItemStack} that is equipped now. <br> {@link #index} contains the
 * index of the curio slot
 * <br>
 * This event is fired on the {@link #EVENT} field.
 **/
public class CurioChangeEvent extends RegaliaSlotsApiLivingEvent {

  @FunctionalInterface
  public interface Listener {
    void handle(CurioChangeEvent event);
  }

  public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
      listeners -> event -> {
        for (Listener listener : listeners) {
          listener.handle(event);
        }
      });

  private final String type;
  private final ItemStack from;
  private final ItemStack to;
  private final int index;

  public CurioChangeEvent(LivingEntity living, String type, int index, @NotNull ItemStack from,
                          @NotNull ItemStack to) {
    super(living);
    this.type = type;
    this.from = from;
    this.to = to;
    this.index = index;
  }

  public String getIdentifier() {
    return this.type;
  }

  public int getSlotIndex() {
    return this.index;
  }

  @NotNull
  public ItemStack getFrom() {
    return this.from;
  }

  @NotNull
  public ItemStack getTo() {
    return this.to;
  }
}
