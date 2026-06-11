package rc55.mc.spitfight;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import rc55.mc.spitfight.networking.PlayerSpitC2SPayload;

public class SpitFightEvents {
    @SubscribeEvent
    public static void registerServerNetworkingHandler(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        registrar.commonToServer(
                PlayerSpitC2SPayload.TYPE,
                PlayerSpitC2SPayload.STREAM_CODEC,
                PlayerSpitC2SPayload::handle
        );
    }
}
