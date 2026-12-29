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

package com.skd.regaliaslotsapi.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;

public class RegaliaSlotsApiClientConfig {

  public static final ForgeConfigSpec CLIENT_SPEC;
  public static final Client CLIENT;
  private static final String CONFIG_PREFIX = "gui." + RegaliaSlotsApiConstants.MOD_ID + ".config.";

  static {
    final Pair<Client, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder()
        .configure(Client::new);
    CLIENT_SPEC = specPair.getRight();
    CLIENT = specPair.getLeft();
  }

  public static class Client {

    public final ForgeConfigSpec.BooleanValue renderRegaliaSlotsApi;
    public final ForgeConfigSpec.BooleanValue enableButton;
    public final ForgeConfigSpec.IntValue buttonXOffset;
    public final ForgeConfigSpec.IntValue buttonYOffset;
    public final ForgeConfigSpec.IntValue creativeButtonXOffset;
    public final ForgeConfigSpec.IntValue creativeButtonYOffset;
    public final ForgeConfigSpec.EnumValue<ButtonCorner> buttonCorner;

    Client(ForgeConfigSpec.Builder builder) {

      builder.comment("Client only settings, mostly things related to rendering").push("client");

      renderRegaliaSlotsApi = builder.comment("Set to true to enable rendering curios")
          .translation(CONFIG_PREFIX + "renderRegaliaSlotsApi").define("renderRegaliaSlotsApi", true);
      enableButton = builder.comment("Set to true to enable the RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "enableButton").define("enableButton", true);
      buttonXOffset = builder.comment("The X-Offset for the RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "buttonXOffset")
          .defineInRange("buttonXOffset", 0, -100, 100);
      buttonYOffset = builder.comment("The Y-Offset for the RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "buttonYOffset")
          .defineInRange("buttonYOffset", 0, -100, 100);
      creativeButtonXOffset = builder.comment("The X-Offset for the Creative RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "creativeButtonXOffset")
          .defineInRange("creativeButtonXOffset", 0, -100, 100);
      creativeButtonYOffset = builder.comment("The Y-Offset for the Creative RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "creativeButtonYOffset")
          .defineInRange("creativeButtonYOffset", 0, -100, 100);
      buttonCorner = builder.comment("The corner for the RegaliaSlotsApi GUI button")
          .translation(CONFIG_PREFIX + "buttonCorner")
          .defineEnum("buttonCorner", ButtonCorner.TOP_LEFT);

      builder.pop();
    }

    public enum ButtonCorner {
      TOP_LEFT(26, -75, 73, -62), TOP_RIGHT(61, -75, 95, -62), BOTTOM_LEFT(26, -20, 73,
          -29), BOTTOM_RIGHT(61, -20, 95, -29);

      final int xoffset;
      final int yoffset;
      final int creativeXoffset;
      final int creativeYoffset;

      ButtonCorner(int x, int y, int creativeX, int creativeY) {
        xoffset = x;
        yoffset = y;
        creativeXoffset = creativeX;
        creativeYoffset = creativeY;
      }

      public int getXoffset() {
        return xoffset;
      }

      public int getYoffset() {
        return yoffset;
      }

      public int getCreativeXoffset() {
        return creativeXoffset;
      }

      public int getCreativeYoffset() {
        return creativeYoffset;
      }
    }
  }
}
