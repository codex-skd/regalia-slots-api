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

package com.skd.regaliaslotsapi.api;

import net.fabricmc.fabric.api.lookup.v1.entity.EntityApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.resources.Identifier;
import com.skd.regaliaslotsapi.api.items.IItemHandler;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.IRegaliaSlotsApiItemHandler;

public class RegaliaSlotsApiCapability {

  public static final Identifier ID_INVENTORY = RegaliaSlotsApiResources.resource("inventory");
  public static final Identifier ID_ITEM_HANDLER = RegaliaSlotsApiResources.resource("item_handler");
  public static final Identifier ID_ITEM = RegaliaSlotsApiResources.resource("item");

  public static final EntityApiLookup<IRegaliaSlotsApiItemHandler, Void> INVENTORY =
      EntityApiLookup.get(ID_INVENTORY, IRegaliaSlotsApiItemHandler.class, Void.class);

  /**
   * A wrapper lookup based on {@link IItemHandler} to provide access to curios inventory
   * without any dependency.
   */
  public static final EntityApiLookup<IItemHandler, Void> ITEM_HANDLER =
      EntityApiLookup.get(ID_ITEM_HANDLER, IItemHandler.class, Void.class);

  public static final ItemApiLookup<ICurio, Void> ITEM =
      ItemApiLookup.get(ID_ITEM, ICurio.class, Void.class);
}
