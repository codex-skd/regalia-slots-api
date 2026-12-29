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

package com.skd.regaliaslotsapi;

import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiSlotTypes;
import com.skd.regaliaslotsapi.api.extensions.RegisterRegaliaSlotsApiExtensionsEvent;
import com.skd.regaliaslotsapi.api.internal.RegaliaSlotsApiServices;
import com.skd.regaliaslotsapi.api.type.capability.ICurioItem;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;
import com.skd.regaliaslotsapi.common.capability.CurioInventoryCapability;
import com.skd.regaliaslotsapi.common.capability.ItemCapabilityProvider;
import com.skd.regaliaslotsapi.common.capability.ItemizedRegaliaSlotsApiCapability;
import com.skd.regaliaslotsapi.common.capability.RegaliaInventoryProvider;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotResources;
import com.skd.regaliaslotsapi.common.integration.RegaliaSlotsApiIntegrations;
import com.skd.regaliaslotsapi.common.network.NetworkHandler;
import com.skd.regaliaslotsapi.compat.curios.RegaliaCurioAdapter;
import com.skd.regaliaslotsapi.compat.curios.RegaliaExtensionsAdapter;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiClientConfig;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiCommand;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiSelectorOptions;

@Mod(RegaliaSlotsApiConstants.MOD_ID)
public class RegaliaSlotsApiCommonMod {

  private final BusGroup modBusGroup;

  public RegaliaSlotsApiCommonMod(FMLJavaModLoadingContext context) {
    NetworkHandler.register();
    this.modBusGroup = context.getModBusGroup();
    RegaliaSlotsApiRegistry.init(this.modBusGroup);
    RegaliaSlotsApiIntegrations.setup(this.modBusGroup);
    if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
      new com.skd.regaliaslotsapi.client.RegaliaSlotsApiClientMod(context);
    }
    FMLCommonSetupEvent.getBus(this.modBusGroup).addListener(this::setup);
    RegisterCommandsEvent.BUS.addListener(this::registerCommands);
    AddReloadListenerEvent.BUS.addListener(this::reload);
    PlayerEvent.Clone.BUS.addListener(this::onPlayerClone);
    AttachCapabilitiesEvent.Entities.BUS.addListener(this::attachEntityCapabilities);
    AttachCapabilitiesEvent.ItemStacks.BUS.addListener(this::attachItemCapabilities);
    context.registerConfig(ModConfig.Type.CLIENT, RegaliaSlotsApiClientConfig.CLIENT_SPEC);
    context.registerConfig(ModConfig.Type.COMMON, RegaliaSlotsApiConfig.COMMON_SPEC);
    context.registerConfig(ModConfig.Type.SERVER, RegaliaSlotsApiConfig.SERVER_SPEC);
  }

  private void setup(FMLCommonSetupEvent evt) {
    RegaliaSlotsApiCommonEvents.register();
    RegisterRegaliaSlotsApiExtensionsEvent.getBus(this.modBusGroup).post(new RegisterRegaliaSlotsApiExtensionsEvent());
    evt.enqueueWork(RegaliaSlotsApiSelectorOptions::register);
  }

  private void registerCommands(RegisterCommandsEvent evt) {
    RegaliaSlotsApiCommand.register(evt.getDispatcher(), evt.getBuildContext());
  }

  private void reload(final AddReloadListenerEvent evt) {
    RegaliaSlotsApiSlotResources.SERVER = new RegaliaSlotsApiSlotResources(evt.getRegistries());
    evt.addListener(RegaliaSlotsApiSlotResources.SERVER);
  }

  private void attachEntityCapabilities(AttachCapabilitiesEvent.Entities evt) {

    if (evt.getObject() instanceof LivingEntity livingEntity) {
      RegaliaInventoryProvider provider = new RegaliaInventoryProvider(livingEntity);
      evt.addCapability(RegaliaSlotsApiCapability.ID_INVENTORY, provider);
      evt.addListener(provider::invalidate);
    }
  }

  private void attachItemCapabilities(AttachCapabilitiesEvent.ItemStacks evt) {
    ItemStack stack = evt.getObject();
    Item item = stack.getItem();
    ICurioItem curioItem = RegaliaSlotsApiServices.EXTENSIONS.getCurioItem(item);

    if (curioItem == null && item instanceof ICurioItem itemCurio) {
      curioItem = itemCurio;
    }

    if (curioItem != null && curioItem.hasCurioCapability(stack)) {
      evt.addCapability(RegaliaSlotsApiCapability.ID_ITEM,
          new ItemCapabilityProvider<>(RegaliaSlotsApiCapability.ITEM,
              new ItemizedRegaliaSlotsApiCapability(curioItem, stack)));
      return;
    }

    top.theillusivec4.curios.api.type.capability.ICurioItem compatItem =
        RegaliaExtensionsAdapter.getRegisteredCurioItem(item);
    if (compatItem != null) {
      evt.addCapability(RegaliaSlotsApiCapability.ID_ITEM,
          new ItemCapabilityProvider<>(RegaliaSlotsApiCapability.ITEM,
              new RegaliaCurioAdapter(compatItem, stack)));
    }
  }

  private void onPlayerClone(PlayerEvent.Clone evt) {
    evt.getOriginal().reviveCaps();
    evt.getOriginal().getCapability(RegaliaSlotsApiCapability.INVENTORY)
        .ifPresent(oldHandler ->
            evt.getEntity().getCapability(RegaliaSlotsApiCapability.INVENTORY)
                .ifPresent(newHandler -> {
                  newHandler.readTag(oldHandler.writeTag());
                  newHandler.reset();
                }));
    evt.getOriginal().invalidateCaps();
  }




  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
         stack.getComponents().stream().map(TypedDataComponent::toString)
             .reduce((s, s2) -> s + s2) : "");
  }
}
