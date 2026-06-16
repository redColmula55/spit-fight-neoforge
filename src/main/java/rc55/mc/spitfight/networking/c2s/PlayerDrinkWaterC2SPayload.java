package rc55.mc.spitfight.networking.c2s;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import rc55.mc.spitfight.SpitFightConfig;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.PlayerSpitData;

public record PlayerDrinkWaterC2SPayload() implements CustomPacketPayload {
    public static final Identifier ID = Utils.Id.mod("c2s/drink");
    public static final Type<PlayerDrinkWaterC2SPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<ByteBuf, PlayerDrinkWaterC2SPayload> STREAM_CODEC = StreamCodec.unit(new PlayerDrinkWaterC2SPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlayerDrinkWaterC2SPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            final var player = context.player();
            final var world = player.level();
            PlayerSpitData.get(context.player()).regenerateSpit(SpitFightConfig.DRINK_REGEN_SPIT_COUNT.getAsInt());
            world.playSound(null, player, SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 1f, world.getRandom().nextFloat() * 0.8f + 0.2f);
        });
    }
}
