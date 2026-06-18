package rc55.mc.spitfight;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.LlamaSpitRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.lwjgl.glfw.GLFW;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.client.gui.PlayerSpitBarGuiLayer;
import rc55.mc.spitfight.client.gui.SpitToFaceEffectGuiLayer;
import rc55.mc.spitfight.entity.SpitFightEntityTypes;

import java.util.concurrent.atomic.AtomicInteger;

@Mod(value = SpitFight.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = SpitFight.MODID, value = Dist.CLIENT)
public class SpitFightClient {
    public SpitFightClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        SpitFight.LOGGER.info("SpitFight client constructed.");
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
    }

    public static final KeyMapping SPIT_KEY = new KeyMapping(
            Utils.Translate.modKey("key", "spit"),
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            KeyMapping.Category.GAMEPLAY
    );

    public static final AtomicInteger SPIT_KEY_COUNTER = new AtomicInteger(0);

    @SubscribeEvent
    private static void registerKeyBinding(RegisterKeyMappingsEvent event) {
        event.register(SPIT_KEY);
    }

    @SubscribeEvent
    private static void registerEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SpitFightEntityTypes.SPIT.get(), LlamaSpitRenderer::new);
    }

    @SubscribeEvent
    private static void registerGuiLayerdRenderEffect(RegisterGuiLayersEvent event) {
        PlayerSpitBarGuiLayer.INSTANCE.register(event);
        SpitToFaceEffectGuiLayer.INSTANCE.register(event);
    }
}
