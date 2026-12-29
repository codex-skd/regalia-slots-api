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

import java.util.function.UnaryOperator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.common.inventory.CurioSlot;

public final class SlotIconResolver implements UnaryOperator<Identifier> {

  private static final Identifier FALLBACK_ICON =
      RegaliaSlotsApiResources.resource("slot/empty_curio_slot");

  private static final SlotIconResolver INSTANCE = new SlotIconResolver();

  private SlotIconResolver() {
  }

  public static void install() {
    CurioSlot.iconResolver = INSTANCE;
  }

  @Override
  public Identifier apply(Identifier icon) {

    if (icon == null) {
      return null;
    }

    try {
      AtlasManager atlasManager = Minecraft.getInstance().getAtlasManager();
      TextureAtlas atlas = atlasManager.getAtlasOrThrow(AtlasIds.GUI);

      if (MissingTextureAtlasSprite.getLocation()
          .equals(atlas.getSprite(icon).contents().name())) {
        return FALLBACK_ICON;
      }
    } catch (Exception ignored) {
      return icon;
    }
    return icon;
  }
}
