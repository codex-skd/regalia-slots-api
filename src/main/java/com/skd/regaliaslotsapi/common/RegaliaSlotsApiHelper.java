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

package com.skd.regaliaslotsapi.common;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import com.skd.regaliaslotsapi.api.items.IItemHandlerModifiable;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.NotNull;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.SlotResult;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;
import com.skd.regaliaslotsapi.api.type.inventory.ICurioStacksHandler;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;
import com.skd.regaliaslotsapi.api.type.util.ICuriosHelper;

public class RegaliaSlotsApiHelper implements ICuriosHelper {

  @Override
  public Optional<ICurio> getCurio(ItemStack stack) {
    return RegaliaSlotsApi.getCurio(stack);
  }

  @Override
  public Optional<ICuriosItemHandler> getCuriosHandler(
      @NotNull final LivingEntity livingEntity) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity);
  }

  @Override
  public Set<String> getCurioTags(Item item) {
    return RegaliaSlotsApi.getItemStackSlots(item.getDefaultInstance(),
        FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT).keySet();
  }

  @Override
  public Optional<IItemHandlerModifiable> getEquippedCurios(LivingEntity livingEntity) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
        .map(ICuriosItemHandler::getEquippedCurios);
  }

  @Override
  public void setEquippedCurio(@NotNull LivingEntity livingEntity, String identifier, int index,
                               ItemStack stack) {
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity)
        .ifPresent(inv -> inv.setEquippedCurio(identifier, index, stack));
  }

  @Override
  public Optional<SlotResult> findFirstCurio(@NotNull LivingEntity livingEntity, Item item) {
    return findFirstCurio(livingEntity, stack -> stack.getItem() == item);
  }

  @Override
  public Optional<SlotResult> findFirstCurio(@NotNull LivingEntity livingEntity,
                                             Predicate<ItemStack> filter) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).map(inv -> inv.findFirstCurio(filter))
        .orElse(Optional.empty());
  }

  @Override
  public List<SlotResult> findCurios(@NotNull LivingEntity livingEntity, Item item) {
    return findCurios(livingEntity, (stack) -> stack.getItem() == item);
  }

  @Override
  public List<SlotResult> findCurios(@NotNull LivingEntity livingEntity,
                                     Predicate<ItemStack> filter) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).map(inv -> inv.findCurios(filter))
        .orElse(Collections.emptyList());
  }

  @Override
  public List<SlotResult> findCurios(@NotNull LivingEntity livingEntity, String... identifiers) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).map(inv -> inv.findCurios(identifiers))
        .orElse(Collections.emptyList());
  }

  @Override
  public Optional<SlotResult> findCurio(@NotNull LivingEntity livingEntity,
                                        String identifier, int index) {
    return RegaliaSlotsApi.getRegaliaSlotsApiInventory(livingEntity).map(inv -> inv.findCurio(identifier, index))
        .orElse(Optional.empty());
  }

  @NotNull
  @Override
  public Optional<ImmutableTriple<String, Integer, ItemStack>> findEquippedCurio(Item item,
                                                                                 @NotNull
                                                                                 final LivingEntity livingEntity) {
    return findEquippedCurio((stack) -> stack.getItem() == item, livingEntity);
  }

  @NotNull
  @Override
  public Optional<ImmutableTriple<String, Integer, ItemStack>> findEquippedCurio(
      Predicate<ItemStack> filter, @NotNull final LivingEntity livingEntity) {

    ImmutableTriple<String, Integer, ItemStack> result = getCuriosHandler(livingEntity)
        .map(handler -> {
          Map<String, ICurioStacksHandler> curios = handler.getCurios();

          for (String id : curios.keySet()) {
            ICurioStacksHandler stacksHandler = curios.get(id);
            IDynamicStackHandler stackHandler = stacksHandler.getStacks();
            NonNullList<Boolean> activeStates = stacksHandler.getActiveStates();

            for (int i = 0; i < stackHandler.getSlots(); i++) {

              if (activeStates.size() > i && !activeStates.get(i)) {
                continue;
              }
              ItemStack stack = stackHandler.getStackInSlot(i);

              if (!stack.isEmpty() && filter.test(stack)) {
                return new ImmutableTriple<>(id, i, stack);
              }
            }
          }
          return new ImmutableTriple<>("", 0, ItemStack.EMPTY);
        }).orElse(new ImmutableTriple<>("", 0, ItemStack.EMPTY));

    return result.getLeft().isEmpty() ? Optional.empty() : Optional.of(result);
  }

  @Override
  public boolean isStackValid(SlotContext slotContext, ItemStack stack) {
    return RegaliaSlotsApi.isStackValid(slotContext, stack);
  }

  @Override
  public void onBrokenCurio(SlotContext slotContext) {
    RegaliaSlotsApi.broadcastCurioBreakEvent(slotContext);
  }

  @Override
  public void setBrokenCurioConsumer(Consumer<SlotContext> consumer) {
    // NO-OP
  }

  @Override
  public void onBrokenCurio(String id, int index, LivingEntity damager) {
    RegaliaSlotsApi.broadcastCurioBreakEvent(new SlotContext(id, damager, index, false, true));
  }

  @Override
  public void setBrokenCurioConsumer(TriConsumer<String, Integer, LivingEntity> consumer) {
    // NO-OP
  }
}
