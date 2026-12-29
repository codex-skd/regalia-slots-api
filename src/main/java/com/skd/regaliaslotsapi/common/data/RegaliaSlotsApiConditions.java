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

package com.skd.regaliaslotsapi.common.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.List;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;

public class RegaliaSlotsApiConditions {

  public static boolean conditionsMatched(JsonObject json) {
    if (json.has(ResourceConditions.CONDITIONS_KEY)) {
      JsonElement element = json.get(ResourceConditions.CONDITIONS_KEY);
      return ResourceCondition.CONDITION_CODEC.parse(JsonOps.INSTANCE, element)
          .resultOrPartial(error -> RegaliaSlotsApiConstants.LOG.error(
              "Failed to decode resource conditions: {}", error))
          .map(condition -> condition.test(null))
          .orElse(false);
    }
    return true;
  }

  public static void writeConditions(JsonObject json, List<ResourceCondition> conditions) {
    ResourceCondition.LIST_CODEC.encodeStart(JsonOps.INSTANCE, conditions)
        .resultOrPartial(error -> RegaliaSlotsApiConstants.LOG.error(
            "Failed to encode resource conditions: {}", error))
        .ifPresent(element -> json.add(ResourceConditions.CONDITIONS_KEY, element));
  }
}
