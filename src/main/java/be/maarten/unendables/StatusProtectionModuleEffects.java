package be.maarten.unendables;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class StatusProtectionModuleEffects {
    private StatusProtectionModuleEffects() {}

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Holder<MobEffect> effect = event.getEffectInstance().getEffect();
        if (!isAntidoteEffect(effect) && !isPurificationEffect(effect)) return;
        if (protects(effect, ActiveModules.collect(player))) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    static void clearProtectedEffects(ServerPlayer player, List<Item> active) {
        if (!active.contains(Unendables.ANTIDOTE_MODULE.get()) && !active.contains(Unendables.PURIFICATION_MODULE.get())) return;
        for (MobEffectInstance instance : List.copyOf(player.getActiveEffects())) {
            if (protects(instance.getEffect(), active)) player.removeEffect(instance.getEffect());
        }
    }

    private static boolean protects(Holder<MobEffect> effect, List<Item> active) {
        if (active.contains(Unendables.PURIFICATION_MODULE.get())) return isPurificationEffect(effect);
        return active.contains(Unendables.ANTIDOTE_MODULE.get()) && isAntidoteEffect(effect);
    }

    private static boolean isAntidoteEffect(Holder<MobEffect> effect) {
        return effect.equals(MobEffects.POISON) || effect.equals(MobEffects.HUNGER)
                || effect.equals(MobEffects.NAUSEA) || effect.equals(MobEffects.WEAKNESS);
    }

    private static boolean isPurificationEffect(Holder<MobEffect> effect) {
        MobEffect value = effect.value();
        return value.getCategory() == MobEffectCategory.HARMFUL && !value.isInstantenous()
                && !effect.equals(MobEffects.BAD_OMEN) && !effect.equals(MobEffects.RAID_OMEN)
                && !effect.equals(MobEffects.TRIAL_OMEN);
    }
}
