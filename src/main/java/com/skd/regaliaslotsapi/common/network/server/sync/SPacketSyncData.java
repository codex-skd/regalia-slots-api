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

package com.skd.regaliaslotsapi.common.network.server.sync;

import javax.annotation.Nonnull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import com.skd.regaliaslotsapi.common.network.RegaliaSlotsApiPacketDistributor;
import com.skd.regaliaslotsapi.api.RegaliaSlotsApiResources;
import com.skd.regaliaslotsapi.common.data.RegaliaSlotsApiSlotResources;

public record SPacketSyncData(RegaliaSlotsApiSlotResources slotResources)
    implements CustomPacketPayload {

  public static final Type<SPacketSyncData> TYPE = new Type<>(RegaliaSlotsApiResources.resource("sync_data"));
  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketSyncData> STREAM_CODEC =
      StreamCodec.composite(
          RegaliaSlotsApiSlotResources.STREAM_CODEC,
          SPacketSyncData::slotResources,
          SPacketSyncData::new
      );

  public static void send(ServerPlayer player) {
    RegaliaSlotsApiPacketDistributor.sendToPlayer(player, new SPacketSyncData(RegaliaSlotsApiSlotResources.SERVER));
  }

  @Nonnull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
