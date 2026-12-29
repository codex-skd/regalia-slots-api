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

import org.jetbrains.annotations.NotNull;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;

public record SPacketSyncRender(int entityId, String curioId, int slotId, boolean value) implements
    CustomPacketPayload {

  public static final Type<SPacketSyncRender> TYPE =
      new Type<>(Identifier.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "sync_render"));

  public static final StreamCodec<RegistryFriendlyByteBuf, SPacketSyncRender> STREAM_CODEC =
      StreamCodec.composite(ByteBufCodecs.INT, SPacketSyncRender::entityId,
          ByteBufCodecs.STRING_UTF8, SPacketSyncRender::curioId, ByteBufCodecs.INT,
          SPacketSyncRender::slotId, ByteBufCodecs.BOOL, SPacketSyncRender::value,
          SPacketSyncRender::new);

  @NotNull
  @Override
  public Type<? extends CustomPacketPayload> type() {
    return TYPE;
  }
}
