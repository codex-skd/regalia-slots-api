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

package com.skd.regaliaslotsapi.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import com.skd.regaliaslotsapi.client.screen.RegaliaSlotsApiScreen;
import com.skd.regaliaslotsapi.client.screen.RegaliaSlotsApiScreenEvents;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiClientExtensions;
import com.skd.regaliaslotsapi.impl.RegaliaSlotsApiRegistry;

@Environment(EnvType.CLIENT)
public class RegaliaSlotsApiClientSetup {

  @SuppressWarnings({"rawtypes", "unchecked"})
  public static void init() {
    KeyMapping.Category.register(RegaliaSlotsApiKeyMappings.CURIOS_KEY_CATEGORY.id());
    KeyMappingHelper.registerKeyMapping(RegaliaSlotsApiKeyMappings.OPEN_CURIOS_INVENTORY);
    RegaliaSlotsApiClientEvents.register();
    RegaliaSlotsApiScreenEvents.register();
    MenuScreens.register(RegaliaSlotsApiRegistry.CURIO_MENU.get(), RegaliaSlotsApiScreen::new);
    LivingEntityRenderLayerRegistrationCallback.EVENT.register(
        (entityType, entityRenderer, registrationHelper, context) -> {
          if (entityRenderer instanceof LivingEntityRenderer) {
            LivingEntityRenderer renderer = (LivingEntityRenderer) entityRenderer;
            registrationHelper.register(new RegaliaSlotsApiLayer(renderer, context));
          }
          if (entityType == EntityTypes.PLAYER) {
            RegaliaSlotsApiClientExtensions.loadRenderers();
          }
        });
  }
}
