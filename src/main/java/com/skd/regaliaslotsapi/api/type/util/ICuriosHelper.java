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

package com.skd.regaliaslotsapi.api.type.util;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.skd.regaliaslotsapi.api.items.IItemHandlerModifiable;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.ApiStatus;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.SlotResult;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;

@Deprecated(since = "1.20.1", forRemoval = true)
@ApiStatus.ScheduledForRemoval(inVersion = "1.22")
public interface ICuriosHelper {

  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#getCurio(ItemStack)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<ICurio> getCurio(ItemStack stack);

  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#getCuriosInventory(LivingEntity)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<ICuriosItemHandler> getCuriosHandler(LivingEntity livingEntity);

  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#getItemStackSlots(ItemStack, Level)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Set<String> getCurioTags(Item item);

  /**
   * @deprecated See {@link ICuriosItemHandler#getEquippedCurios()}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<IItemHandlerModifiable> getEquippedCurios(LivingEntity livingEntity);

  /**
   * @deprecated See {@link ICuriosItemHandler#setEquippedCurio(String, int, ItemStack)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  void setEquippedCurio(@NotNull LivingEntity livingEntity, String identifier, int index,
                        ItemStack stack);

  /**
   * @deprecated See {@link ICuriosItemHandler#findFirstCurio(Item)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<SlotResult> findFirstCurio(@NotNull LivingEntity livingEntity, Item item);

  /**
   * @deprecated See {@link ICuriosItemHandler#findFirstCurio(Predicate)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<SlotResult> findFirstCurio(@NotNull LivingEntity livingEntity,
                                      Predicate<ItemStack> filter);

  /**
   * @deprecated See {@link ICuriosItemHandler#findCurios(Item)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  List<SlotResult> findCurios(@NotNull LivingEntity livingEntity, Item item);

  /**
   * @deprecated See {@link ICuriosItemHandler#findCurios(Predicate)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  List<SlotResult> findCurios(@NotNull LivingEntity livingEntity, Predicate<ItemStack> filter);

  /**
   * @deprecated See {@link ICuriosItemHandler#findCurios(String...)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  List<SlotResult> findCurios(@NotNull LivingEntity livingEntity, String... identifiers);

  /**
   * @deprecated See {@link ICuriosItemHandler#findCurio(String, int)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  Optional<SlotResult> findCurio(@NotNull LivingEntity livingEntity, String identifier, int index);

  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#isStackValid(SlotContext, ItemStack)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  boolean isStackValid(SlotContext slotContext, ItemStack stack);

  /**
   * @deprecated See {@link ICuriosItemHandler#findFirstCurio(Item)}
   */
  @NotNull
  @Deprecated(forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
  Optional<ImmutableTriple<String, Integer, ItemStack>> findEquippedCurio(Item item,
                                                                          @NotNull
                                                                          LivingEntity livingEntity);

  /**
   * @deprecated Use {@link ICuriosItemHandler#findFirstCurio(Predicate)}
   */
  @NotNull
  @Deprecated(forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
  Optional<ImmutableTriple<String, Integer, ItemStack>> findEquippedCurio(
      Predicate<ItemStack> filter, @NotNull LivingEntity livingEntity);


  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#broadcastCurioBreakEvent(SlotContext)}
   */
  @Deprecated(forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
  void onBrokenCurio(String id, int index, LivingEntity damager);

  /**
   * @deprecated See {@link com.skd.regaliaslotsapi.api.RegaliaSlotsApi#broadcastCurioBreakEvent(SlotContext)}
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  void onBrokenCurio(SlotContext slotContext);

  /**
   * @deprecated Moved to internal code and removed from the API
   */
  @Deprecated(since = "1.20.1", forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
  void setBrokenCurioConsumer(Consumer<SlotContext> consumer);

  /**
   * @deprecated Moved to internal code and removed from the API
   */
  @Deprecated(forRemoval = true)
  @ApiStatus.ScheduledForRemoval(inVersion = "1.21")
  void setBrokenCurioConsumer(TriConsumer<String, Integer, LivingEntity> consumer);
}
