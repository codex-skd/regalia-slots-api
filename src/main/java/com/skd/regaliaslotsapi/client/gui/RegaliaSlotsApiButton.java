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

package com.skd.regaliaslotsapi.client.gui;

import org.jetbrains.annotations.NotNull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.ItemStack;
import com.skd.regaliaslotsapi.common.network.client.ClientPacketDistributor;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApi;
import com.skd.regaliaslotsapi.api.client.ICuriosScreen;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenCurios;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenVanilla;

public class RegaliaSlotsApiButton extends ImageButton {

  public static final WidgetSprites BIG =
      new WidgetSprites(ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "button"),
          ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "button_highlighted"));
  public static final WidgetSprites SMALL =
      new WidgetSprites(ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "button_small"),
          ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApi.MODID, "button_small_highlighted"));
  private final AbstractContainerScreen<?> parentGui;

  RegaliaSlotsApiButton(AbstractContainerScreen<?> parentGui, int xIn, int yIn, int widthIn, int heightIn,
               WidgetSprites sprites) {
    super(xIn, yIn, widthIn, heightIn, sprites,
        (button) -> {
          Minecraft mc = Minecraft.getInstance();

          if (mc.player != null) {
            ItemStack stack = mc.player.containerMenu.getCarried();
            mc.player.containerMenu.setCarried(ItemStack.EMPTY);

            if (parentGui instanceof ICuriosScreen) {
              InventoryScreen inventory = new InventoryScreen(mc.player);
              mc.setScreen(inventory);
              mc.player.containerMenu.setCarried(stack);
              ClientPacketDistributor.sendToServer(new CPacketOpenVanilla(stack));
            } else {

              if (parentGui instanceof InventoryScreen inventory) {
                RecipeBookComponent recipeBookGui = inventory.getRecipeBookComponent();

                if (recipeBookGui.isVisible()) {
                  recipeBookGui.toggleVisibility();
                }
              }
              ClientPacketDistributor.sendToServer(new CPacketOpenCurios(stack));
            }
          }
        });
    this.parentGui = parentGui;
  }

  @Override
  public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY,
                           float partialTicks) {
    Tuple<Integer, Integer> offsets =
        RegaliaSlotsApiScreen.getButtonOffset(parentGui instanceof CreativeModeInventoryScreen);
    this.setX(parentGui.leftPos + offsets.getA() + 2);
    int yOffset = parentGui instanceof CreativeModeInventoryScreen ? 70 : 85;
    this.setY(parentGui.topPos + offsets.getB() + yOffset);

    if (parentGui instanceof CreativeModeInventoryScreen gui) {
      boolean isInventoryTab = gui.isInventoryOpen();
      this.active = isInventoryTab;

      if (!isInventoryTab) {
        return;
      }
    }
    super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
  }
}
