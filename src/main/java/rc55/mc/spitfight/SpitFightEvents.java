package rc55.mc.spitfight;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.PlayerSpitData;
import rc55.mc.spitfight.api.data.SpitFightDataAttachmentTypes;
import rc55.mc.spitfight.networking.c2s.PlayerDrinkWaterC2SPayload;
import rc55.mc.spitfight.networking.c2s.PlayerSpitC2SPayload;
import rc55.mc.spitfight.networking.c2s.PlayerStartChargeC2SPayload;
import rc55.mc.spitfight.networking.s2c.UpdateAvailRangeS2CPayload;

import static rc55.mc.spitfight.SpitFightClient.SPIT_KEY_COUNTER;

public final class SpitFightEvents {
    private SpitFightEvents(){}

    @EventBusSubscriber(modid = SpitFight.MODID)
    public static final class Common {
        private Common(){}

        @SubscribeEvent
        public static void tickPlayerSpit(PlayerTickEvent.Post event) {
            PlayerSpitData.get(event.getEntity()).tick();
        }

        @SubscribeEvent
        public static void playerChatConsumeSpit(ServerChatEvent event) {
            //消耗口水
            PlayerSpitData.get(event.getPlayer()).consumeSpit(1);
        }

        @SubscribeEvent
        public static void playerDrinkWater(LivingEntityUseItemEvent.Finish event) {
            if (event.getEntity() instanceof Player player) {
                if (event.getItem().is(Tags.Items.DRINKS) || event.getItem().is(Tags.Items.FOODS_SOUP)) {
                    PlayerSpitData.get(player).regenerateSpit(SpitFightConfig.DRINK_REGEN_SPIT_COUNT.getAsInt());
                }
            }
        }

        @SubscribeEvent
        public static void updateClientAvailRange(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PacketDistributor.sendToPlayer(player, new UpdateAvailRangeS2CPayload(
                        SpitFightConfig.AVAIL_RANGE_START_X.getAsInt(),
                        SpitFightConfig.AVAIL_RANGE_START_Z.getAsInt(),
                        SpitFightConfig.AVAIL_RANGE_END_X.getAsInt(),
                        SpitFightConfig.AVAIL_RANGE_END_Z.getAsInt()
                ));
            }
        }
    }

    @EventBusSubscriber(modid = SpitFight.MODID, value = Dist.CLIENT)
    public static final class Client {
        private Client(){}

        @SubscribeEvent
        public static void blockChatForNotEnoughSpit(ClientChatEvent event) {
            final var player = Minecraft.getInstance().player;
            if (player == null) return;
            final PlayerSpitData data = player.getData(SpitFightDataAttachmentTypes.PLAYER_SPIT_DATA);
            if (data.isInRange() && !player.isCreative() && !player.isSpectator() && data.getSpitCount() <= 1) {
                event.setCanceled(true);
                player.sendOverlayMessage(Utils.Translate.of(Utils.Translate.modKey("message", "notEnoughSpit")));
            }
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            final Player player = Minecraft.getInstance().player;
            //仅在游戏内响应
            if (player == null || player.isSpectator()) {
                SPIT_KEY_COUNTER.set(0);
                return;
            }

            if (SpitFightClient.SPIT_KEY.isDown()) {
                if (SPIT_KEY_COUNTER.addAndGet(1) == 1) {
                    //开始蓄力
                    ClientPacketDistributor.sendToServer(new PlayerStartChargeC2SPayload());
                }
            } else {
                if (SPIT_KEY_COUNTER.get() > 0) {
                    //完成蓄力，发包
                    ClientPacketDistributor.sendToServer(new PlayerSpitC2SPayload(
                            SPIT_KEY_COUNTER.get(),
                            player.pick(50.0, 0, false).getLocation()
                    ));
                }
                SPIT_KEY_COUNTER.set(0);
            }
        }

        @SubscribeEvent
        public static void trtDrinkWaterOnClick(InputEvent.MouseButton.Post event) {
            final var player = Minecraft.getInstance().player;
            //空手松开右键时喝水
            if (player != null
                    && !player.isSpectator()
                    && PlayerSpitData.get(player).isInRange()
                    && event.getButton() == Minecraft.getInstance().options.keyUse.getKey().getValue()
                    && event.getAction() == InputConstants.RELEASE
                    && PlayerSpitData.get(player).isNotFull()
                    && player.getActiveItem().isEmpty()
            ) {
                final var world = player.level();
                final var hitResult = Item.getPlayerPOVHitResult(world, player, ClipContext.Fluid.WATER);
                //瞄准水，发包
                if (hitResult.getType() == HitResult.Type.BLOCK && world.getFluidState(hitResult.getBlockPos()).is(FluidTags.WATER)) {
                    ClientPacketDistributor.sendToServer(new PlayerDrinkWaterC2SPayload());
                }
            }
        }
    }
}
