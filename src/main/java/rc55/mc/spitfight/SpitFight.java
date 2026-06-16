package rc55.mc.spitfight;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import rc55.mc.spitfight.api.data.SpitFightDataAttachmentTypes;
import rc55.mc.spitfight.entity.SpitFightEntityTypes;
import rc55.mc.spitfight.networking.c2s.PlayerDrinkWaterC2SPayload;
import rc55.mc.spitfight.networking.c2s.PlayerSpitC2SPayload;
import rc55.mc.spitfight.networking.c2s.PlayerStartChargeC2SPayload;
import rc55.mc.spitfight.networking.s2c.UpdateAvailRangeS2CPayload;
import rc55.mc.spitfight.networking.s2c.SpitToFaceS2CPayload;

@Mod(SpitFight.MODID)
@EventBusSubscriber(modid = SpitFight.MODID)
public class SpitFight {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "spitfight";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public SpitFight(IEventBus modEventBus, ModContainer modContainer) {
        SpitFightEntityTypes.init(modEventBus);
        SpitFightDataAttachmentTypes.init(modEventBus);

        modEventBus.addListener(this::commonSetup);

        modContainer.registerConfig(ModConfig.Type.COMMON, SpitFightConfig.SPEC);

        LOGGER.info("SpitFight construction complete.");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
    }

    @SubscribeEvent
    private static void onServerStarting(ServerStartingEvent event) {
    }

    @SubscribeEvent
    private static void registerServerNetworkingHandler(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        //c2s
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
        registrar.commonToServer(
                PlayerDrinkWaterC2SPayload.TYPE,
                PlayerDrinkWaterC2SPayload.STREAM_CODEC,
                PlayerDrinkWaterC2SPayload::handle
        );
        //s2c
        registrar.commonToClient(
                SpitToFaceS2CPayload.TYPE,
                SpitToFaceS2CPayload.STREAM_CODEC,
                SpitToFaceS2CPayload::handle
        );

        registrar.commonToClient(
                UpdateAvailRangeS2CPayload.TYPE,
                UpdateAvailRangeS2CPayload.STREAM_CODEC,
                UpdateAvailRangeS2CPayload::handle
        );
    }
}
