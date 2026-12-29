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

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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

@Environment(EnvType.CLIENT)
public class RegaliaSlotsApiClientNetwork {

  public static void register() {
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncStack.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketGrabbedItem.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncCurios.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncData.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncModifiers.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncRender.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSyncActiveState.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketBreak.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketPage.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketSetIcons.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
    ClientPlayNetworking.registerGlobalReceiver(SPacketQuickMove.TYPE,
        RegaliaSlotsApiClientPayloadHandler.getInstance()::handle);
  }
}
