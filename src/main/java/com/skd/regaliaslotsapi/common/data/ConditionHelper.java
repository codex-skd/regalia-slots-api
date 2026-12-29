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

package com.skd.regaliaslotsapi.common.data;

import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.HolderLookup;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.conditions.ConditionCodec;
import net.minecraftforge.common.crafting.conditions.ICondition;

/**
 * Forge replacement for the static NeoForge {@link ICondition} helpers that read and write the
 * {@code conditions} array of a datapack JSON object.
 */
public final class ConditionHelper {

  private ConditionHelper() {
  }

  public static boolean conditionsMatched(DynamicOps<JsonElement> ops, JsonObject jsonObject) {

    if (!jsonObject.has("conditions")) {
      return true;
    }
    JsonArray conditions = GsonHelper.getAsJsonArray(jsonObject, "conditions", new JsonArray());
    ICondition.IContext context = ConditionCodec.getContext(ops);

    for (JsonElement element : conditions) {
      var result = ICondition.CODEC.parse(ops, element);

      if (result.error().isPresent() || !result.result().orElseThrow().test(context, ops)) {
        return false;
      }
    }
    return true;
  }

  public static void writeConditions(HolderLookup.Provider provider, JsonObject jsonObject,
      List<ICondition> conditions) {
    JsonArray arr = new JsonArray();

    for (ICondition condition : conditions) {
      ICondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).result().ifPresent(arr::add);
    }
    jsonObject.add("conditions", arr);
  }
}
