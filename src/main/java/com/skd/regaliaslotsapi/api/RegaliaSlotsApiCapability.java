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

package com.skd.regaliaslotsapi.api;

import net.fabricmc.fabric.api.lookup.v1.entity.EntityApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.minecraft.resources.ResourceLocation;
import com.skd.regaliaslotsapi.api.items.IItemHandler;
import com.skd.regaliaslotsapi.api.type.capability.ICurio;
import com.skd.regaliaslotsapi.api.type.capability.ICuriosItemHandler;

public class RegaliaSlotsApiCapability {

  public static final ResourceLocation ID_INVENTORY =
      ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "inventory");
  public static final ResourceLocation ID_ITEM_HANDLER =
      ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "item_handler");
  public static final ResourceLocation ID_ITEM =
      ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "item");

  public static final EntityApiLookup<ICuriosItemHandler, Void> INVENTORY =
      EntityApiLookup.get(ID_INVENTORY, ICuriosItemHandler.class, Void.class);

  /**
   * A wrapper capability based on {@link IItemHandler} to provide access to curios inventory
   * without any dependency
   */
  public static final EntityApiLookup<IItemHandler, Void> ITEM_HANDLER =
      EntityApiLookup.get(ID_ITEM_HANDLER, IItemHandler.class, Void.class);

  public static final ItemApiLookup<ICurio, Void> ITEM =
      ItemApiLookup.get(ID_ITEM, ICurio.class, Void.class);
}
