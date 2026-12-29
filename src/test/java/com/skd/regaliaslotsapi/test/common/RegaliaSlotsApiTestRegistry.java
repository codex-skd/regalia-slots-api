/*
 * Copyright (c) 2018-2020 C4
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
 */

package com.skd.regaliaslotsapi.test.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import com.skd.regaliaslotsapi.test.RegaliaSlotsApiTest;
import com.skd.regaliaslotsapi.test.common.item.AmuletItem;
import com.skd.regaliaslotsapi.test.common.item.CrownItem;
import com.skd.regaliaslotsapi.test.common.item.KnucklesItem;
import com.skd.regaliaslotsapi.test.common.item.RingItem;
import com.skd.regaliaslotsapi.test.common.item.TestArmor;

public class RegaliaSlotsApiTestRegistry {

  private static final DeferredRegister<Item> ITEMS =
      DeferredRegister.create(Registries.ITEM, RegaliaSlotsApiTest.MODID);

  public static final RegistryObject<Item> RING =
      ITEMS.register(RegaliaSlotsApiTestIds.RING.identifier().getPath(),
          () -> new RingItem(new Item.Properties().setId(RegaliaSlotsApiTestIds.RING)
              .stacksTo(1).durability(0)));
  public static final RegistryObject<Item> AMULET =
      ITEMS.register(RegaliaSlotsApiTestIds.AMULET.identifier().getPath(),
          () -> new AmuletItem(new Item.Properties().setId(RegaliaSlotsApiTestIds.AMULET)
              .stacksTo(1).durability(0)));
  public static final RegistryObject<Item> CROWN =
      ITEMS.register(RegaliaSlotsApiTestIds.CROWN.identifier().getPath(),
          () -> new CrownItem(new Item.Properties().setId(RegaliaSlotsApiTestIds.CROWN)
              .stacksTo(1).durability(2000)));
  public static final RegistryObject<Item> KNUCKLES =
      ITEMS.register(RegaliaSlotsApiTestIds.KNUCKLES.identifier().getPath(),
          () -> new KnucklesItem(new Item.Properties().setId(RegaliaSlotsApiTestIds.KNUCKLES)
              .stacksTo(1)));

  public static final RegistryObject<Item> TEST_ARMOR =
      ITEMS.register("test_armor", () -> new TestArmor(new Item.Properties().setId(
          ResourceKey.create(Registries.ITEM,
              Identifier.fromNamespaceAndPath(RegaliaSlotsApiTest.MODID, "test_armor")))));

  public static void init(BusGroup modBusGroup) {
    ITEMS.register(modBusGroup);
  }
}
