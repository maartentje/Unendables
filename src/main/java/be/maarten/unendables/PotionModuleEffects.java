package be.maarten.unendables;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.IntSupplier;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;

@EventBusSubscriber(modid = Unendables.MODID)
public final class PotionModuleEffects {
    private static final int CHECK_INTERVAL = 20;
    private static final int EFFECT_DURATION = 60;
    private static final int EFFECT_REFRESH = 25;
    // Night vision starts flashing below 200 ticks.
    private static final int NIGHT_VISION_DURATION = 280;
    private static final int NIGHT_VISION_REFRESH = 220;
    // Only effects inserted into an empty slot are safe to remove; another source relinquishes ownership.
    private static final Map<ServerPlayer, Map<Holder<MobEffect>, MobEffectInstance>> OWNED = new WeakHashMap<>();
    private static final Set<MobEffectInstance> APPLYING = Collections.newSetFromMap(new IdentityHashMap<>());

    private record EffectModule(DeferredItem<Item> item, Holder<MobEffect> effect, IntSupplier level, int duration, int refresh) {}

    private static final EffectModule[] MODULES = {
            new EffectModule(Unendables.NIGHT_VISION_MODULE, MobEffects.NIGHT_VISION, () -> 1, NIGHT_VISION_DURATION, NIGHT_VISION_REFRESH),
            new EffectModule(Unendables.WATER_BREATHING_MODULE, MobEffects.WATER_BREATHING, () -> 1, EFFECT_DURATION, EFFECT_REFRESH),
            new EffectModule(Unendables.LAVA_RESISTANCE_MODULE, MobEffects.FIRE_RESISTANCE, () -> 1, EFFECT_DURATION, EFFECT_REFRESH),
            new EffectModule(Unendables.SWIFTNESS_MODULE, MobEffects.SPEED, ItemConfig::swiftnessLevel, EFFECT_DURATION, EFFECT_REFRESH),
            new EffectModule(Unendables.RESISTANCE_MODULE, MobEffects.RESISTANCE, ItemConfig::resistanceLevel, EFFECT_DURATION, EFFECT_REFRESH),
            new EffectModule(Unendables.JUMPING_MODULE, MobEffects.JUMP_BOOST, ItemConfig::jumpingLevel, EFFECT_DURATION, EFFECT_REFRESH),
            new EffectModule(Unendables.SLOW_FALLING_MODULE, MobEffects.SLOW_FALLING, () -> 1, EFFECT_DURATION, EFFECT_REFRESH)
    };

    private PotionModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || Math.floorMod(player.tickCount + player.getId(), CHECK_INTERVAL) != 0) return;
        List<Item> active = ActiveModules.collect(player);
        ActiveModules.updateOverview(player, active);
        StatusProtectionModuleEffects.clearProtectedEffects(player, active);
        for (int i = 0; i < MODULES.length; i++) {
            EffectModule module = MODULES[i];
            if (!active.contains(module.item().get())) {
                Map<Holder<MobEffect>, MobEffectInstance> owned = OWNED.get(player);
                if (owned != null) {
                    MobEffectInstance instance = owned.remove(module.effect());
                    if (instance != null && player.getEffect(module.effect()) == instance) player.removeEffect(module.effect());
                    if (owned.isEmpty()) OWNED.remove(player);
                }
                continue;
            }
            int amplifier = module.level().getAsInt() - 1;
            MobEffectInstance current = player.getEffect(module.effect());
            if (current == null || current.getAmplifier() < amplifier
                    || (current.getAmplifier() == amplifier && current.endsWithin(module.refresh()))) {
                Map<Holder<MobEffect>, MobEffectInstance> owned = OWNED.get(player);
                boolean exclusivelyOwned = current != null && owned != null && owned.get(module.effect()) == current;
                // Vanilla merges visibility flags even when an existing effect is from another source.
                boolean preserveVisibility = current != null && !exclusivelyOwned;
                MobEffectInstance applied = new MobEffectInstance(module.effect(), module.duration(), amplifier,
                        preserveVisibility ? current.isAmbient() : true,
                        preserveVisibility && current.isVisible(), preserveVisibility && current.showIcon());
                APPLYING.add(applied);
                try {
                    if (player.addEffect(applied) && current == null && player.getEffect(module.effect()) == applied)
                        OWNED.computeIfAbsent(player, ignored -> new IdentityHashMap<>()).put(module.effect(), applied);
                } finally {
                    APPLYING.remove(applied);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || APPLYING.contains(event.getEffectInstance())) return;
        Map<Holder<MobEffect>, MobEffectInstance> owned = OWNED.get(player);
        if (owned != null) {
            owned.remove(event.getEffectInstance().getEffect());
            if (owned.isEmpty()) OWNED.remove(player);
        }
    }
}
