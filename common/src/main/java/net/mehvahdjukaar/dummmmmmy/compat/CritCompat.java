package net.mehvahdjukaar.dummmmmmy.compat;

import net.critical_strike.api.CriticalDamageSource;
import net.minecraft.world.damagesource.DamageSource;

public class CritCompat {

    public static float getCritMultiplier(DamageSource damageSource) {
        return ((CriticalDamageSource) damageSource).rng_getCriticalDamageMultiplier();
    }
}
