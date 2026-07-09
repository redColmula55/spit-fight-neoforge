package rc55.mc.spitfight.api.data;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;
import rc55.mc.spitfight.SpitFightConfig;

/**
 * 玩家口水数据
 * 服务器端负责处理计算，客户端仅负责获取口水数量供hud显示
 */
public class PlayerSpitData implements ValueIOSerializable {
    private final Player player;
    private final boolean isClient;

    public PlayerSpitData(IAttachmentHolder holder) {
        if (holder instanceof Player) {
            this.player = (Player) holder;
            this.isClient = player.level().isClientSide();
        } else {
            throw new IllegalArgumentException("Trying to create player spit data for object that is not a player!");
        }
    }

    public static PlayerSpitData get(Player player) {
        return player.getData(SpitFightDataAttachmentTypes.PLAYER_SPIT_DATA);
    }

    public static PlayerSpitData get(IAttachmentHolder holder) {
        if (holder instanceof Player player) {
            return get(player);
        }
        throw new IllegalArgumentException("Trying to access player spit data for object that is not a player!");
    }

    /**
     * 仅客户端会更新并使用这些值
     * 服务端需直接查询配置
     */
    public static int clientStartX, clientStartZ, clientEndX, clientEndZ;

    /**
     * 仅限客户端进行判断
     * 服务端调用 {@link SpitFightConfig#isEntityInAvailRange(Entity)}
     */
    private static boolean isClientInRange(Player player) {
        return player.getX() > clientStartX && player.getX() < clientEndX && player.getZ() > clientStartZ && player.getZ() < clientEndZ;
    }

    private int spitCount = 100;
    private int chargeTick = -1;
    private boolean modified = false;

    public int getSpitCount() {
        return spitCount;
    }

    public boolean isClient() {
        return isClient;
    }

    public boolean isCharging() {
        return this.chargeTick != -1;
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putInt("spitCount", this.spitCount);
    }

    @Override
    public void deserialize(ValueInput input) {
        this.spitCount = input.getIntOr("spitCount", 100);
    }

    /**
     * 客户端/服务端同步数据
     */
    public PlayerSpitData onSyncToClient(ByteBuf buf) {
        this.spitCount = buf.readInt();
        return this;
    }

    /**
     * 计算口水强度
     * @param chargeTick 蓄力时长
     * @return 吐出的口水强度
     */
    public int getCountForSpit(int chargeTick) {
        int i = Math.min(Math.max(SpitFightConfig.PLAYER_SPIT_MIN_COUNT.getAsInt(), chargeTick), this.spitCount);
        this.spitCount -= i;
        this.markDirty();
        return i;
    }

    public void onCharging() {
        ++this.chargeTick;
    }

    public void onStartCharge() {
        this.chargeTick = 0;
    }

    public void onStopCharging() {
        this.chargeTick = -1;
    }

    public void consumeSpit(int count) {
        this.spitCount = Math.max(0, this.spitCount - count);
        this.markDirty();
    }

    public void regenerateSpit(int count) {
        this.spitCount = Math.min(SpitFightConfig.PLAYER_SPIT_CAPACITY.getAsInt(), this.spitCount + count);
        this.markDirty();
    }

    public boolean isNotFull() {
        return this.spitCount < SpitFightConfig.PLAYER_SPIT_CAPACITY.getAsInt();
    }

    /**
     * tick方法
     * 通过事件同玩家实体刻进行
     * 应仅在服务器端执行
     */
    public void tick() {
        if (this.isClient() || !this.isInRange()) return;
        if (this.isCharging()) {
            this.onCharging();
            if (this.chargeTick >= SpitFightConfig.PLAYER_MAX_CHARGING_TICKS.getAsInt()) {
                this.player.hurt(this.player.damageSources().inWall(), 1f);
            }
            this.markDirty();
        } else if (this.isNotFull()) {
            //每秒一次
            if (this.player.level().getGameTime() % 20 != 0) return;
            this.regenerateSpit(SpitFightConfig.PLAYER_SPIT_NATURAL_REGEN_SPEED.getAsInt());
            this.markDirty();
        }
        if (this.modified) {
            this.player.setData(SpitFightDataAttachmentTypes.PLAYER_SPIT_DATA, this);
            this.modified = false;
        }
    }

    public boolean isInRange() {
        if (this.isClient()) {
            return isClientInRange(this.player);
        } else {
            return SpitFightConfig.isEntityInAvailRange(this.player);
        }
    }

    public void markDirty() {
        this.modified = true;
    }

    public enum SyncHandler implements AttachmentSyncHandler<PlayerSpitData> {
        INSTANCE;

        @Override
        public void write(RegistryFriendlyByteBuf buf, PlayerSpitData attachment, boolean initialSync) {
            buf.writeInt(attachment.getSpitCount());
        }

        @Override
        public @Nullable PlayerSpitData read(IAttachmentHolder holder, RegistryFriendlyByteBuf buf, @Nullable PlayerSpitData previousValue) {
            if (holder instanceof Player) {
                return holder.getData(SpitFightDataAttachmentTypes.PLAYER_SPIT_DATA).onSyncToClient(buf);
            }
            return null;
        }
    }
}
