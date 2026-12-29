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

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.PacketDistributor;

public class RegaliaSlotsApiPacketDistributor {

  public static void sendToPlayer(ServerPlayer player, Object payload) {
    NetworkHandler.CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object payload) {
    NetworkHandler.CHANNEL.send(payload, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
  }

  public static void sendToServer(Object payload) {
    NetworkHandler.CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
  }
}
