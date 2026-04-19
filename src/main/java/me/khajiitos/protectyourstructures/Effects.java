package me.khajiitos.protectyourstructures;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Effects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, ProtectYourStructures.MOD_ID);

    // DeferredHolder implements Holder<MobEffect>, usable directly in hasEffect()
    public static final DeferredHolder<MobEffect, MobEffect> SACRED_PLACE_EFFECT =
            EFFECTS.register("sacred_place", () -> new SacredPlaceMobEffect(MobEffectCategory.NEUTRAL, 0x4a4217));

    public static void init(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }
}
