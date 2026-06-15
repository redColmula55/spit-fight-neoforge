package rc55.mc.spitfight;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import rc55.mc.spitfight.api.data.PlayerSpitData;
import rc55.mc.spitfight.networking.PlayerSpitC2SPayload;
import rc55.mc.spitfight.networking.PlayerStartChargeC2SPayload;

public class SpitFightEvents {
    @SubscribeEvent
    public static void registerServerNetworkingHandler(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.commonToServer(
                PlayerSpitC2SPayload.TYPE,
                PlayerSpitC2SPayload.STREAM_CODEC,
                PlayerSpitC2SPayload::handle
        );
        registrar.commonToServer(
                PlayerStartChargeC2SPayload.TYPE,
                PlayerStartChargeC2SPayload.STREAM_CODEC,
                PlayerStartChargeC2SPayload::handle
        );
    }

    @SubscribeEvent
    public static void tickPlayerSpit(PlayerTickEvent.Post event) {
        PlayerSpitData.get(event.getEntity()).tick();
    }
}
