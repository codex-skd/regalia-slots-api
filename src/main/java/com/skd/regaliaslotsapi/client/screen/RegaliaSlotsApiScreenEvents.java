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

package com.skd.regaliaslotsapi.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Pair;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;
import com.skd.regaliaslotsapi.client.screen.button.RegaliaSlotsApiButton;
import com.skd.regaliaslotsapi.common.network.client.CPacketDestroy;
import com.skd.regaliaslotsapi.common.network.client.ClientPacketDistributor;
import com.skd.regaliaslotsapi.config.RegaliaSlotsApiClientConfig;

@Environment(EnvType.CLIENT)
public class RegaliaSlotsApiScreenEvents {

  public static void register() {
    ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
      postScreenInit(screen);
      ScreenMouseEvents.allowMouseClick(screen).register(RegaliaSlotsApiScreenEvents::preMouseClick);
    });
  }

  public static void postScreenInit(final Screen screen) {

    if (!RegaliaSlotsApiClientConfig.CLIENT.enableButton.get()) {
      return;
    }

    if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
      AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
      boolean isCreative = screen instanceof CreativeModeInventoryScreen;
      Pair<Integer, Integer> offsets = RegaliaSlotsApiScreen.getButtonOffset(isCreative);
      int x = offsets.getFirst();
      int y = offsets.getSecond();
      int size = isCreative ? 8 : 10;
      int yOffset = isCreative ? 67 : 81;
      Screens.getWidgets(screen).add(
          new RegaliaSlotsApiButton(gui, gui.leftPos + x - 2, gui.topPos + y + yOffset, size, size,
                           isCreative ? RegaliaSlotsApiButton.SMALL : RegaliaSlotsApiButton.BIG));
    }
  }

  public static boolean preMouseClick(final Screen screen, final MouseButtonEvent event) {
    Window window = Minecraft.getInstance().getWindow();
    boolean isLeftShiftDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT);
    boolean isRightShiftDown = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
    boolean isShiftDown = isLeftShiftDown || isRightShiftDown;

    if (!(screen instanceof CreativeModeInventoryScreen gui) || !isShiftDown
        || !gui.isInventoryOpen()) {
      return true;
    }
    Slot destroyItemSlot = gui.destroyItemSlot;
    Slot slot = gui.getHoveredSlot(event.x(), event.y());

    if (destroyItemSlot != null && slot == destroyItemSlot) {
      ClientPacketDistributor.sendToServer(new CPacketDestroy());
    }
    return true;
  }
}
