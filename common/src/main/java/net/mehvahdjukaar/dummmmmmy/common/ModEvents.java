package net.mehvahdjukaar.dummmmmmy.common;

import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.mehvahdjukaar.dummmmmmy.compat.CritCompat;
import net.mehvahdjukaar.dummmmmmy.configs.CommonConfigs;
import net.mehvahdjukaar.dummmmmmy.network.ClientBoundDamageNumberMessage;
import net.mehvahdjukaar.dummmmmmy.network.ModMessages;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.jetbrains.annotations.Nullable;

public class ModEvents {

    @Nullable
    public static CritRecord getCrit(Entity victim, DamageSource source) {
        if (Dummmmmmy.CRITICAL_STRIKE) {
            float critMultiplier = CritCompat.getCritMultiplier(source);
            if (critMultiplier > 0) return new CritRecord(victim, critMultiplier);
        }
        CritRecord meleeCrit = ((MeleeCritSource) source).dummy$getMeleeCrit();
        if (meleeCrit != null && meleeCrit.victim() == victim) {
            return meleeCrit;
        }
        return null;
    }

    public static boolean canBeScaredByScarecrow(Entity entity) {
        if (!CommonConfigs.SCARECROW.get()) return false;
        String name = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        return (entity instanceof Animal || CommonConfigs.WHITELIST.get().contains(name))
                && !CommonConfigs.BLACKLIST.get().contains(name);
    }

    public static boolean isScarecrowInRange(Entity entity, Level world) {
        return !world.getEntities(Dummmmmmy.TARGET_DUMMY.get(), entity.getBoundingBox().inflate(10),
                TargetDummyEntity::canScare).isEmpty();
    }

    //prevents them from spawning
    public static boolean onCheckSpawn(Mob entity, LevelAccessor level) {
        if (level instanceof Level l) {
            if (canBeScaredByScarecrow(entity)) {
                return isScarecrowInRange(entity, l);
            }
        }
        return false;
    }

    //add goal
    public static void onEntityJoinWorld(Entity entity) {
        if (entity.level().isClientSide()) return;
        if (entity instanceof PathfinderMob mob && canBeScaredByScarecrow(entity)) {
            mob.goalSelector.addGoal(0, new AvoidEntityGoal<>(mob, TargetDummyEntity.class,
                    CommonConfigs.RADIUS.get(), 1.0D, 1.3D, d -> ((TargetDummyEntity) d).canScare()));
        }
        if (CommonConfigs.DECOY.get() && entity instanceof Monster m) {
            m.goalSelector.addGoal(6, new NearestAttackableTargetGoal<>(m, TargetDummyEntity.class,
                    20, true, true, (d, l) -> ((TargetDummyEntity) d).canAttract()));
        }
    }

    public static void onEntityDamage(LivingEntity target, float amount, DamageSource source) {
        //this should be client sided buuut its only fired on server
        if (!target.level().isClientSide() && !target.is(Dummmmmmy.TARGET_DUMMY.get()) && amount != 0) {
            var message = new ClientBoundDamageNumberMessage(target.getId(), amount, source, getCrit(target, source), target.level());
            switch (CommonConfigs.DAMAGE_NUMBERS_MODE.get()) {
                case ALL_ENTITIES -> {
                    ModMessages.sendToTracking(target, message);
                }
                case ALL_PLAYERS -> {
                    if (source.getEntity() instanceof ServerPlayer) {
                        ModMessages.sendToTracking(target, message);
                    }
                }
                case LOCAL_PLAYER -> {
                    if (source.getEntity() instanceof ServerPlayer attackingPlayer) {
                        ModMessages.sendToPlayer(attackingPlayer, message);
                    }
                }
                case NONE -> {
                    // Nothing to do :)
                }
            }
        }
    }

    public static void onEntityHeal(LivingEntity entity, float amount) {
        if (!entity.level().isClientSide() && !entity.is(Dummmmmmy.TARGET_DUMMY.get()) && amount != 0) {
            var message = new ClientBoundDamageNumberMessage(entity.getId(), -amount, null, null, entity.level());
            switch (CommonConfigs.HEALING_NUMBERS_MODE.get()) {
                case ALL_ENTITIES -> {
                    ModMessages.sendToTracking(entity, message);
                }
                case ALL_PLAYERS -> {
                    if (entity instanceof ServerPlayer) {
                        ModMessages.sendToTracking(entity, message);
                    }
                }
                case LOCAL_PLAYER -> {
                    if (entity instanceof ServerPlayer player) {
                        ModMessages.sendToPlayer(player, message);
                    }
                }
                case NONE -> {
                    // Nothing to do :)
                }
            }
        }
    }
}
