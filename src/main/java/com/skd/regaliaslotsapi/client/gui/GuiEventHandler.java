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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.util.Tuple;
import net.minecraft.world.inventory.Slot;
import com.skd.regaliaslotsapi.common.network.client.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;
import com.skd.regaliaslotsapi.client.RegaliaSlotsApiClientConfig;
import com.skd.regaliaslotsapi.common.network.client.CPacketDestroy;

@Environment(EnvType.CLIENT)
public class GuiEventHandler {

  public static void register() {
    ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
      GuiEventHandler handler = new GuiEventHandler();
      handler.onInventoryGuiInit(screen);

      ScreenEvents.beforeRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
        handler.onInventoryGuiDrawBackground(s, mouseX, mouseY);
      });

      ScreenMouseEvents.allowMouseClick(screen).register((s, mouseX, mouseY, button) -> {
        handler.onMouseClick(s, mouseX, mouseY);
        return true;
      });
    });
  }

  public void onInventoryGuiInit(Screen screen) {

    if (!RegaliaSlotsApiClientConfig.CLIENT.enableButton.get()) {
      return;
    }

    if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
      AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
      boolean isCreative = screen instanceof CreativeModeInventoryScreen;
      Tuple<Integer, Integer> offsets = RegaliaSlotsApiScreen.getButtonOffset(isCreative);
      int x = offsets.getA();
      int y = offsets.getB();
      int size = isCreative ? 8 : 10;
      int yOffset = isCreative ? 67 : 81;
      Screens.getButtons(screen).add(
          new RegaliaSlotsApiButton(gui, gui.leftPos + x - 2, gui.topPos + y + yOffset, size, size,
              isCreative ? RegaliaSlotsApiButton.SMALL : RegaliaSlotsApiButton.BIG));
    }
  }

  public void onInventoryGuiDrawBackground(Screen screen, int mouseX, int mouseY) {

    if (!(screen instanceof InventoryScreen gui)) {
      return;
    }
    gui.xMouse = mouseX;
    gui.yMouse = mouseY;
  }

  public void onMouseClick(Screen screen, double mouseX, double mouseY) {
    long handle = Minecraft.getInstance().getWindow().getWindow();
    boolean isLeftShiftDown = InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_LEFT_SHIFT);
    boolean isRightShiftDown = InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_RIGHT_SHIFT);
    boolean isShiftDown = isLeftShiftDown || isRightShiftDown;

    if (!(screen instanceof CreativeModeInventoryScreen gui) || !isShiftDown) {
      return;
    }

    if (!gui.isInventoryOpen()) {
      return;
    }
    Slot destroyItemSlot = gui.destroyItemSlot;
    Slot slot = gui.findSlot(mouseX, mouseY);

    if (destroyItemSlot != null && slot == destroyItemSlot) {
      ClientPacketDistributor.sendToServer(new CPacketDestroy());
    }
  }
}
