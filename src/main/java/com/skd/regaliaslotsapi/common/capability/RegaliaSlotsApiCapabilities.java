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

package com.skd.regaliaslotsapi.common.capability;

import net.minecraft.world.entity.LivingEntity;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiSlotTypes;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;

/**
 * Fabric API Lookup fallback providers for the inventory, item handler and item views.
 */
public class RegaliaSlotsApiCapabilities {

  public static void register() {
    RegaliaSlotsApiCapability.ITEM_HANDLER.registerFallback((entity, context) -> {
      if (entity instanceof LivingEntity livingEntity) {
        if (!RegaliaSlotsApiSlotTypes.getDefaultEntitySlotTypes(livingEntity).isEmpty()) {
          return new CurioItemHandler(livingEntity);
        }
      }
      return null;
    });

    RegaliaSlotsApiCapability.INVENTORY.registerFallback((entity, context) -> {
      if (entity instanceof LivingEntity livingEntity) {
        if (!RegaliaSlotsApiSlotTypes.getDefaultEntitySlotTypes(livingEntity).isEmpty()) {
          return new CurioInventoryCapability(livingEntity);
        }
      }
      return null;
    });

    RegaliaSlotsApiCapability.ITEM.registerFallback((stack, context) -> {
      if (stack == null || stack.isEmpty()) {
        return null;
      }
      ICurioItem curioItem = RegaliaSlotsApiServices.EXTENSIONS.getCurioItem(stack.getItem());
      if (curioItem == null && stack.getItem() instanceof ICurioItem itemCurio) {
        curioItem = itemCurio;
      }
      if (curioItem != null && curioItem.hasCurioCapability(stack)) {
        return new ItemizedRegaliaSlotsApiCapability(curioItem, stack);
      }
      return null;
    });
  }
}
