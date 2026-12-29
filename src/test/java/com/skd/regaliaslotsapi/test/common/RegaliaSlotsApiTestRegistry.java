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

import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import com.skd.regaliaslotsapi.test.RegaliaSlotsApiTest;
import com.skd.regaliaslotsapi.test.common.item.AmuletItem;
import com.skd.regaliaslotsapi.test.common.item.CrownItem;
import com.skd.regaliaslotsapi.test.common.item.KnucklesItem;
import com.skd.regaliaslotsapi.test.common.item.RingItem;
import com.skd.regaliaslotsapi.test.common.item.TestArmor;

public class RegaliaSlotsApiTestRegistry {

  public static final Supplier<Item> RING =
      registerItem(RegaliaSlotsApiTestIds.RING.identifier().getPath(), RingItem::new,
          new Item.Properties().stacksTo(1).durability(0));
  public static final Supplier<Item> AMULET =
      registerItem(RegaliaSlotsApiTestIds.AMULET.identifier().getPath(), AmuletItem::new,
          new Item.Properties().stacksTo(1).durability(0));
  public static final Supplier<Item> CROWN =
      registerItem(RegaliaSlotsApiTestIds.CROWN.identifier().getPath(), CrownItem::new,
          new Item.Properties().stacksTo(1).durability(2000));
  public static final Supplier<Item> KNUCKLES =
      registerItem(RegaliaSlotsApiTestIds.KNUCKLES.identifier().getPath(), KnucklesItem::new,
          new Item.Properties().stacksTo(1));

  public static final Supplier<Item> TEST_ARMOR =
      registerItem("test_armor", TestArmor::new, new Item.Properties());

  private static Supplier<Item> registerItem(String name, Function<Item.Properties, ? extends Item> factory,
                                             Item.Properties properties) {
    ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
        Identifier.fromNamespaceAndPath(RegaliaSlotsApiTest.MODID, name));
    Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    return () -> item;
  }

  public static void init() {
    // Loading this class registers the items (see registerItem).
  }
}
