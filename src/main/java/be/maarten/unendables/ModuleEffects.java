package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class ModuleEffects {
    private static final int CHECK_INTERVAL = 10;

    private ModuleEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || Math.floorMod(player.tickCount + player.getId(), CHECK_INTERVAL) != 0) return;
        var food = player.getFoodData();
        if (!food.needsFood() && food.getSaturationLevel() >= FoodConstants.MAX_SATURATION) return;

        if (ActiveModules.collect(player).contains(Unendables.SATURATING_MODULE.get())) {
            food.setFoodLevel(FoodConstants.MAX_FOOD);
            food.setSaturation(FoodConstants.MAX_SATURATION);
        }
    }

    @SubscribeEvent
    public static void onStartUsingItem(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getDuration() <= 0
                || !event.getItem().has(DataComponents.FOOD) || !event.getItem().has(DataComponents.CONSUMABLE)
                || !AvailabilityConfig.isEnabled(Unendables.FEEDING_MODULE)) return;
        if (ActiveModules.collect(player).contains(Unendables.FEEDING_MODULE.get())) event.setDuration(1);
    }
}
