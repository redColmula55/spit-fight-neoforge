package rc55.mc.spitfight;

import net.neoforged.neoforge.common.ModConfigSpec;

public class SpitFightConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue PLAYER_SPIT_CAPACITY = BUILDER
            .comment("How much spit can player hold")
            .defineInRange("playerSpitCapacity", 100, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_SPIT_NATURAL_REGEN_SPEED = BUILDER
            .comment("How much spit a player regenerates per second while idle, Set to 0 to disable spit natural regeneration")
            .defineInRange("playerSpitNaturalRegenerationSpeed", 1, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_MAX_CHARGING_TICKS = BUILDER
            .comment("How long(in ticks) can player charge without getting suffocate damage")
            .defineInRange("playerMaxChargingTicks", 100, 20, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PLAYER_SPIT_MIN_COUNT = BUILDER
            .comment("How much spit will at least be consumed when a player spit once")
            .defineInRange("playerMinSpitCount", 10, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue DRINK_REGEN_SPIT_COUNT = BUILDER
            .comment("How much spit can player regenerate from drinking")
            .defineInRange("drinkRegenerationSpitCount", 20, 0, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();
}
