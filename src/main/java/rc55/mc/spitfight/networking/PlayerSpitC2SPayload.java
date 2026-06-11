package rc55.mc.spitfight.networking;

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
import rc55.mc.spitfight.api.Utils;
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

            final SpitEntity spit = new SpitEntity(world, player, strength);

            double dx = vec3.x - player.getX();
            double dy = vec3.y - spit.getY();
            double dz = vec3.z - player.getZ();
            double yo = Math.sqrt(dx * dx + dz * dz) * 0.2F;
            if (world instanceof ServerLevel) {
                Projectile.spawnProjectileUsingShoot(spit, (ServerLevel) world, ItemStack.EMPTY, dx, dy + yo, dz, 1.5F, 10.0F);
            }
        });
    }
}
