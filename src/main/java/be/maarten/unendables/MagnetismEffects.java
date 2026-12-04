package be.maarten.unendables;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@EventBusSubscriber(modid = Unendables.MODID)
public final class MagnetismEffects {
    private static final int SCAN_INTERVAL = 5;
    private static final double SPEED = 0.65;

    private MagnetismEffects() {}

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % SCAN_INTERVAL != 0
                || !AvailabilityConfig.isEnabled(Unendables.MAGNETISM_MODULE)) return;
        boolean items = ItemConfig.magnetismItems();
        boolean experience = ItemConfig.magnetismExperience();
        if (!items && !experience) return;
        int radius = ItemConfig.magnetismRadius();
        double radiusSquared = (double) radius * radius;
        Map<Entity, ServerPlayer> targets = new IdentityHashMap<>();
        for (ServerPlayer player : level.players()) {
            if (!player.isAlive() || player.isSpectator() || !ActiveModules.collect(player).contains(Unendables.MAGNETISM_MODULE.get())) continue;
            var area = player.getBoundingBox().inflate(radius);
            if (items) for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
                if (!entity.isAlive() || player.distanceToSqr(entity) > radiusSquared || entity.hasPickUpDelay()
                        || entity.getTarget() != null && !entity.getTarget().equals(player.getUUID())
                        || !canAccept(player.getInventory(), entity.getItem())) continue;
                selectNearest(targets, entity, player, radiusSquared);
            }
            if (experience) for (ExperienceOrb entity : level.getEntitiesOfClass(ExperienceOrb.class, area)) {
                if (entity.isAlive()) selectNearest(targets, entity, player, radiusSquared);
            }
        }
        targets.forEach((entity, player) -> {
            Vec3 delta = player.position().add(0, 0.5, 0).subtract(entity.position());
            if (delta.lengthSqr() > 0.01) {
                entity.setDeltaMovement(delta.normalize().scale(SPEED));
                entity.hurtMarked = true;
            }
        });
    }

    private static void selectNearest(Map<Entity, ServerPlayer> targets, Entity entity, ServerPlayer player, double radiusSquared) {
        double distance = player.distanceToSqr(entity);
        if (distance > radiusSquared) return;
        ServerPlayer previous = targets.get(entity);
        if (previous == null || distance < previous.distanceToSqr(entity)
                || distance == previous.distanceToSqr(entity) && player.getId() < previous.getId()) targets.put(entity, player);
    }

    private static boolean canAccept(Inventory inventory, ItemStack stack) {
        return !stack.isEmpty() && (inventory.getFreeSlot() >= 0 || !stack.isDamaged() && inventory.getSlotWithRemainingSpace(stack) >= 0);
    }
}
