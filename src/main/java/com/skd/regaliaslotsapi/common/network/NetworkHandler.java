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
 * MERCHANTABILITY or FITNESS FOR PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Curios.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.skd.regaliaslotsapi.common.network;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkProtocol;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;
import com.skd.regaliaslotsapi.common.network.client.CPacketDestroy;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenCurios;
import com.skd.regaliaslotsapi.common.network.client.CPacketOpenVanilla;
import com.skd.regaliaslotsapi.common.network.client.CPacketPage;
import com.skd.regaliaslotsapi.common.network.client.CPacketToggleCosmetics;
import com.skd.regaliaslotsapi.common.network.client.CPacketToggleRender;
import com.skd.regaliaslotsapi.common.network.client.RegaliaSlotsApiClientPayloadHandler;
import com.skd.regaliaslotsapi.common.network.server.RegaliaSlotsApiServerPayloadHandler;
import com.skd.regaliaslotsapi.common.network.server.SPacketBreak;
import com.skd.regaliaslotsapi.common.network.server.SPacketGrabbedItem;
import com.skd.regaliaslotsapi.common.network.server.SPacketPage;
import com.skd.regaliaslotsapi.common.network.server.SPacketQuickMove;
import com.skd.regaliaslotsapi.common.network.server.SPacketSetIcons;
import com.skd.regaliaslotsapi.common.network.server.sync.*;

public class NetworkHandler {

  public static final SimpleChannel CHANNEL = ChannelBuilder
      .named(RegaliaSlotsApiConstants.MOD_ID + ":main")
      .networkProtocolVersion(1)
      .simpleChannel();

  public static void sendToPlayer(ServerPlayer player, Object payload) {
    CHANNEL.send(payload, PacketDistributor.PLAYER.with(player));
  }

  public static void sendToServer(Object payload) {
    CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, Object payload) {
    CHANNEL.send(payload, PacketDistributor.TRACKING_ENTITY_AND_SELF.with(entity));
  }

  public static void sendToAllPlayers(Object payload) {
    CHANNEL.send(payload, PacketDistributor.ALL.noArg());
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void register() {
    // Client-to-server packets
    CHANNEL.messageBuilder(CPacketDestroy.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketDestroy.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handleDestroyPacket((CPacketDestroy) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(CPacketOpenCurios.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketOpenCurios.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handleOpenCurios((CPacketOpenCurios) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(CPacketOpenVanilla.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketOpenVanilla.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handleOpenVanilla((CPacketOpenVanilla) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(CPacketPage.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketPage.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handlePage((CPacketPage) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(CPacketToggleRender.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketToggleRender.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handlerToggleRender((CPacketToggleRender) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(CPacketToggleCosmetics.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) CPacketToggleCosmetics.STREAM_CODEC)
        .direction(PacketFlow.SERVERBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiServerPayloadHandler.getInstance().handlerToggleCosmetics((CPacketToggleCosmetics) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();

    // Server-to-client packets
    CHANNEL.messageBuilder(SPacketSyncStack.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncStack.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncStack) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketGrabbedItem.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketGrabbedItem.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketGrabbedItem) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSyncCurios.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncCurios.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncCurios) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSyncData.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncData.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncData) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSyncModifiers.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncModifiers.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncModifiers) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSyncRender.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncRender.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncRender) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSyncActiveState.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSyncActiveState.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSyncActiveState) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketBreak.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketBreak.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketBreak) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketPage.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketPage.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketPage) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketSetIcons.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketSetIcons.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketSetIcons) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
    CHANNEL.messageBuilder(SPacketQuickMove.class, NetworkProtocol.PLAY)
        .codec((net.minecraft.network.codec.StreamCodec) (net.minecraft.network.codec.StreamCodec<?, ?>) SPacketQuickMove.STREAM_CODEC)
        .direction(PacketFlow.CLIENTBOUND)
        .consumerMainThread((p, ctx) -> RegaliaSlotsApiClientPayloadHandler.getInstance().handle((SPacketQuickMove) p, (net.minecraftforge.event.network.CustomPayloadEvent.Context) ctx))
        .add();
  }
}
