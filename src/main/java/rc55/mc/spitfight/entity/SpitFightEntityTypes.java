package rc55.mc.spitfight.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import rc55.mc.spitfight.SpitFight;

public class SpitFightEntityTypes {
    public static final DeferredRegister.Entities FORGE_REGISTRY = DeferredRegister.Entities.createEntities(SpitFight.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SpitEntity>> SPIT = register("spit",
            EntityType.Builder.<SpitEntity>of(SpitEntity::new, MobCategory.MISC)
                    .sized(0.3f, 0.3f)
                    .fireImmune()
    );

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return FORGE_REGISTRY.register(name, id -> builder.build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    }

    public static void init(IEventBus eventBus) {
        FORGE_REGISTRY.register(eventBus);
    }
}
