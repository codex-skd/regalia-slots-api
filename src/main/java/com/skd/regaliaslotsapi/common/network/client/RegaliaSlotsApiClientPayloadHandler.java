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

package com.skd.regaliaslotsapi.common.network.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.common.network.server.SPacketBreak;
import com.skd.regaliaslotsapi.common.network.server.SPacketGrabbedItem;
import com.skd.regaliaslotsapi.common.network.server.SPacketPage;
import com.skd.regaliaslotsapi.common.network.server.SPacketQuickMove;
import com.skd.regaliaslotsapi.common.network.server.SPacketSetIcons;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncActiveState;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncCurios;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncData;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncModifiers;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncRender;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack;

public class RegaliaSlotsApiClientPayloadHandler {

  private static final RegaliaSlotsApiClientPayloadHandler INSTANCE = new RegaliaSlotsApiClientPayloadHandler();

  public static RegaliaSlotsApiClientPayloadHandler getInstance() {
    return INSTANCE;
  }

  private static void handle(final ClientPlayNetworking.Context ctx, Runnable handler) {
    try {
      handler.run();
    } catch (Exception e) {
      RegaliaSlotsApiConstants.LOG.error("Failed to handle curios network payload", e);
      ctx.responseSender().disconnect(Component.translatable("curios.networking.failed"));
    }
  }

  public void handle(final SPacketSetIcons data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketQuickMove data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketPage data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketBreak data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncRender data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncModifiers data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncData data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncCurios data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketGrabbedItem data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncStack data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }

  public void handle(final SPacketSyncActiveState data, final ClientPlayNetworking.Context ctx) {
    handle(ctx, () -> RegaliaSlotsApiClientPackets.handle(data));
  }
}
