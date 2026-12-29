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

package com.skd.regaliaslotsapi.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EntityType;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.client.RegaliaSlotsApiRendererRegistry;
import com.skd.regaliaslotsapi.client.gui.GuiEventHandler;
import com.skd.regaliaslotsapi.client.gui.RegaliaSlotsApiScreen;
import com.skd.regaliaslotsapi.client.render.RegaliaSlotsApiLayer;
import com.skd.regaliaslotsapi.common.RegaliaSlotsApiRegistry;

@Environment(EnvType.CLIENT)
public class RegaliaSlotsApiClientSetup {

  public static void init() {
    KeyBindingHelper.registerKeyBinding(KeyRegistry.openCurios);
    RegaliaSlotsApi.setIconHelper(new IconHelper());
    ClientEventHandler.register();
    GuiEventHandler.register();
    MenuScreens.register(RegaliaSlotsApiRegistry.CURIO_MENU.get(), RegaliaSlotsApiScreen::new);
    LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
        (entityType, entityRenderer, registrationHelper, context) -> {
          if (entityRenderer instanceof PlayerRenderer playerRenderer) {
            // The NeoForge build registers the Curios CuriosLayer shim for mods that look it up by class; the Curios layer is excluded on Fabric.
            registrationHelper.register(new RegaliaSlotsApiLayer<>(playerRenderer));
          }
          if (entityType == EntityType.PLAYER) {
            RegaliaSlotsApiRendererRegistry.load();
          }
        });
  }
}
