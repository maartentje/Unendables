package be.maarten.unendables;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class FireResistanceModuleEffects {
    private FireResistanceModuleEffects() {}

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().is(DamageTypeTags.IS_FIRE)
                && !event.getSource().is(DamageTypes.LAVA)
                && ActiveModules.collect(player).contains(Unendables.FIRE_RESISTANCE_MODULE.get())) {
            event.setCanceled(true);
        }
    }
}
