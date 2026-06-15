package rc55.mc.spitfight;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LlamaSpitRenderer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.client.gui.PlayerSpitBarGuiLayer;
import rc55.mc.spitfight.client.gui.SpitToFaceEffectGuiLayer;
import rc55.mc.spitfight.entity.SpitFightEntityTypes;
import rc55.mc.spitfight.networking.PlayerSpitC2SPayload;
import rc55.mc.spitfight.networking.PlayerStartChargeC2SPayload;

import java.util.concurrent.atomic.AtomicInteger;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = SpitFight.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = SpitFight.MODID, value = Dist.CLIENT)
public class SpitFightClient {
    public SpitFightClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        //container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
    }

    public static final KeyMapping SPIT_KEY = new KeyMapping(
            Utils.Translate.modKey("key", "spit"),
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P,
            KeyMapping.Category.GAMEPLAY
    );

    @SubscribeEvent
    public static void registerKeyBinding(RegisterKeyMappingsEvent event) {
        event.register(SPIT_KEY);
    }

    public static final AtomicInteger COUNTER = new AtomicInteger(0);

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        final Minecraft client = Minecraft.getInstance();
        //仅在游戏内响应
        if (client.level == null) {
            COUNTER.set(0);
            return;
        }

        if (SPIT_KEY.isDown()) {
            if (COUNTER.addAndGet(1) == 1) {
                //开始蓄力
                ClientPacketDistributor.sendToServer(new PlayerStartChargeC2SPayload());
            }
        } else {
            final Player player = client.player;
            if (COUNTER.get() > 0) {
                //完成蓄力，发包
                ClientPacketDistributor.sendToServer(new PlayerSpitC2SPayload(
                        Math.max(COUNTER.get(), 5),
                        player.pick(50.0, 0, false).getLocation()
                ));
            }
            COUNTER.set(0);
        }
    }

    @SubscribeEvent
    public static void registerEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SpitFightEntityTypes.SPIT.get(), LlamaSpitRenderer::new);
    }

    @SubscribeEvent
    public static void renderEffect(RegisterGuiLayersEvent event) {
        PlayerSpitBarGuiLayer.INSTANCE.register(event);
        SpitToFaceEffectGuiLayer.INSTANCE.register(event);
    }
}
