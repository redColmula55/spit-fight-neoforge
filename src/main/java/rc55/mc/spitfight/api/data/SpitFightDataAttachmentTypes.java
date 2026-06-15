package rc55.mc.spitfight.api.data;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import rc55.mc.spitfight.SpitFight;

import java.util.function.Supplier;

public class SpitFightDataAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> FORGE_REGISTRY = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SpitFight.MODID);

    public static final Supplier<AttachmentType<PlayerSpitData>> PLAYER_SPIT_DATA = register("player_spit_data", () ->
            AttachmentType.serializable(PlayerSpitData::new)
                    .sync(PlayerSpitData.SyncHandler.INSTANCE)
                    .build()
    );

    private static <T> Supplier<AttachmentType<T>> register(String id, Supplier<AttachmentType<T>> attachment) {
        return FORGE_REGISTRY.register(id, attachment);
    }

    public static void init(IEventBus eventBus) {
        FORGE_REGISTRY.register(eventBus);
    }
}
