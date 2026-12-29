package com.skd.regaliaslotsapi.common.network.server.sync;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import com.skd.regaliaslotsapi.RegaliaSlotsApiConstants;

import org.jetbrains.annotations.NotNull;

public record SPacketSyncActiveState(int entityId, String curioId, int slotId, boolean value) implements
        CustomPacketPayload {

    public static final Type<SPacketSyncActiveState> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RegaliaSlotsApiConstants.MOD_ID, "sync_active"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SPacketSyncActiveState> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.INT, SPacketSyncActiveState::entityId,
                    ByteBufCodecs.STRING_UTF8, SPacketSyncActiveState::curioId, ByteBufCodecs.INT,
                    SPacketSyncActiveState::slotId, ByteBufCodecs.BOOL, SPacketSyncActiveState::value,
                    SPacketSyncActiveState::new);

    @NotNull
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
