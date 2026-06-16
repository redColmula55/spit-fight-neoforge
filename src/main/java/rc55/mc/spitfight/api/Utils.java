package rc55.mc.spitfight.api;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import rc55.mc.spitfight.SpitFight;

public class Utils {
    public static class Id {
        public static Identifier of(String modId, String id) {
            return Identifier.tryBuild(modId, id);
        }

        public static Identifier of(String id) {
            return Identifier.parse(id);
        }

        public static Identifier mc(String id) {
            return Identifier.withDefaultNamespace(id);
        }

        public static Identifier mod(String id) {
            return of(SpitFight.MODID, id);
        }

        public static Identifier texture(String id) {
            return mod(id).withPrefix("textures/").withSuffix(".png");
        }
    }

    public static class Translate {
        public static Component of(String key, Object... format) {
            return Component.translatable(key, format);
        }

        public static Component plain(String text) {
            return Component.literal(text);
        }

        public static String key(String prefix, String modId, String... suffix) {
            return String.join(".", prefix, modId, String.join(".", suffix));
        }

        public static String modKey(String prefix, String... suffix) {
            return key(prefix, SpitFight.MODID, suffix);
        }
    }
}
