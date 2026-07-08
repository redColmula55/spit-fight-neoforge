package rc55.mc.spitfight.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import rc55.mc.spitfight.SpitFightConfig;
import rc55.mc.spitfight.networking.s2c.SpitToFaceS2CPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class SpitEntity extends LlamaSpit {
    private final List<MobEffectInstance> carriedEffects;
    private int strength;
    private double ownerHeadYaw = 0;

    public SpitEntity(EntityType<SpitEntity> type, Level world) {
        super(type, world);

        this.strength = 0;
        this.carriedEffects = new ArrayList<>();
    }

    public SpitEntity(Level world, LivingEntity owner, int strength) {
        this(SpitFightEntityTypes.SPIT.get(), world);

        this.strength = strength;

        this.setOwner(owner);
        this.ownerHeadYaw = owner.getYHeadRot();
        this.setYRot(owner.getYRot());
        this.setPos(
                owner.getX() - owner.getBbWidth() * 0.5 * Mth.sin(owner.yBodyRot * (float) (Math.PI / 180.0)),
                owner.getEyeY() - 0.1F,
                owner.getZ() + owner.getBbWidth() * 0.5 * Mth.cos(owner.yBodyRot * (float) (Math.PI / 180.0))
        );

        final List<MobEffectInstance> ownerEffects = List.copyOf(owner.getActiveEffects());
        owner.removeAllEffects();
        ownerEffects.forEach(instance -> {
            this.carriedEffects.add(effectWithDuration(instance, 100));
            owner.addEffect(effectWithDuration(instance, instance.getDuration() - 100));
        });
    }

    public static final String EFFECTS_KEY = "effects";
    public static final String STRENGTH_KEY = "strength";

    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(
            true, false, Optional.of(1.22F), BuiltInRegistries.BLOCK.get(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())
    );

    private static MobEffectInstance effectWithDuration(MobEffectInstance effect, int duration) {
        return new MobEffectInstance(effect.getEffect(), Math.max(1, duration), effect.getAmplifier(), effect.isAmbient(), effect.isVisible(), effect.showIcon());
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        final Entity target = hitResult.getEntity();

        attackTarget:
        {
            if (this.getOwner() instanceof LivingEntity owner) {
                //检查配置
                if (!SpitFightConfig.FRIENDLY_FIRE.getAsBoolean() && owner.getTeam() != null && target.getTeam() == owner.getTeam()) {
                    break attackTarget;
                } else if (!SpitFightConfig.PLAYER_FRIENDLY_FIRE.getAsBoolean() && owner instanceof Player && target instanceof Player) {
                    break attackTarget;
                }

                owner.setLastHurtMob(target);
                if (target instanceof LivingEntity living) {
                    this.carriedEffects.forEach(effect -> living.addEffect(effect, owner));

                    //站立人形实体
//                    if (living.getLocalBoundsForPose(living.getPose()).maxX > target.getBbHeight()) {
//                    }

                    //特殊效果
                    this.carriedEffects.stream().map(MobEffectInstance::getEffect).forEach(effect -> {
                        if (MobEffects.WIND_CHARGED.is(effect)) {
                            this.level().explode(
                                    owner,
                                    null,
                                    EXPLOSION_DAMAGE_CALCULATOR,
                                    target.getX(),
                                    target.getY(),
                                    target.getZ(),
                                    1f,
                                    false,
                                    Level.ExplosionInteraction.TRIGGER,
                                    ParticleTypes.GUST_EMITTER_SMALL,
                                    ParticleTypes.GUST_EMITTER_LARGE,
                                    WeightedList.of(),
                                    SoundEvents.WIND_CHARGE_BURST
                            );
                        } else if (MobEffects.WEAVING.is(effect)) {
                            this.level().setBlock(target.blockPosition(), Blocks.COBWEB.defaultBlockState(), Block.UPDATE_ALL);
                        } else if (MobEffects.OOZING.is(effect)) {
                            for (int i = 0; i < this.random.nextInt(4); i++) {
                                final var slime = EntityType.SLIME.create(this.level(), EntitySpawnReason.MOB_SUMMONED);
                                if (slime != null) {
                                    slime.setSize(1 << this.random.nextInt(3), true);
                                    slime.setPos(target.position());
                                    slime.setTarget(living);
                                    this.level().addFreshEntity(slime);
                                }
                            }
                        } else if (MobEffects.INFESTED.is(effect)) {
                            for (int i = 0; i < this.random.nextInt(4); i++) {
                                final var silverfish = EntityType.SILVERFISH.create(this.level(), EntitySpawnReason.MOB_SUMMONED);
                                if (silverfish != null) {
                                    silverfish.setPos(target.position());
                                    silverfish.setTarget(living);
                                    this.level().addFreshEntity(silverfish);
                                }
                            }
                        }
                    });
                    target.hurt(
                            this.damageSources().mobProjectile(this, owner),
                            Mth.clamp(this.strength * 0.1f * (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE), 1f, 15f)
                    );
                }
            }

            //头部高度
            if (Math.abs(target.getEyePosition().y - this.getY() + this.getBbHeight() / 2) <= target.getBbHeight() * 0.1) {
                //头部角度
                boolean bl;
                int i = (int) Math.abs(this.ownerHeadYaw + target.getYHeadRot());
                if (i > this.ownerHeadYaw || i > target.getYHeadRot()) {
                    bl = Math.abs(this.ownerHeadYaw - target.getYHeadRot()) > 140;
                } else {
                    bl = i > 140;
                }
                //命中脸
                if (bl && target instanceof ServerPlayer player) {
                    PacketDistributor.sendToPlayer(player, new SpitToFaceS2CPayload(this.strength));
                }
            }
        }


        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store(EFFECTS_KEY, MobEffectInstance.CODEC.listOf(), this.carriedEffects);
        output.putInt(STRENGTH_KEY, this.strength);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.carriedEffects.clear();
        this.carriedEffects.addAll(input.read(EFFECTS_KEY, MobEffectInstance.CODEC.listOf()).orElseGet(List::of));
        this.strength = input.getIntOr(STRENGTH_KEY, 0);
    }

    @Override
    public void tick() {
        super.tick();

        if (!SpitFightConfig.isEntityInAvailRange(this)) {
            this.discard();
        }
    }
}
