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

package com.skd.regaliaslotsapi.client;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.NonNullList;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.SlotContext;
import com.skd.regaliaslotsapi.api.SlotResult;
import com.skd.regaliaslotsapi.api.type.inventory.IDynamicStackHandler;

public class RegaliaSlotsApiClientMod {

  private static final WeakHashMap<LivingEntityRenderState, List<SlotResult>> CUSTOM_RENDERS =
      new WeakHashMap<>();

  public static final ContextKey<List<SlotResult>> CUSTOM_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("custom_render"));
  public static final ContextKey<List<SlotResult>> ARMOR_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("armor_render"));
  public static final ContextKey<List<SlotResult>> HANDHELD_RENDER =
      new ContextKey<>(RegaliaSlotsApiResources.resource("handheld_render"));

  public static void applyRenderStateModifier(final LivingEntity entity,
      final LivingEntityRenderState renderState) {
    List<SlotResult> customSlots = new ArrayList<>();
    RegaliaSlotsApi.getRegaliaSlotsApiInventory(entity)
        .ifPresent(handler -> handler.getRegaliaSlotsApi().forEach((id, stacksHandler) -> {
          IDynamicStackHandler stackHandler = stacksHandler.getStacks();
          IDynamicStackHandler cosmeticStacksHandler = stacksHandler.getCosmeticStacks();

          for (int i = 0; i < stackHandler.getSlots(); i++) {
            ItemStack stack = cosmeticStacksHandler.getStackInSlot(i);
            boolean cosmetic = true;
            NonNullList<Boolean> renderStates = stacksHandler.getRenders();
            boolean renderable = renderStates.size() > i && renderStates.get(i);

            if (stack.isEmpty() && renderable) {
              stack = stackHandler.getStackInSlot(i);
              cosmetic = false;
            }

            if (!stack.isEmpty()) {
              SlotContext slotContext = new SlotContext(id, entity, i, cosmetic, renderable);
              customSlots.add(new SlotResult(slotContext, stack));
            }
          }
        }));
    CUSTOM_RENDERS.put(renderState, customSlots);
  }

  private static LivingEntity findEntity(final LivingEntityRenderState renderState) {
    Minecraft mc = Minecraft.getInstance();

    if (mc.level == null) {
      return null;
    }
    List<LivingEntity> entities = mc.level.getEntitiesOfClass(LivingEntity.class,
        new AABB(renderState.x - 0.5D, renderState.y - 1.0D, renderState.z - 0.5D,
            renderState.x + 0.5D, renderState.y + 1.0D, renderState.z + 0.5D));
    return entities.isEmpty() ? null : entities.getFirst();
  }

  public static List<SlotResult> getCustomRenderSlots(final LivingEntityRenderState renderState) {
    List<SlotResult> slots = CUSTOM_RENDERS.get(renderState);

    if (slots == null) {
      LivingEntity entity = findEntity(renderState);

      if (entity != null) {
        applyRenderStateModifier(entity, renderState);
        slots = CUSTOM_RENDERS.get(renderState);
      }
    }
    return slots == null ? List.of() : slots;
  }
}
