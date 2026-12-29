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

package com.skd.regaliaslotsapi.impl;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import com.skd.regaliaslotsapi.api.CurioAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.internal.services.IRegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.capability.CurioInventory;
import com.skd.regaliaslotsapi.common.capability.RegaliaSlotsApiAttachments;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiMenu;
import com.skd.regaliaslotsapi.common.util.EquipCurioTrigger;
import com.skd.regaliaslotsapi.server.command.CurioArgumentType;

public class RegaliaSlotsApiRegistry implements IRegaliaSlotsApiRegistry {

  private static <R, T extends R> Supplier<T> reg(Registry<R> registry, String path, T value) {
    Registry.register(registry, RegaliaSlotsApiResources.resource(path), value);
    return () -> value;
  }

  public static final Supplier<ArgumentTypeInfo<?, ?>> CURIO_SLOT_ARGUMENT;

  public static final Supplier<MenuType<RegaliaSlotsApiMenu>> CURIO_MENU =
      reg(BuiltInRegistries.MENU, "curios_container",
          new MenuType<>(RegaliaSlotsApiMenu::new, FeatureFlags.VANILLA_SET));
  public static final Supplier<EquipCurioTrigger> EQUIP_TRIGGER =
      reg(BuiltInRegistries.TRIGGER_TYPES, "equip_curio", EquipCurioTrigger.INSTANCE);

  // The actual inventory attachment is provided by RegaliaSlotsApiAttachments through the Fabric
  // Data Attachment API; this supplier keeps the original registry entry point available.
  public static final Supplier<AttachmentType<CurioInventory>> INVENTORY =
      () -> RegaliaSlotsApiAttachments.INVENTORY;

  public static final Supplier<DataComponentType<CurioAttributeModifiers>> ATTRIBUTE_MODIFIERS =
      reg(BuiltInRegistries.DATA_COMPONENT_TYPE, "attribute_modifiers",
          DataComponentType.<CurioAttributeModifiers>builder()
              .persistent(CurioAttributeModifiers.CODEC)
              .networkSynchronized(CurioAttributeModifiers.STREAM_CODEC)
              .cacheEncoding()
              .build());

  static {
    ArgumentTypeInfo<?, ?> argInfo = SingletonArgumentInfo.contextFree(CurioArgumentType::slot);
    CURIO_SLOT_ARGUMENT = () -> argInfo;
    ArgumentTypeRegistry.registerArgumentType(RegaliaSlotsApiResources.resource("slot_type"),
        CurioArgumentType.class, (ArgumentTypeInfo) argInfo);
  }

  public static void init() {
  }

  @Override
  public DataComponentType<CurioAttributeModifiers> getAttributeModifierComponent() {
    return ATTRIBUTE_MODIFIERS.get();
  }
}
