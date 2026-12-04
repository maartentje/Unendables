package be.maarten.unendables;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Unendables.MODID)
public final class TotemModuleEffects {
    private static final String COOLDOWN = "unendables_totem_cooldown_ticks";
    private TotemModuleEffects() {}

    private static int remaining(ServerPlayer player) { return Math.max(0, player.getPersistentData().getIntOr(COOLDOWN, 0)); }
    private static void sync(ServerPlayer player) { PacketDistributor.sendToPlayer(player, new TotemCooldownPayload(remaining(player))); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getHealth() > 0
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || remaining(player) > 0
                || !ActiveModules.collect(player).contains(Unendables.TOTEM_MODULE.get())) return;
        var totem = Items.TOTEM_OF_UNDYING.getDefaultInstance();
        var protection = totem.get(DataComponents.DEATH_PROTECTION);
        if (protection == null) return;
        event.setCanceled(true);
        player.setHealth(1.0F);
        protection.applyEffects(totem, player);
        player.level().broadcastEntityEvent(player, (byte) 35);
        player.getPersistentData().putInt(COOLDOWN, ItemConfig.totemCooldown() * 20);
        sync(player);
    }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            int ticks = remaining(player);
            if (ticks > 0) player.getPersistentData().putInt(COOLDOWN, ticks - 1);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        int ticks = event.getOriginal().getPersistentData().getIntOr(COOLDOWN, 0);
        event.getEntity().getPersistentData().putInt(COOLDOWN, Math.max(0, ticks));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
}
