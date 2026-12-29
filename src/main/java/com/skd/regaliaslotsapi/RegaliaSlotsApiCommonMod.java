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

package com.skd.regaliaslotsapi;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.config.ModConfig;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.extensions.RegisterRegaliaSlotsApiExtensionsEvent;
import com.skd.regaliaslotsapi.api.type.ISlotType;
import com.skd.regaliaslotsapi.client.RegaliaSlotsApiClientConfig;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiConfig;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiHelper;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiRegistry;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiEntityManager;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotManager;
import com.skd.regaliaslotsapi.common.event.RegaliaSlotsApiEventHandler;
import com.skd.regaliaslotsapi.common.integration.RegaliaSlotsApiIntegrations;
import com.skd.regaliaslotsapi.common.slottype.LegacySlotManager;
import com.skd.regaliaslotsapi.server.SlotHelper;
import com.skd.regaliaslotsapi.server.command.CurioArgumentType;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiCommand;
import com.skd.regaliaslotsapi.server.command.RegaliaSlotsApiSelectorOptions;

public class RegaliaSlotsApiCommonMod {

  public static void init() {
    RegaliaSlotsApiRegistry.init();
    RegaliaSlotsApiIntegrations.setup();

    NeoForgeConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID, ModConfig.Type.CLIENT,
        RegaliaSlotsApiClientConfig.CLIENT_SPEC);
    NeoForgeConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID, ModConfig.Type.COMMON,
        RegaliaSlotsApiConfig.COMMON_SPEC);
    NeoForgeConfigRegistry.INSTANCE.register(RegaliaSlotsApiConstants.MOD_ID, ModConfig.Type.SERVER,
        RegaliaSlotsApiConfig.SERVER_SPEC);

    RegaliaSlotsApi.setRegaliaSlotsApiHelper(new RegaliaSlotsApiHelper());
    RegisterRegaliaSlotsApiExtensionsEvent.EVENT.invoker().handle(new RegisterRegaliaSlotsApiExtensionsEvent());
    RegaliaSlotsApiSelectorOptions.register();

    LegacySlotManager.buildImcSlotTypes(Stream.empty(), Stream.empty());

    ServerLifecycleEvents.SERVER_STARTING.register(server -> {
      RegaliaSlotsApi.setSlotHelper(new SlotHelper());
      Set<String> slotIds = new HashSet<>();

      for (ISlotType value : RegaliaSlotsApiSlotManager.SERVER.getSlots().values()) {
        RegaliaSlotsApi.getSlotHelper().addSlotType(value);
        slotIds.add(value.getIdentifier());
      }
      CurioArgumentType.slotIds = slotIds;
    });

    ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
      RegaliaSlotsApi.setSlotHelper(null);
    });

    CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
      RegaliaSlotsApiCommand.register(dispatcher, registryAccess);
    });

    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SlotsReloadListener());
    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new EntitiesReloadListener());
    ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new TagsDirtyReloadListener());

    RegaliaSlotsApiEventHandler.register();
    com.skd.regaliaslotsapi.common.network.NetworkHandler.register();
  }

  private static class SlotsReloadListener implements IdentifiableResourceReloadListener {

    @Override
    public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "slots");
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
                                          ProfilerFiller loadProfiler, ProfilerFiller applyProfiler,
                                          Executor loadExecutor, Executor applyExecutor) {
      RegaliaSlotsApiSlotManager managerInstance = new RegaliaSlotsApiSlotManager();
      RegaliaSlotsApiSlotManager.SERVER = managerInstance;
      return managerInstance.reload(barrier, manager, loadProfiler, applyProfiler, loadExecutor, applyExecutor);
    }
  }

  private static class EntitiesReloadListener implements IdentifiableResourceReloadListener {

    @Override
    public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "entities");
    }

    @Override
    public java.util.Collection<ResourceLocation> getFabricDependencies() {
      return java.util.List.of(ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "slots"));
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
                                          ProfilerFiller loadProfiler, ProfilerFiller applyProfiler,
                                          Executor loadExecutor, Executor applyExecutor) {
      RegaliaSlotsApiEntityManager managerInstance = new RegaliaSlotsApiEntityManager();
      RegaliaSlotsApiEntityManager.SERVER = managerInstance;
      return managerInstance.reload(barrier, manager, loadProfiler, applyProfiler, loadExecutor, applyExecutor);
    }
  }

  private static class TagsDirtyReloadListener implements IdentifiableResourceReloadListener {
    @Override
    public ResourceLocation getFabricId() {
      return ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "tags_dirty");
    }

    @Override
    public java.util.Collection<ResourceLocation> getFabricDependencies() {
      return java.util.List.of(
          ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "slots"),
          ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "entities"));
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
                                          ProfilerFiller loadProfiler, ProfilerFiller applyProfiler,
                                          Executor loadExecutor, Executor applyExecutor) {
      return barrier.wait(null).thenRunAsync(() -> {
        RegaliaSlotsApiEventHandler.dirtyTags = true;
      }, applyExecutor);
    }
  }

  public static String itemCacheKey(ItemStack stack) {
    return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString() +
        (!stack.getComponents().isEmpty() ?
            stack.getComponents().stream().map(TypedDataComponent::toString)
                .reduce((s, s2) -> s + s2) : "");
  }
}
