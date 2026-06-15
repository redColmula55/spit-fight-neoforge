package rc55.mc.spitfight.networking;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.client.gui.SpitToFaceEffectGuiLayer;

public record SpitToFaceS2CPayload() implements CustomPacketPayload {
    public static final Identifier PACK_ID = Utils.Id.mod("s2c/to_face");
    public static final Type<SpitToFaceS2CPayload> TYPE = new Type<>(PACK_ID);
    public static final StreamCodec<ByteBuf, SpitToFaceS2CPayload> STREAM_CODEC = StreamCodec.unit(new SpitToFaceS2CPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SpitToFaceS2CPayload payload, IPayloadContext context) {
        SpitToFaceEffectGuiLayer.INSTANCE.onSpitToFace();
    }
}
