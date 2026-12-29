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

import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import fuzs.forgeconfigapiport.fabric.api.v5.ConfigRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.world.item.ItemStack;
import com.skd.regaliaslotsapi.api.extensions.RegisterRegaliaSlotsApiExtensionsEvent;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiCommonEvents;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotResources;
import com.skd.regaliaslotsapi.common.integration.RegaliaSlotsApiIntegrations;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiClientConfig;
import com.skd.regaliaslotsapi.common.network.NetworkHandler;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiCommand;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiSelectorOptions;

public class RegaliaSlotsApiCommonMod {

  public static void init() {
    RegaliaSlotsApiRegistry.init();
    RegaliaSlotsApiIntegrations.setup();

    ConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID,
        net.neoforged.fml.config.ModConfig.Type.CLIENT, RegaliaSlotsApiClientConfig.CLIENT_SPEC);
    ConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID,
        net.neoforged.fml.config.ModConfig.Type.COMMON, RegaliaSlotsApiConfig.COMMON_SPEC);
    ConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID,
        net.neoforged.fml.config.ModConfig.Type.SERVER, RegaliaSlotsApiConfig.SERVER_SPEC);

    RegisterRegaliaSlotsApiExtensionsEvent.EVENT.invoker()
        .handle(new RegisterRegaliaSlotsApiExtensionsEvent());
    RegaliaSlotsApiSelectorOptions.register();

    RegaliaSlotsApiCommonEvents.register();

    NetworkHandler.register();

    CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
        RegaliaSlotsApiCommand.register(dispatcher, registryAccess));

    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(
        RegaliaSlotsApiSlotResources.ID,
        provider -> new SlotsReloadListener(provider));
  }

  private static class SlotsReloadListener implements IdentifiableResourceReloadListener {

    private final net.minecraft.core.HolderLookup.Provider registryProvider;

    SlotsReloadListener(net.minecraft.core.HolderLookup.Provider registryProvider) {
      this.registryProvider = registryProvider;
    }

    @Override
    public Identifier getFabricId() {
      return RegaliaSlotsApiSlotResources.ID;
    }

    @Override
    public Collection<Identifier> getFabricDependencies() {
      return List.of();
    }

    @Override
    public CompletableFuture<Void> reload(SharedState sharedState, Executor loadExecutor,
                                          PreparationBarrier barrier, Executor applyExecutor) {
      RegaliaSlotsApiSlotResources instance =
          new RegaliaSlotsApiSlotResources(this.registryProvider);
      RegaliaSlotsApiSlotResources.SERVER = instance;
      // Tags are not bound yet here, so the data is populated on server start and after /reload.
      return instance.reload(sharedState, loadExecutor, barrier, applyExecutor);
    }
  }

  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
         stack.getComponents().stream().map(TypedDataComponent::toString)
             .reduce((s, s2) -> s + s2) : "");
  }
}
