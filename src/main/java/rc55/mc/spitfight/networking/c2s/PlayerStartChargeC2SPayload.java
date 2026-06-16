package rc55.mc.spitfight.networking.c2s;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.PlayerSpitData;

public record PlayerStartChargeC2SPayload() implements CustomPacketPayload {
    public static final Identifier PACK_ID = Utils.Id.mod("c2s/player_charge");
    public static final Type<PlayerStartChargeC2SPayload> TYPE = new Type<>(PACK_ID);
    public static final StreamCodec<ByteBuf, PlayerStartChargeC2SPayload> STREAM_CODEC = StreamCodec.unit(new PlayerStartChargeC2SPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlayerStartChargeC2SPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            final var player = context.player();
            PlayerSpitData.get(player).onStartCharge();
        });
    }
}
