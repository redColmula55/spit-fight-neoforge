package rc55.mc.spitfight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jspecify.annotations.Nullable;
import rc55.mc.spitfight.api.Utils;

public class SpitFightConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue PLAYER_SPIT_CAPACITY = BUILDER
            .comment("How much spit can player hold")
            .translation(Utils.Translate.modKey("config", "playerSpitCapacity"))
            .defineInRange("playerSpitCapacity", 100, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_SPIT_NATURAL_REGEN_SPEED = BUILDER
            .comment("How much spit a player regenerates per second while idle, Set to 0 to disable spit natural regeneration")
            .translation(Utils.Translate.modKey("config", "playerSpitNaturalRegenerationSpeed"))
            .defineInRange("playerSpitNaturalRegenerationSpeed", 1, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_MAX_CHARGING_TICKS = BUILDER
            .comment("How long(in ticks) can player charge without getting suffocate damage")
            .translation(Utils.Translate.modKey("config", "playerMaxChargeTicks"))
            .defineInRange("playerMaxChargingTicks", 100, 20, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_SPIT_MIN_COUNT = BUILDER
            .comment("How much spit will at least be consumed when a player spit once")
            .translation(Utils.Translate.modKey("config", "playerMinSpitCount"))
            .defineInRange("playerMinSpitCount", 10, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue DRINK_REGEN_SPIT_COUNT = BUILDER
            .comment("How much spit can player regenerate from drinking")
            .translation(Utils.Translate.modKey("config", "drinkRegenerationCount"))
            .defineInRange("drinkRegenerationSpitCount", 20, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue FRIENDLY_FIRE = BUILDER
            .comment("Whether entities in the same team can hurt each other")
            .translation(Utils.Translate.modKey("config", "friendlyFire"))
            .define("friendlyFire", false);

    public static final ModConfigSpec.BooleanValue PLAYER_FRIENDLY_FIRE = BUILDER
            .comment("Whether players can hurt each other through spit")
            .translation(Utils.Translate.modKey("config", "playerFriendlyFire"))
            .define("playerFriendlyFire", true);

    public static final ModConfigSpec.IntValue AVAIL_RANGE_START_X = BUILDER
            .comment("TEACON - Defines area this mod works in, trying to use this mod outside of this range will be ignord.")
            .push("availableRange.start")
            .translation(Utils.Translate.modKey("config", "availableRange", "x"))
            .defineInRange("x", -100, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AVAIL_RANGE_START_Z = BUILDER
            .translation(Utils.Translate.modKey("config", "availableRange", "z"))
            .defineInRange("z", -100, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AVAIL_RANGE_END_X = BUILDER
            .pop()
            .push("end")
            .translation(Utils.Translate.modKey("config", "availableRange", "x"))
            .defineInRange("x", 100, Integer.MIN_VALUE, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue AVAIL_RANGE_END_Z = BUILDER
            .translation(Utils.Translate.modKey("config", "availableRange", "z"))
            .defineInRange("z", 100, Integer.MIN_VALUE, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean isPosInAvailRange(double x, double z) {
        return x > AVAIL_RANGE_START_X.getAsInt()
                && x < AVAIL_RANGE_END_X.getAsInt()
                && z > AVAIL_RANGE_START_Z.getAsInt()
                && z < AVAIL_RANGE_END_Z.getAsInt();
    }

    public static boolean isPosInAvailRange(@Nullable BlockPos pos) {
        return pos != null && isPosInAvailRange(pos.getX(), pos.getZ());
    }

    public static boolean isPosInAvailRange(@Nullable Vec3 vec3d) {
        return vec3d != null && isPosInAvailRange(vec3d.x, vec3d.z);
    }

    public static boolean isEntityInAvailRange(@Nullable Entity entity) {
        return entity != null && isPosInAvailRange(entity.getX(), entity.getZ());
    }
}
