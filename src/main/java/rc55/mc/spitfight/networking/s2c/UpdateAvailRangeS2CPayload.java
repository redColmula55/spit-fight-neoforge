package rc55.mc.spitfight.networking.s2c;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.PlayerSpitData;

public record UpdateAvailRangeS2CPayload(int startX, int startZ, int endX, int endZ) implements CustomPacketPayload {
    public static final Identifier ID = Utils.Id.mod("s2c/range");
    public static final Type<UpdateAvailRangeS2CPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<ByteBuf, UpdateAvailRangeS2CPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, UpdateAvailRangeS2CPayload::startX,
            ByteBufCodecs.INT, UpdateAvailRangeS2CPayload::startZ,
            ByteBufCodecs.INT, UpdateAvailRangeS2CPayload::endX,
            ByteBufCodecs.INT, UpdateAvailRangeS2CPayload::endZ,
            UpdateAvailRangeS2CPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateAvailRangeS2CPayload payload, IPayloadContext context) {
        PlayerSpitData.clientStartX = payload.startX();
        PlayerSpitData.clientStartZ = payload.startZ();
        PlayerSpitData.clientEndX = payload.endX();
        PlayerSpitData.clientEndZ = payload.endZ();
    }
}
