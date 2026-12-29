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

package com.skd.regaliaslotsapi.common;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import com.skd.regaliaslotsapi.api.CurioAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiContainer;
import com.skd.regaliaslotsapi.common.util.EquipCurioTrigger;
import com.skd.regaliaslotsapi.common.util.SetCurioAttributesFunction;
import com.skd.regaliaslotsapi.server.command.CurioArgumentType;

public class RegaliaSlotsApiRegistry {

  private static <R, T extends R> Supplier<T> reg(Registry<R> registry, String namespace,
                                                  String path, T value) {
    Registry.register(registry, ResourceLocation.fromNamespaceAndPath(namespace, path), value);
    return () -> value;
  }

  public static final Supplier<ArgumentTypeInfo<?, ?>> CURIO_SLOT_ARGUMENT;

  public static final Supplier<MenuType<RegaliaSlotsApiContainer>> CURIO_MENU =
      reg(BuiltInRegistries.MENU, RegaliaSlotsApi.MODID, "curios_container",
          new MenuType<>(RegaliaSlotsApiContainer::new, FeatureFlags.VANILLA_SET));
  public static final Supplier<LootItemFunctionType<SetCurioAttributesFunction>> CURIO_ATTRIBUTES =
      reg(BuiltInRegistries.LOOT_FUNCTION_TYPE, RegaliaSlotsApi.MODID, "set_curio_attributes",
          new LootItemFunctionType<>(SetCurioAttributesFunction.CODEC));
  public static final Supplier<EquipCurioTrigger> EQUIP_TRIGGER =
      reg(BuiltInRegistries.TRIGGER_TYPES, RegaliaSlotsApi.MODID, "equip_curio",
          EquipCurioTrigger.INSTANCE);
  // Compat: mods built against the real Curios API hard-code the trigger id
  // `curios:equip_curio` in their advancement JSON. We expose the same trigger
  // under the `curios` namespace so those advancements resolve.
  // Distinct instance, exposed as `curios:equip_curio` for Curios-native datapacks/mods. It cannot
  // reuse EquipCurioTrigger.INSTANCE: MappedRegistry forbids the same value under two keys. Runtime
  // triggers fan out to both instances (see EquipCurioTrigger#fire).
  public static final Supplier<EquipCurioTrigger> CURIOS_EQUIP_TRIGGER =
      reg(BuiltInRegistries.TRIGGER_TYPES, "curios", "equip_curio",
          EquipCurioTrigger.CURIOS_COMPAT_INSTANCE);

  // The "inventory" attachment lives in RegaliaSlotsApiAttachments (Fabric Data Attachment API).
  public static final Supplier<DataComponentType<CurioAttributeModifiers>>
      CURIO_ATTRIBUTE_MODIFIERS = reg(BuiltInRegistries.DATA_COMPONENT_TYPE, RegaliaSlotsApi.MODID,
      "attribute_modifiers",
      DataComponentType.<CurioAttributeModifiers>builder()
          .persistent(CurioAttributeModifiers.CODEC)
          .networkSynchronized(CurioAttributeModifiers.STREAM_CODEC)
          .cacheEncoding()
          .build());

  static {
    ArgumentTypeInfo<?, ?> argInfo = SingletonArgumentInfo.contextFree(CurioArgumentType::slot);
    // ArgumentTypeRegistry registers the info in BuiltInRegistries.COMMAND_ARGUMENT_TYPE itself.
    CURIO_SLOT_ARGUMENT = () -> argInfo;
    ArgumentTypeRegistry.registerArgumentType(
        ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "slot_type"),
        CurioArgumentType.class, (ArgumentTypeInfo) argInfo);
  }

  public static void init() {
  }
}
