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

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;

public class RegaliaSlotsApiKeyMappings {

  public static final KeyMapping.Category CURIOS_KEY_CATEGORY = new KeyMapping.Category(
      RegaliaSlotsApiResources.resource("key.curios.category"));

  public static final KeyMapping OPEN_CURIOS_INVENTORY =
      new KeyMapping("key.curios.open.desc", InputConstants.KEY_G, CURIOS_KEY_CATEGORY);
}
