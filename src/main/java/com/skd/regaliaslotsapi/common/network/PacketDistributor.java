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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with RegaliaSlotsApi.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.common.network;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Fabric replacement for {@code net.neoforged.neoforge.network.PacketDistributor}.
 */
public class PacketDistributor {

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
    ServerPlayNetworking.send(player, payload);
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload) {
    if (entity.level().isClientSide()) {
      return;
    }
    Set<ServerPlayer> recipients = new HashSet<>(PlayerLookup.tracking(entity));
    if (entity instanceof ServerPlayer serverPlayer) {
      recipients.add(serverPlayer);
    }
    for (ServerPlayer recipient : recipients) {
      ServerPlayNetworking.send(recipient, payload);
    }
  }
}
