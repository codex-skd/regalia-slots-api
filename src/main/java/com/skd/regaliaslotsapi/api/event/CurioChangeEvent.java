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

import javax.annotation.Nonnull;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import org.jetbrains.annotations.ApiStatus;
import com.skd.regaliaslotsapi.api.SlotContext;

/**
 * {@link CurioChangeEvent} is fired when the curio item of a LivingEntity changes.
 *
 * <p>This event is fired whenever changes in curios are detected in
 * {@link net.minecraftforge.event.tick.EntityTickEvent.Post}.
 *
 * <p>This also includes entities joining the level, as well as being cloned.
 *
 * <p>This event is fired on server-side only.
 *
 * <br>{@link #slotContext} contains the {@link SlotContext} for the affected slot.
 * <br>{@link #from} contains the {@link ItemStack} that was equipped previously.
 * <br>{@link #to} contains the {@link ItemStack} that is equipped now.
 *
 * <p>This event is fired on the {@link CurioChangeEvent#BUS}.
 **/
public abstract class CurioChangeEvent extends MutableEvent implements LivingEvent {

  public static final EventBus<CurioChangeEvent> BUS = EventBus.create(CurioChangeEvent.class);

  private final net.minecraft.world.entity.LivingEntity entity;

  @Override
  public net.minecraft.world.entity.LivingEntity getEntity() {
    return this.entity;
  }

  private final SlotContext slotContext;
  private final ItemStack from;
  private final ItemStack to;

  /**
   * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
   *
   * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
   * @param slotContext   The {@link SlotContext} of the slot that has its contents changed.
   * @param from          The previous {@link ItemStack}.
   * @param to            The current/new {@link ItemStack}.
   */
  @ApiStatus.Internal
  public CurioChangeEvent(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                          @Nonnull ItemStack from, @Nonnull ItemStack to) {
    this.entity = livingEntity;
    this.slotContext = slotContext;
    this.from = from;
    this.to = to;
  }

  /**
   * A constructor that takes a LivingEntity, a slot's identifier and index, and the
   * previous/current ItemStacks.
   *
   * @param living  The {@link LivingEntity} equipping the ItemStacks.
   * @param type    The String identifier of the slot that has its contents changed.
   * @param index   The index of the slot that has its contents changed.
   * @param from    The previous {@link ItemStack}.
   * @param to      The current/new {@link ItemStack}.
   * @see #CurioChangeEvent(LivingEntity, SlotContext, ItemStack, ItemStack)
   * @deprecated Since 12.0.0, use
   *        {@link #CurioChangeEvent(LivingEntity, SlotContext, ItemStack, ItemStack)} instead to
   *        access more slot information through the SlotContext parameter.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public CurioChangeEvent(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                          @Nonnull ItemStack to) {
    this.entity = living;
    this.from = from;
    this.to = to;
    this.slotContext = new SlotContext(type, living, index, false, true);
  }

  public SlotContext getSlotContext() {
    return this.slotContext;
  }

  /**
   * Gets the identifier for the slot's type.
   *
   * @see #getSlotContext()
   * @deprecated Since 12.0.0, use {@link #getSlotContext()} for accessing all slot information.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public String getIdentifier() {
    return this.slotContext.identifier();
  }

  /**
   * Gets the index for the slot.
   *
   * @see #getSlotContext()
   * @deprecated Since 12.0.0, use {@link #getSlotContext()} for accessing all slot information.
   */
  @Deprecated(forRemoval = true, since = "12.0.0")
  public int getSlotIndex() {
    return this.slotContext.index();
  }

  @Nonnull
  public ItemStack getFrom() {
    return this.from;
  }

  @Nonnull
  public ItemStack getTo() {
    return this.to;
  }

  /**
   * {@link CurioChangeEvent.Item} is fired when the curio change is due to a difference in items
   * between the previous state and the current state, as returned by
   * {@link ItemStack#isSameItem(ItemStack, ItemStack)}.
   */
  public static class Item extends CurioChangeEvent {

    /**
     * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
     *
     * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
     * @param slotContext   The {@link SlotContext} of the slot that has its items changed.
     * @param from          The previous {@link ItemStack}.
     * @param to            The current/new {@link ItemStack}.
     */
    public Item(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                @Nonnull ItemStack from, @Nonnull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }

    /**
     * A constructor that takes a LivingEntity, a slot's identifier and index, and the
     * previous/current ItemStacks.
     *
     * @param living  The {@link LivingEntity} equipping the ItemStacks.
     * @param type    The String identifier of the slot that has its items changed.
     * @param index   The index of the slot that has its items changed.
     * @param from    The previous {@link ItemStack}.
     * @param to      The current/new {@link ItemStack}.
     * @see CurioChangeEvent.Item#Item(LivingEntity, SlotContext, ItemStack, ItemStack)
     * @deprecated Since 12.0.0, use {@link #Item(LivingEntity, SlotContext, ItemStack, ItemStack)}
     *      instead to access more slot information through the SlotContext parameter.
     */
    @Deprecated(forRemoval = true, since = "12.0.0")
    public Item(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                @Nonnull ItemStack to) {
      super(living, type, index, from, to);
    }
  }

  /**
   * {@link CurioChangeEvent.State} is fired when the curio change is due to a difference in count
   * or components but not items, as returned by {@link ItemStack#matches(ItemStack, ItemStack)}.
   */
  public static class State extends CurioChangeEvent {

    /**
     * A constructor that takes a LivingEntity, SlotContext, and the previous/current ItemStacks.
     *
     * @param livingEntity  The {@link LivingEntity} equipping the ItemStacks.
     * @param slotContext   The {@link SlotContext} of the slot that has its items changed.
     * @param from          The previous {@link ItemStack}.
     * @param to            The current/new {@link ItemStack}.
     *
     */
    public State(LivingEntity livingEntity, @Nonnull SlotContext slotContext,
                 @Nonnull ItemStack from, @Nonnull ItemStack to) {
      super(livingEntity, slotContext, from, to);
    }

    /**
     * A constructor that takes a LivingEntity, a slot's identifier and index, and the
     * previous/current ItemStacks.
     *
     * @param living  The {@link LivingEntity} equipping the ItemStacks.
     * @param type    The String identifier of the slot that has its stack changed.
     * @param index   The index of the slot that has its stack changed.
     * @param from    The previous {@link ItemStack}.
     * @param to      The current/new {@link ItemStack}.
     * @see CurioChangeEvent.State#State(LivingEntity, SlotContext, ItemStack, ItemStack)
     * @deprecated Since 12.0.0, use {@link #State(LivingEntity, SlotContext, ItemStack, ItemStack)}
     *      instead to access more slot information through the SlotContext parameter.
     */
    @Deprecated(forRemoval = true, since = "12.0.0")
    public State(LivingEntity living, String type, int index, @Nonnull ItemStack from,
                 @Nonnull ItemStack to) {
      super(living, type, index, from, to);
    }
  }
}
