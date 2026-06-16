package rc55.mc.spitfight.networking.c2s;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import rc55.mc.spitfight.SpitFightConfig;
import rc55.mc.spitfight.api.Utils;
import rc55.mc.spitfight.api.data.PlayerSpitData;
import rc55.mc.spitfight.entity.SpitEntity;

public record PlayerSpitC2SPayload(int strength, Vec3 vector) implements CustomPacketPayload {
    public static final Identifier PACK_ID = Utils.Id.mod("c2s/spit");
    public static final Type<PlayerSpitC2SPayload> TYPE = new Type<>(PACK_ID);

    public static final StreamCodec<ByteBuf, PlayerSpitC2SPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            PlayerSpitC2SPayload::strength,
            Vec3.STREAM_CODEC,
            PlayerSpitC2SPayload::vector,
            PlayerSpitC2SPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PlayerSpitC2SPayload payload, IPayloadContext context) {
        final int strength = payload.strength();
        final Vec3 vec3 = payload.vector();
        context.enqueueWork(() -> {
            final var player = context.player();
            final var world = context.player().level();

            final var spitData = PlayerSpitData.get(player);
            spitData.onStopCharging();
            //口水不足且非创造
            if (spitData.getSpitCount() < SpitFightConfig.PLAYER_SPIT_MIN_COUNT.getAsInt() && !player.isCreative()) {
                player.sendOverlayMessage(Utils.Translate.of(Utils.Translate.modKey("message", "notEnoughSpit")));
                return;
            } else if (!spitData.isInRange()) {
                //限制在范围外玩家
                player.sendOverlayMessage(Utils.Translate.of(Utils.Translate.modKey("message", "outOfRange")));
                return;
            }
            final SpitEntity spit = new SpitEntity(world, player, spitData.getCountForSpit(strength));

            double dx = vec3.x - player.getX();
            double dy = vec3.y - spit.getY();
            double dz = vec3.z - player.getZ();
            double yo = Math.sqrt(dx * dx + dz * dz) * 0.05F;
            if (world instanceof ServerLevel) {
                // TODO: 准度或许可以通过某种方式更改？
                Projectile.spawnProjectileUsingShoot(spit, (ServerLevel) world, ItemStack.EMPTY, dx, dy + yo, dz, 1.5F, 5.0F);
            }
        });
    }
}
