package be.maarten.unendables.client;

import be.maarten.unendables.AvailabilityConfig;
import be.maarten.unendables.EnergyConfig;
import be.maarten.unendables.ItemConfig;
import be.maarten.unendables.ModuleItem;
import be.maarten.unendables.ModuleControllerActionPayload;
import be.maarten.unendables.ModuleOverviewPayload;
import be.maarten.unendables.TrackingPayload;
import com.google.common.reflect.TypeToken;
import be.maarten.unendables.Unendables;
import java.util.Locale;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.ModConfigs;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec.ValueSpec;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.GatherEffectScreenTooltipsEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import java.util.Set;

@Mod(value = Unendables.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Unendables.MODID, value = Dist.CLIENT)
public class UnendablesClient {
    private static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(Unendables.MODID, "unendables"));
    private static final KeyMapping OPEN_CONTROLLER = new KeyMapping("key.unendables.open_controller", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, KEY_CATEGORY);
    private static final KeyMapping TOGGLE_CONTROLLERS = new KeyMapping("key.unendables.toggle_controller", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, KEY_CATEGORY);
    private static List<Identifier> activeModules = List.of();
    private static int totemCooldownTicks = -1;
    private static Set<Integer> trackingEnemies = Set.of();
    private static Set<Integer> trackingTargets = Set.of();
    public UnendablesClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (minecraft, parent) ->
                new MainConfigScreen(container, parent));
        modEventBus.addListener(UnendablesClient::registerScreens);
        modEventBus.addListener(UnendablesClient::registerBlockEntityRenderers);
        modEventBus.addListener(UnendablesClient::registerKeys);
        modEventBus.addListener(UnendablesClient::registerPayloads);
        modEventBus.addListener(UnendablesClient::registerClientExtensions);
        modEventBus.addListener(UnendablesClient::registerTrackingRenderState);
        modEventBus.addListener(UnendablesClient::registerTotemModelProperty);
    }

    private static void registerKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        event.register(OPEN_CONTROLLER);
        event.register(TOGGLE_CONTROLLERS);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && totemCooldownTicks > 0) totemCooldownTicks--;
        while (OPEN_CONTROLLER.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) ClientPacketDistributor.sendToServer(new ModuleControllerActionPayload(false));
        }
        while (TOGGLE_CONTROLLERS.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) ClientPacketDistributor.sendToServer(new ModuleControllerActionPayload(true));
        }
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override public boolean isVisibleInGui(MobEffectInstance effect) { return false; }
        }, Unendables.UNENDING_EFFECTS.get());
    }

    private static void registerPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(ModuleOverviewPayload.TYPE, (payload, context) -> activeModules = List.copyOf(payload.modules()));
        event.register(be.maarten.unendables.TotemCooldownPayload.TYPE, (payload, context) -> totemCooldownTicks = Math.max(0, payload.ticks()));
        event.register(TrackingPayload.TYPE, (payload, context) -> {
            trackingEnemies = Set.copyOf(payload.enemies());
            trackingTargets = Set.copyOf(payload.targets());
        });
    }


    private static void registerTotemModelProperty(net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent event) {
        event.register(Identifier.fromNamespaceAndPath(Unendables.MODID, "totem_cooldown"), TotemCooldownProperty.CODEC);
    }

    public record TotemCooldownProperty() implements net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty {
        public static final com.mojang.serialization.MapCodec<TotemCooldownProperty> CODEC = com.mojang.serialization.MapCodec.unit(new TotemCooldownProperty());
        @Override public boolean get(net.minecraft.world.item.ItemStack stack, net.minecraft.client.multiplayer.ClientLevel level,
                net.minecraft.world.entity.LivingEntity owner, int seed, net.minecraft.world.item.ItemDisplayContext context) {
            return level != null && Minecraft.getInstance().player != null && totemCooldownTicks > 0;
        }
        @Override public com.mojang.serialization.MapCodec<TotemCooldownProperty> type() { return CODEC; }
    }

    @SubscribeEvent
    public static void onInstantMiningSpeed(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed event) {
        if (event.getEntity() == Minecraft.getInstance().player
                && activeModules.contains(Identifier.fromNamespaceAndPath(Unendables.MODID, "instant_mining_module"))) {
            be.maarten.unendables.InstantMiningModuleEffects.applySpeed(event);
        }
    }

    private static void registerTrackingRenderState(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<EntityRenderer<Entity, EntityRenderState>>() {}, (entity, state) -> {
            if (trackingTargets.contains(entity.getId())) state.outlineColor = 0xffffff00;
            else if (trackingEnemies.contains(entity.getId())) state.outlineColor = 0xffff3333;
        });
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        activeModules = List.of();
        totemCooldownTicks = -1;
        trackingEnemies = Set.of();
        trackingTargets = Set.of();
    }

    @SubscribeEvent
    public static void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        activeModules = List.of();
        trackingEnemies = Set.of();
        trackingTargets = Set.of();
    }

    @SubscribeEvent
    public static void onEffectTooltip(GatherEffectScreenTooltipsEvent event) {
        if (event.getEffectInstance().getEffect().value() != Unendables.UNENDING_EFFECTS.get()) return;
        var tooltip = event.getTooltip();
        tooltip.clear();
        tooltip.add(Component.translatable("effect.unendables.unending_effects").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.unendables.active_modules", activeModules.size()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.empty());
        for (Identifier id : activeModules) {
            if (BuiltInRegistries.ITEM.getValue(id) instanceof ModuleItem module) tooltip.add(module.effectTitle());
        }
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Unendables.STABILIZED_REPLICATOR_MENU.get(), BlockGeneratorScreen::new);
        event.register(Unendables.PERFECTED_REPLICATOR_MENU.get(), BlockGeneratorScreen::new);
        event.register(Unendables.PERFECTED_FLUID_REPLICATOR_MENU.get(), PerfectedFluidReplicatorScreen::new);
        event.register(Unendables.MODULE_CONTROLLER_MENU.get(), ModuleControllerScreen::new);
    }

    private static void registerBlockEntityRenderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Unendables.STABILIZED_REPLICATOR_ENTITY.get(), ReplicatorRenderer::new);
        event.registerBlockEntityRenderer(Unendables.PERFECTED_FLUID_REPLICATOR_ENTITY.get(), FluidReplicatorRenderer::new);
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().getItem() instanceof ModuleItem module)
            module.addModuleTooltip(event.getItemStack(), event.getToolTip());
        if (event.getItemStack().is(Unendables.TOTEM_MODULE.get())) {
            int seconds = totemCooldownTicks < 0 || event.getEntity() == null
                    ? be.maarten.unendables.ItemConfig.totemCooldown() : (totemCooldownTicks + 19) / 20;
            Component value = seconds == 0 ? Component.translatable("tooltip.unendables.totem.ready").withStyle(ChatFormatting.GREEN)
                    : Component.translatable(seconds >= 60 ? "tooltip.unendables.totem.minutes_seconds" : "tooltip.unendables.totem.seconds",
                            seconds >= 60 ? seconds / 60 : seconds, seconds % 60).withStyle(ChatFormatting.GOLD);
            event.getToolTip().add(Component.translatable("tooltip.unendables.totem.cooldown", value).withStyle(ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(Unendables.MODULE_CONTROLLER.get()))
            ModuleControllerTooltip.add(event.getItemStack(), event.getToolTip(), Minecraft.getInstance().hasShiftDown());
        if (event.getItemStack().is(Unendables.UNENDING_IRON_MULTITOOL.get())
                || event.getItemStack().is(Unendables.UNENDING_DIAMOND_MULTITOOL.get())
                || event.getItemStack().is(Unendables.UNENDING_NETHERITE_MULTITOOL.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.infinite_durability").withStyle(ChatFormatting.AQUA));
            if (Minecraft.getInstance().hasShiftDown()) {
                event.getToolTip().add(Component.translatable("tooltip.unendables.multitool.strip").withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("tooltip.unendables.multitool.path").withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("tooltip.unendables.multitool.till").withStyle(ChatFormatting.GRAY));
                event.getToolTip().add(Component.translatable("tooltip.unendables.multitool.other").withStyle(ChatFormatting.GRAY));
            } else {
                event.getToolTip().add(Component.translatable("tooltip.unendables.more", Component.translatable("tooltip.unendables.shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.GRAY));
            }
        }
        if (!AvailabilityConfig.isEnabled(event.getItemStack().getItem())) {
            event.getToolTip().add(Component.translatable("unendables.disabled"));
        }
        if (event.getItemStack().is(Unendables.UNENDING_TORCH.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_torches").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_WATER_BUCKET.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_water").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_LAVA_BUCKET.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_lava").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_BONE_MEAL.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_bone_meal").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_ENDER_PEARL.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_ender_pearl").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_EXPERIENCE_BOTTLE.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_experience_bottle").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.UNENDING_BREAD.get()) || event.getItemStack().is(Unendables.UNENDING_GOLDEN_CARROT.get())
                || event.getItemStack().is(Unendables.UNENDING_STEAK.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_food").withStyle(ChatFormatting.AQUA));
        }
        if (event.getItemStack().is(Unendables.PROXIMITY_ENERGY_CELL_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.infinite_energy").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.unendables.energy_output", EnergyConfig.output()).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("tooltip.unendables.energy_range", EnergyConfig.range()).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("tooltip.unendables.proximity_interference").withStyle(ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(Unendables.UNSTABLE_ENERGY_CELL_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.infinite_energy").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.unendables.unstable_output", EnergyConfig.unstableMin(), EnergyConfig.unstableMax()).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("tooltip.unendables.unstable_heat").withStyle(ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(Unendables.STABILIZED_ENERGY_CELL_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.infinite_energy").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.unendables.unstable_output", EnergyConfig.stabilizedMin(), EnergyConfig.stabilizedMax()).withStyle(ChatFormatting.GRAY));
            event.getToolTip().add(Component.translatable("tooltip.unendables.unstable_heat").withStyle(ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(Unendables.PERFECTED_ENERGY_CELL_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.infinite_energy").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.unendables.energy_output", EnergyConfig.perfectedOutput()).withStyle(ChatFormatting.GRAY));
        }
        boolean perfectedReplicator = event.getItemStack().is(Unendables.PERFECTED_REPLICATOR_ITEM.get());
        if (perfectedReplicator || event.getItemStack().is(Unendables.STABILIZED_REPLICATOR_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_resources").withStyle(ChatFormatting.AQUA));
            double rate = 20.0 * EnergyConfig.replicatorItems(perfectedReplicator) / EnergyConfig.replicatorInterval(perfectedReplicator);
            event.getToolTip().add(Component.translatable("tooltip.unendables.replicator_rate", java.math.BigDecimal.valueOf(rate).stripTrailingZeros().toPlainString()).withStyle(ChatFormatting.GRAY));
            if (Minecraft.getInstance().hasShiftDown()) ReplicatorTooltip.addAcceptedTags(event.getToolTip(), perfectedReplicator);
            else event.getToolTip().add(Component.translatable("tooltip.unendables.more", Component.translatable("tooltip.unendables.shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.GRAY));
        }
        if (event.getItemStack().is(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM.get())) {
            event.getToolTip().add(Component.translatable("tooltip.unendables.unending_fluids").withStyle(ChatFormatting.AQUA));
            event.getToolTip().add(Component.translatable("tooltip.unendables.fluid_replicator_rate", java.text.NumberFormat.getIntegerInstance(java.util.Locale.ROOT).format(EnergyConfig.fluidReplicatorOutput())).withStyle(ChatFormatting.GRAY));
            if (Minecraft.getInstance().hasShiftDown()) ReplicatorTooltip.addAcceptedFluidTag(event.getToolTip());
            else event.getToolTip().add(Component.translatable("tooltip.unendables.more", Component.translatable("tooltip.unendables.shift").withStyle(ChatFormatting.YELLOW)).withStyle(ChatFormatting.GRAY));
        }
    }

    private static class MainConfigScreen extends OptionsSubScreen {
        MainConfigScreen(ModContainer container, Screen parent) { super(parent, Minecraft.getInstance().options, Component.translatable("unendables.configuration.title")); }

        @Override protected void addOptions() {
            ModConfig availability = findConfig(AvailabilityConfig.SPEC);
            ModConfig energy = findConfig(EnergyConfig.SPEC);
            ModConfig items = findConfig(ItemConfig.SPEC);
            addCategory("unendables.configuration.availability", availability, true, false);
            addCategory("unendables.configuration.items", items, false, false);
            addCategory("unendables.configuration.blocks", energy, false, true);
        }

        private ModConfig findConfig(net.neoforged.neoforge.common.ModConfigSpec spec) {
            return ModConfigs.getConfigSet(ModConfig.Type.SERVER).stream().filter(config -> config.getSpec() == spec).findFirst().orElse(null);
        }

        private void addCategory(String key, ModConfig config, boolean availability, boolean blocks) {
            Component title = Component.translatable(key);
            Button button = Button.builder(title, ignored -> minecraft.setScreen(availability
                    ? new AvailabilityScreen(this, ModConfig.Type.SERVER, config, title)
                    : new ContentCategoryScreen(this, config, title, blocks))).width(ConfigurationScreen.BIG_BUTTON_WIDTH).build();
            button.active = config != null && ((net.neoforged.neoforge.common.ModConfigSpec) config.getSpec()).isLoaded()
                    && !(minecraft.getCurrentServer() != null && !minecraft.isSingleplayer())
                    && !(minecraft.hasSingleplayerServer() && minecraft.getSingleplayerServer().isPublished());
            list.addSmall(button, null);
        }
    }

    private static class ContentCategoryScreen extends ConfigurationScreen.ConfigurationSectionScreen {
        private final ModConfig config;
        private final boolean blocks;

        ContentCategoryScreen(Screen parent, ModConfig config, Component title, boolean blocks) {
            super(parent, ModConfig.Type.SERVER, config, title, (context, key, original) -> null);
            this.config = config;
            this.blocks = blocks;
        }

        @Override protected Collection<? extends Element> createSyntheticValues() {
            if (!blocks) return List.of(page("item.unendables.unending_bone_meal", "unendingBoneMeal"),
                    page("item.unendables.swiftness_module", "swiftnessModule"),
                    page("item.unendables.resistance_module", "resistanceModule"),
                    page("item.unendables.totem_module", "totemModule"),
                    page("item.unendables.jetpack_module", "jetpackModule"),
                    page("item.unendables.jumping_module", "jumpingModule"),
                    page("item.unendables.magnetism_module", "magnetismModule"),
                    page("item.unendables.tracking_module", "trackingModule"),
                    page("item.unendables.step_assist_module", "stepAssistModule"),
                    page("item.unendables.reach_module", "reachModule"),
                    page("item.unendables.charging_module", "chargingModule"));
            return List.of(page("block.unendables.proximity_energy_cell", "proximityEnergyCell"),
                    page("block.unendables.unstable_energy_cell", "unstable"),
                    page("block.unendables.stabilized_energy_cell", "stabilized"),
                    page("block.unendables.perfected_energy_cell", "perfectedEnergy"),
                    page("block.unendables.stabilized_replicator", "replicator"),
                    page("block.unendables.perfected_replicator", "perfectedReplicator"),
                    page("block.unendables.perfected_fluid_replicator", "perfectedFluidReplicator"));
        }

        private Element page(String titleKey, String prefix) {
            Component title = Component.translatable(titleKey);
            return new Element(null, null, Button.builder(title, button -> minecraft.setScreen(
                    new ContentSettingsScreen(this, config, title, prefix))).width(200).build(), false);
        }
    }

    private static class ContentSettingsScreen extends ConfigurationScreen.ConfigurationSectionScreen {
        ContentSettingsScreen(Screen parent, ModConfig config, Component title, String prefix) {
            super(parent, ModConfig.Type.SERVER, config, title, (context, key, original) -> key.startsWith(prefix) ? original : null);
        }

        // The standard reset button acts on the whole config, including filtered-out values.
        @Override protected void createResetButton() {}
    }

    private static class AvailabilityScreen extends ConfigurationScreen.ConfigurationSectionScreen {
        private String search = "";

        AvailabilityScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title) {
            super(parent, type, config, title);
        }

        @Override
        protected void addTitle() {
            layout.setHeaderHeight(82);
            LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(3));
            header.addChild(new StringWidget(title, font));
            Button tab = header.addChild(Button.builder(Component.translatable("unendables.configuration.availability"), button -> {}).width(200).build());
            tab.active = false;
            EditBox box = header.addChild(new EditBox(font, 200, 20, Component.translatable("unendables.configuration.search")));
            box.setHint(Component.translatable("unendables.configuration.search"));
            box.setValue(search);
            box.setResponder(value -> {
                search = value.toLowerCase(Locale.ROOT);
                rebuild();
            });
        }

        @Override
        protected Element createBooleanValue(String key, ValueSpec spec, Supplier<Boolean> source, Consumer<Boolean> target) {
            if (!getTranslationComponent(key).getString().toLowerCase(Locale.ROOT).contains(search)) {
                return null;
            }
            return super.createBooleanValue(key, spec, source, target);
        }
    }
}
