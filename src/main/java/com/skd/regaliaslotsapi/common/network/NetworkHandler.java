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

package com.skd.regaliaslotsapi.common.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.skd.regaliaslotsapi.common.network.client.CPacketDestroy;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenRegaliaSlotsApi;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenVanilla;
import com.skd.regaliaslotsapi.common.network.client.CPacketPage;
import com.skd.regaliaslotsapi.common.network.client.CPacketToggleCosmetics;
import com.skd.regaliaslotsapi.common.network.client.CPacketToggleRender;
import com.skd.regaliaslotsapi.common.network.server.RegaliaSlotsApiServerPayloadHandler;
import com.skd.regaliaslotsapi.common.network.server.SPacketBreak;
import com.skd.regaliaslotsapi.common.network.server.SPacketGrabbedItem;
import com.skd.regaliaslotsapi.common.network.server.SPacketPage;
import com.skd.regaliaslotsapi.common.network.server.SPacketQuickMove;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncActiveState;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncRegaliaSlotsApi;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncData;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncModifiers;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncRender;
import com.skd.regaliaslotsapi.common.network.server.sync.SPacketSyncStack;

public class NetworkHandler {

  public static void register() {
    //Client Packets
    PayloadTypeRegistry.serverboundPlay().register(CPacketDestroy.TYPE, CPacketDestroy.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketOpenRegaliaSlotsApi.TYPE, CPacketOpenRegaliaSlotsApi.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketOpenVanilla.TYPE, CPacketOpenVanilla.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketPage.TYPE, CPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketToggleRender.TYPE, CPacketToggleRender.STREAM_CODEC);
    PayloadTypeRegistry.serverboundPlay().register(CPacketToggleCosmetics.TYPE, CPacketToggleCosmetics.STREAM_CODEC);

    // Server Packets
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncStack.TYPE, SPacketSyncStack.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketGrabbedItem.TYPE, SPacketGrabbedItem.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncRegaliaSlotsApi.TYPE, SPacketSyncRegaliaSlotsApi.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncData.TYPE, SPacketSyncData.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncModifiers.TYPE, SPacketSyncModifiers.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncRender.TYPE, SPacketSyncRender.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketSyncActiveState.TYPE, SPacketSyncActiveState.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketBreak.TYPE, SPacketBreak.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketPage.TYPE, SPacketPage.STREAM_CODEC);
    PayloadTypeRegistry.clientboundPlay().register(SPacketQuickMove.TYPE, SPacketQuickMove.STREAM_CODEC);

    ServerPlayNetworking.registerGlobalReceiver(CPacketDestroy.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handleDestroyPacket);
    ServerPlayNetworking.registerGlobalReceiver(CPacketOpenRegaliaSlotsApi.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handleOpenRegaliaSlotsApi);
    ServerPlayNetworking.registerGlobalReceiver(CPacketOpenVanilla.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handleOpenVanilla);
    ServerPlayNetworking.registerGlobalReceiver(CPacketPage.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handlePage);
    ServerPlayNetworking.registerGlobalReceiver(CPacketToggleRender.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handlerToggleRender);
    ServerPlayNetworking.registerGlobalReceiver(CPacketToggleCosmetics.TYPE,
        RegaliaSlotsApiServerPayloadHandler.getInstance()::handlerToggleCosmetics);
  }
}
