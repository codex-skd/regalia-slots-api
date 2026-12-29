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
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.DeferredRegister;
import com.skd.regaliaslotsapi.api.CurioAttributeModifiers;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.api.internal.services.IRegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.inventory.container.RegaliaSlotsApiMenu;
import com.skd.regaliaslotsapi.common.util.EquipCurioTrigger;
import com.skd.regaliaslotsapi.server.command.CurioArgumentType;

public class RegaliaSlotsApiRegistry implements IRegaliaSlotsApiRegistry {

  private static final DeferredRegister<CriterionTrigger<?>> CRITERION_TRIGGERS =
      DeferredRegister.create(Registries.TRIGGER_TYPE, RegaliaSlotsApiResources.MOD_ID);
  private static final DeferredRegister<ArgumentTypeInfo<?, ?>> ARGUMENT_TYPES =
      DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, RegaliaSlotsApiResources.MOD_ID);
  private static final DeferredRegister<MenuType<?>> MENU_TYPES =
      DeferredRegister.create(Registries.MENU, RegaliaSlotsApiResources.MOD_ID);
  private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
      DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, RegaliaSlotsApiResources.MOD_ID);

  public static final Supplier<ArgumentTypeInfo<?, ?>> CURIO_SLOT_ARGUMENT =
      ARGUMENT_TYPES.register("slot_type",
                              () -> ArgumentTypeInfos.registerByClass(CurioArgumentType.class,
                                                                      SingletonArgumentInfo.contextFree(
                                                                          CurioArgumentType::slot)));

  public static final Supplier<MenuType<RegaliaSlotsApiMenu>> CURIO_MENU =
      MENU_TYPES.register("curios_container",
                          () -> IForgeMenuType.create(RegaliaSlotsApiMenu::new));
  public static final Supplier<EquipCurioTrigger> EQUIP_TRIGGER =
      CRITERION_TRIGGERS.register("equip_curio", () -> EquipCurioTrigger.INSTANCE);

  public static final Supplier<DataComponentType<CurioAttributeModifiers>> ATTRIBUTE_MODIFIERS =
      DATA_COMPONENTS.register("attribute_modifiers",
                               () -> DataComponentType.<CurioAttributeModifiers>builder()
                                   .persistent(CurioAttributeModifiers.CODEC)
                                   .networkSynchronized(CurioAttributeModifiers.STREAM_CODEC)
                                   .cacheEncoding()
                                   .build());

  public static void init(BusGroup modBusGroup) {
    ARGUMENT_TYPES.register(modBusGroup);
    MENU_TYPES.register(modBusGroup);
    CRITERION_TRIGGERS.register(modBusGroup);
    DATA_COMPONENTS.register(modBusGroup);
  }

  @Override
  public DataComponentType<CurioAttributeModifiers> getAttributeModifierComponent() {
    return ATTRIBUTE_MODIFIERS.get();
  }
}
