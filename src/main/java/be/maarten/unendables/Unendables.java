package be.maarten.unendables;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.food.Foods;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Unendables.MODID)
public class Unendables {
    public static final String MODID = "unendables";

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MODID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    public static final DeferredHolder<MobEffect, UnendingEffects> UNENDING_EFFECTS = EFFECTS.register("unending_effects", UnendingEffects::new);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> MODULE_INACTIVE = COMPONENTS.registerComponentType("module_inactive", builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.component.ItemContainerContents>> MODULE_STORAGE = COMPONENTS.registerComponentType("module_storage", builder -> builder.persistent(net.minecraft.world.item.component.ItemContainerContents.CODEC).networkSynchronized(net.minecraft.world.item.component.ItemContainerContents.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<net.minecraft.world.item.crafting.ShapelessRecipe>> BUCKET_RECIPE = RECIPE_SERIALIZERS.register("unending_bucket_crafting", () -> UnendingBucketRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<net.minecraft.world.item.crafting.ShapedRecipe>> WATER_BUCKET_RECIPE = RECIPE_SERIALIZERS.register("unending_water_bucket_crafting", () -> UnendingWaterBucketRecipe.SERIALIZER);
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<net.minecraft.world.item.crafting.ShapedRecipe>> LAVA_BUCKET_RECIPE = RECIPE_SERIALIZERS.register("unending_lava_bucket_crafting", () -> UnendingWaterBucketRecipe.LAVA_SERIALIZER);
    public static final DeferredHolder<MenuType<?>, MenuType<BlockGeneratorMenu>> STABILIZED_REPLICATOR_MENU = MENUS.register("stabilized_replicator", () -> IMenuTypeExtension.create((id, inventory, data) -> new BlockGeneratorMenu(id, inventory, false)));
    public static final DeferredHolder<MenuType<?>, MenuType<BlockGeneratorMenu>> PERFECTED_REPLICATOR_MENU = MENUS.register("perfected_replicator", () -> IMenuTypeExtension.create((id, inventory, data) -> new BlockGeneratorMenu(id, inventory, true)));
    public static final DeferredHolder<MenuType<?>, MenuType<PerfectedFluidReplicatorMenu>> PERFECTED_FLUID_REPLICATOR_MENU = MENUS.register("perfected_fluid_replicator", () -> IMenuTypeExtension.create((id, inventory, data) -> new PerfectedFluidReplicatorMenu(id, inventory, data.readBlockPos())));
    public static final DeferredHolder<MenuType<?>, MenuType<ModuleControllerMenu>> MODULE_CONTROLLER_MENU = MENUS.register("module_controller", () -> IMenuTypeExtension.create((id, inventory, data) -> {
        int slot = data.readVarInt();
        if (slot >= 0) return new ModuleControllerMenu(id, inventory, slot);
        var stack = net.minecraft.world.item.ItemStack.STREAM_CODEC.decode(data);
        return new ModuleControllerMenu(id, inventory, -1, stack, () -> stack);
    }));

    public static final DeferredBlock<UnendingTorchBlock> UNENDING_TORCH_BLOCK = BLOCKS.registerBlock("unending_torch_block", UnendingTorchBlock::new,
            () -> BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(state -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).noLootTable());
    public static final DeferredBlock<UnendingWallTorchBlock> UNENDING_WALL_TORCH = BLOCKS.registerBlock("unending_wall_torch", UnendingWallTorchBlock::new,
            () -> BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(state -> 14).sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY).noLootTable());

    public static final DeferredItem<Item> UNENDING_CORE_ONE = ITEMS.registerSimpleItem("unending_core_one");
    public static final DeferredItem<Item> UNENDING_CORE_TWO = ITEMS.registerSimpleItem("unending_core_two");
    public static final DeferredItem<Item> UNENDING_CORE_THREE = ITEMS.registerSimpleItem("unending_core_three");
    public static final DeferredItem<Item> UNENDING_CORE_FOUR = ITEMS.registerSimpleItem("unending_core_four");
    public static final DeferredItem<Item> UNENDING_CORE_FIVE = ITEMS.registerSimpleItem("unending_core_five");
    public static final DeferredItem<Item> UNENDING_IRON_MULTITOOL = ITEMS.registerItem("unending_iron_multitool", IronMultitoolItem::new);
    public static final DeferredItem<Item> UNENDING_DIAMOND_MULTITOOL = ITEMS.registerItem("unending_diamond_multitool", properties -> new IronMultitoolItem(properties, ToolMaterial.DIAMOND, 8.0));
    public static final DeferredItem<Item> UNENDING_NETHERITE_MULTITOOL = ITEMS.registerItem("unending_netherite_multitool", properties -> new IronMultitoolItem(properties.fireResistant(), ToolMaterial.NETHERITE, 9.0));
    public static final DeferredItem<Item> UNENDING_TORCH = ITEMS.registerItem("unending_torch", UnendingTorchItem::new);
    public static final DeferredItem<Item> UNENDING_WATER_BUCKET = ITEMS.registerItem("unending_water_bucket", properties -> new UnendingBucketItem(Fluids.WATER, properties));
    public static final DeferredItem<Item> UNENDING_LAVA_BUCKET = ITEMS.registerItem("unending_lava_bucket", properties -> new UnendingBucketItem(Fluids.LAVA, properties));
    public static final DeferredItem<Item> UNENDING_BONE_MEAL = ITEMS.registerItem("unending_bone_meal", UnendingBoneMealItem::new);
    public static final DeferredItem<Item> UNENDING_ENDER_PEARL = ITEMS.registerItem("unending_ender_pearl", UnendingEnderPearlItem::new);
    public static final DeferredItem<Item> UNENDING_EXPERIENCE_BOTTLE = ITEMS.registerItem("unending_experience_bottle", UnendingExperienceBottleItem::new);
    public static final DeferredItem<Item> UNENDING_BREAD = ITEMS.registerItem("unending_bread", properties -> new UnendingFoodItem(properties, Foods.BREAD));
    public static final DeferredItem<Item> UNENDING_GOLDEN_CARROT = ITEMS.registerItem("unending_golden_carrot", properties -> new UnendingFoodItem(properties, Foods.GOLDEN_CARROT));
    public static final DeferredItem<Item> UNENDING_STEAK = ITEMS.registerItem("unending_steak", properties -> new UnendingFoodItem(properties,
            new FoodProperties.Builder().nutrition(10).saturationModifier(0.72F).build()));
    public static final DeferredItem<Item> MODULE_CONTROLLER = ITEMS.registerItem("module_controller", properties ->
            new ModuleControllerItem(properties.stacksTo(1).component(MODULE_STORAGE.get(), ItemContainerContents.EMPTY)));
    public static final DeferredItem<Item> FEEDING_MODULE = ITEMS.registerItem("feeding_module", properties -> new ModuleItem(properties,
            "tooltip.unendables.unending_food", "tooltip.unendables.feeding_module"));
    public static final DeferredItem<Item> SATURATING_MODULE = ITEMS.registerItem("saturating_module", properties -> new ModuleItem(properties,
            "tooltip.unendables.unending_saturation", "tooltip.unendables.saturating_module"));
    public static final DeferredItem<Item> NIGHT_VISION_MODULE = ITEMS.registerItem("night_vision_module", properties -> new ModuleItem(properties, "tooltip.unendables.night_vision.effect", "tooltip.unendables.night_vision.description"));
    public static final DeferredItem<Item> WATER_BREATHING_MODULE = ITEMS.registerItem("water_breathing_module", properties -> new ModuleItem(properties, "tooltip.unendables.water_breathing.effect", "tooltip.unendables.water_breathing.description"));
    public static final DeferredItem<Item> ANTIDOTE_MODULE = ITEMS.registerItem("antidote_module", properties -> new ModuleItem(properties, "tooltip.unendables.antidote.effect", "tooltip.unendables.antidote.description"));
    public static final DeferredItem<Item> PURIFICATION_MODULE = ITEMS.registerItem("purification_module", properties -> new ModuleItem(properties, "tooltip.unendables.purification.effect", "tooltip.unendables.purification.description"));
    public static final DeferredItem<Item> FIRE_RESISTANCE_MODULE = ITEMS.registerItem("fire_resistance_module", properties -> new ModuleItem(properties, "tooltip.unendables.fire_resistance.effect", "tooltip.unendables.fire_resistance.description"));
    public static final DeferredItem<Item> LAVA_RESISTANCE_MODULE = ITEMS.registerItem("lava_resistance_module", properties -> new ModuleItem(properties, "tooltip.unendables.lava_resistance.effect", "tooltip.unendables.lava_resistance.description"));
    public static final DeferredItem<Item> SWIFTNESS_MODULE = ITEMS.registerItem("swiftness_module", properties -> new ModuleItem(properties, "tooltip.unendables.swiftness.effect", "tooltip.unendables.swiftness.description", ItemConfig::swiftnessLevel));
    public static final DeferredItem<Item> RESISTANCE_MODULE = ITEMS.registerItem("resistance_module", properties -> new ModuleItem(properties, "tooltip.unendables.resistance.effect", "tooltip.unendables.resistance.description", ItemConfig::resistanceLevel));
    public static final DeferredItem<Item> INSTANT_MINING_MODULE = ITEMS.registerItem("instant_mining_module", properties -> new ModuleItem(properties, "tooltip.unendables.instant_mining.effect", "tooltip.unendables.instant_mining.description"));
    public static final DeferredItem<Item> TOTEM_MODULE = ITEMS.registerItem("totem_module", properties -> new ModuleItem(properties, "tooltip.unendables.totem.effect", "tooltip.unendables.totem.description"));
    public static final DeferredItem<Item> JUMPING_MODULE = ITEMS.registerItem("jumping_module", properties -> new ModuleItem(properties, "tooltip.unendables.jumping.effect", "tooltip.unendables.jumping.description", ItemConfig::jumpingLevel));
    public static final DeferredItem<Item> SLOW_FALLING_MODULE = ITEMS.registerItem("slow_falling_module", properties -> new ModuleItem(properties, "tooltip.unendables.slow_falling.effect", "tooltip.unendables.slow_falling.description"));
    public static final DeferredItem<Item> MAGNETISM_MODULE = ITEMS.registerItem("magnetism_module", MagnetismModuleItem::new);
    public static final DeferredItem<Item> TRACKING_MODULE = ITEMS.registerItem("tracking_module", TrackingModuleItem::new);
    public static final DeferredItem<Item> STEP_ASSIST_MODULE = ITEMS.registerItem("step_assist_module", properties -> new ModuleItem(properties,
            "tooltip.unendables.step_assist.effect", "tooltip.unendables.step_assist.description"));
    public static final DeferredItem<Item> FLIGHT_MODULE = ITEMS.registerItem("flight_module", properties -> new ModuleItem(properties,
            "tooltip.unendables.flight.effect", "tooltip.unendables.flight.description"));
    public static final DeferredItem<Item> JETPACK_MODULE = ITEMS.registerItem("jetpack_module", properties -> new ModuleItem(properties,
            "tooltip.unendables.jetpack.effect", "tooltip.unendables.jetpack.description"));
    public static final DeferredItem<Item> REACH_MODULE = ITEMS.registerItem("reach_module", ReachModuleItem::new);
    public static final DeferredItem<Item> CHARGING_MODULE = ITEMS.registerItem("charging_module", ChargingModuleItem::new);
    public static final DeferredItem<Item> INVULNERABILITY_MODULE = ITEMS.registerItem("invulnerability_module", InvulnerabilityModuleItem::new);
    public static final DeferredBlock<ProximityEnergyCellBlock> PROXIMITY_ENERGY_CELL = BLOCKS.registerBlock("proximity_energy_cell", ProximityEnergyCellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(ProximityEnergyCellBlock.ACTIVE) ? 15 : 0));
    public static final DeferredItem<BlockItem> PROXIMITY_ENERGY_CELL_ITEM = ITEMS.registerSimpleBlockItem(PROXIMITY_ENERGY_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProximityEnergyCellBlockEntity>> PROXIMITY_ENERGY_CELL_ENTITY = BLOCK_ENTITIES.register("proximity_energy_cell",
            () -> new BlockEntityType<>(ProximityEnergyCellBlockEntity::new, PROXIMITY_ENERGY_CELL.get()));
    public static final DeferredBlock<UnstableEnergyCellBlock> UNSTABLE_ENERGY_CELL = BLOCKS.registerBlock("unstable_energy_cell", UnstableEnergyCellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(UnstableEnergyCellBlock.ACTIVE) ? 15 : 0));
    public static final DeferredItem<BlockItem> UNSTABLE_ENERGY_CELL_ITEM = ITEMS.registerSimpleBlockItem(UNSTABLE_ENERGY_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<UnstableEnergyCellBlockEntity>> UNSTABLE_ENERGY_CELL_ENTITY = BLOCK_ENTITIES.register("unstable_energy_cell",
            () -> new BlockEntityType<>(UnstableEnergyCellBlockEntity::new, UNSTABLE_ENERGY_CELL.get()));
    public static final DeferredBlock<StabilizedEnergyCellBlock> STABILIZED_ENERGY_CELL = BLOCKS.registerBlock("stabilized_energy_cell", StabilizedEnergyCellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(StabilizedEnergyCellBlock.ACTIVE) ? 15 : 0));
    public static final DeferredItem<BlockItem> STABILIZED_ENERGY_CELL_ITEM = ITEMS.registerSimpleBlockItem(STABILIZED_ENERGY_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StabilizedEnergyCellBlockEntity>> STABILIZED_ENERGY_CELL_ENTITY = BLOCK_ENTITIES.register("stabilized_energy_cell",
            () -> new BlockEntityType<>(StabilizedEnergyCellBlockEntity::new, STABILIZED_ENERGY_CELL.get()));
    public static final DeferredBlock<PerfectedEnergyCellBlock> PERFECTED_ENERGY_CELL = BLOCKS.registerBlock("perfected_energy_cell", PerfectedEnergyCellBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops().lightLevel(state -> state.getValue(PerfectedEnergyCellBlock.ACTIVE) ? 15 : 0));
    public static final DeferredItem<BlockItem> PERFECTED_ENERGY_CELL_ITEM = ITEMS.registerSimpleBlockItem(PERFECTED_ENERGY_CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PerfectedEnergyCellBlockEntity>> PERFECTED_ENERGY_CELL_ENTITY = BLOCK_ENTITIES.register("perfected_energy_cell",
            () -> new BlockEntityType<>(PerfectedEnergyCellBlockEntity::new, PERFECTED_ENERGY_CELL.get()));
    public static final DeferredBlock<BlockGeneratorBlock> STABILIZED_REPLICATOR = BLOCKS.registerBlock("stabilized_replicator", BlockGeneratorBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> STABILIZED_REPLICATOR_ITEM = ITEMS.registerSimpleBlockItem(STABILIZED_REPLICATOR);
    public static final DeferredBlock<BlockGeneratorBlock> PERFECTED_REPLICATOR = BLOCKS.registerBlock("perfected_replicator", BlockGeneratorBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> PERFECTED_REPLICATOR_ITEM = ITEMS.registerSimpleBlockItem(PERFECTED_REPLICATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockGeneratorBlockEntity>> STABILIZED_REPLICATOR_ENTITY = BLOCK_ENTITIES.register("stabilized_replicator",
            () -> new BlockEntityType<>(BlockGeneratorBlockEntity::new, STABILIZED_REPLICATOR.get(), PERFECTED_REPLICATOR.get()));
    public static final DeferredBlock<PerfectedFluidReplicatorBlock> PERFECTED_FLUID_REPLICATOR = BLOCKS.registerBlock("perfected_fluid_replicator", PerfectedFluidReplicatorBlock::new,
            () -> BlockBehaviour.Properties.of().strength(3.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> PERFECTED_FLUID_REPLICATOR_ITEM = ITEMS.registerSimpleBlockItem(PERFECTED_FLUID_REPLICATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PerfectedFluidReplicatorBlockEntity>> PERFECTED_FLUID_REPLICATOR_ENTITY = BLOCK_ENTITIES.register("perfected_fluid_replicator",
            () -> new BlockEntityType<>(PerfectedFluidReplicatorBlockEntity::new, PERFECTED_FLUID_REPLICATOR.get()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> UNENDABLES_TAB = CREATIVE_TABS.register("unendables", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.unendables"))
            .icon(() -> UNENDING_CORE_FIVE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                if (AvailabilityConfig.isEnabled(UNENDING_CORE_ONE)) output.accept(UNENDING_CORE_ONE.get());
                if (AvailabilityConfig.isEnabled(UNENDING_CORE_TWO)) output.accept(UNENDING_CORE_TWO.get());
                if (AvailabilityConfig.isEnabled(UNENDING_CORE_THREE)) output.accept(UNENDING_CORE_THREE.get());
                if (AvailabilityConfig.isEnabled(UNENDING_CORE_FOUR)) output.accept(UNENDING_CORE_FOUR.get());
                if (AvailabilityConfig.isEnabled(UNENDING_CORE_FIVE)) output.accept(UNENDING_CORE_FIVE.get());
                if (AvailabilityConfig.isEnabled(UNENDING_IRON_MULTITOOL)) output.accept(UNENDING_IRON_MULTITOOL.get());
                if (AvailabilityConfig.isEnabled(UNENDING_DIAMOND_MULTITOOL)) output.accept(UNENDING_DIAMOND_MULTITOOL.get());
                if (AvailabilityConfig.isEnabled(UNENDING_NETHERITE_MULTITOOL)) output.accept(UNENDING_NETHERITE_MULTITOOL.get());
                if (AvailabilityConfig.isEnabled(UNENDING_TORCH)) output.accept(UNENDING_TORCH.get());
                if (AvailabilityConfig.isEnabled(UNENDING_WATER_BUCKET)) output.accept(UNENDING_WATER_BUCKET.get());
                if (AvailabilityConfig.isEnabled(UNENDING_LAVA_BUCKET)) output.accept(UNENDING_LAVA_BUCKET.get());
                if (AvailabilityConfig.isEnabled(UNENDING_BONE_MEAL)) output.accept(UNENDING_BONE_MEAL.get());
                if (AvailabilityConfig.isEnabled(UNENDING_ENDER_PEARL)) output.accept(UNENDING_ENDER_PEARL.get());
                if (AvailabilityConfig.isEnabled(UNENDING_EXPERIENCE_BOTTLE)) output.accept(UNENDING_EXPERIENCE_BOTTLE.get());
                if (AvailabilityConfig.isEnabled(UNENDING_BREAD)) output.accept(UNENDING_BREAD.get());
                if (AvailabilityConfig.isEnabled(UNENDING_STEAK)) output.accept(UNENDING_STEAK.get());
                if (AvailabilityConfig.isEnabled(MODULE_CONTROLLER)) output.accept(MODULE_CONTROLLER.get());
                if (AvailabilityConfig.isEnabled(FEEDING_MODULE)) output.accept(FEEDING_MODULE.get());
                if (AvailabilityConfig.isEnabled(SATURATING_MODULE)) output.accept(SATURATING_MODULE.get());
                if (AvailabilityConfig.isEnabled(NIGHT_VISION_MODULE)) output.accept(NIGHT_VISION_MODULE.get());
                if (AvailabilityConfig.isEnabled(WATER_BREATHING_MODULE)) output.accept(WATER_BREATHING_MODULE.get());
                if (AvailabilityConfig.isEnabled(ANTIDOTE_MODULE)) output.accept(ANTIDOTE_MODULE.get());
                if (AvailabilityConfig.isEnabled(PURIFICATION_MODULE)) output.accept(PURIFICATION_MODULE.get());
                if (AvailabilityConfig.isEnabled(FIRE_RESISTANCE_MODULE)) output.accept(FIRE_RESISTANCE_MODULE.get());
                if (AvailabilityConfig.isEnabled(LAVA_RESISTANCE_MODULE)) output.accept(LAVA_RESISTANCE_MODULE.get());
                if (AvailabilityConfig.isEnabled(SWIFTNESS_MODULE)) output.accept(SWIFTNESS_MODULE.get());
                if (AvailabilityConfig.isEnabled(RESISTANCE_MODULE)) output.accept(RESISTANCE_MODULE.get());
                if (AvailabilityConfig.isEnabled(INSTANT_MINING_MODULE)) output.accept(INSTANT_MINING_MODULE.get());
                if (AvailabilityConfig.isEnabled(TOTEM_MODULE)) output.accept(TOTEM_MODULE.get());
                if (AvailabilityConfig.isEnabled(JUMPING_MODULE)) output.accept(JUMPING_MODULE.get());
                if (AvailabilityConfig.isEnabled(SLOW_FALLING_MODULE)) output.accept(SLOW_FALLING_MODULE.get());
                if (AvailabilityConfig.isEnabled(MAGNETISM_MODULE)) output.accept(MAGNETISM_MODULE.get());
                if (AvailabilityConfig.isEnabled(TRACKING_MODULE)) output.accept(TRACKING_MODULE.get());
                if (AvailabilityConfig.isEnabled(STEP_ASSIST_MODULE)) output.accept(STEP_ASSIST_MODULE.get());
                if (AvailabilityConfig.isEnabled(FLIGHT_MODULE)) output.accept(FLIGHT_MODULE.get());
                if (AvailabilityConfig.isEnabled(JETPACK_MODULE)) output.accept(JETPACK_MODULE.get());
                if (AvailabilityConfig.isEnabled(REACH_MODULE)) output.accept(REACH_MODULE.get());
                if (AvailabilityConfig.isEnabled(CHARGING_MODULE)) output.accept(CHARGING_MODULE.get());
                if (AvailabilityConfig.isEnabled(INVULNERABILITY_MODULE)) output.accept(INVULNERABILITY_MODULE.get());
                if (AvailabilityConfig.isEnabled(PROXIMITY_ENERGY_CELL_ITEM)) output.accept(PROXIMITY_ENERGY_CELL_ITEM.get());
                if (AvailabilityConfig.isEnabled(UNSTABLE_ENERGY_CELL_ITEM)) output.accept(UNSTABLE_ENERGY_CELL_ITEM.get());
                if (AvailabilityConfig.isEnabled(STABILIZED_ENERGY_CELL_ITEM)) output.accept(STABILIZED_ENERGY_CELL_ITEM.get());
                if (AvailabilityConfig.isEnabled(PERFECTED_ENERGY_CELL_ITEM)) output.accept(PERFECTED_ENERGY_CELL_ITEM.get());
                if (AvailabilityConfig.isEnabled(STABILIZED_REPLICATOR_ITEM)) output.accept(STABILIZED_REPLICATOR_ITEM.get());
                if (AvailabilityConfig.isEnabled(PERFECTED_REPLICATOR_ITEM)) output.accept(PERFECTED_REPLICATOR_ITEM.get());
                if (AvailabilityConfig.isEnabled(PERFECTED_FLUID_REPLICATOR_ITEM)) output.accept(PERFECTED_FLUID_REPLICATOR_ITEM.get());
            }).build());

    public Unendables(IEventBus modEventBus, ModContainer container) {
        ITEMS.register(modEventBus);
        COMPONENTS.register(modEventBus);
        EFFECTS.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        MENUS.register(modEventBus);
        container.registerConfig(ModConfig.Type.SERVER, AvailabilityConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, EnergyConfig.SPEC, "unendables-energy-server.toml");
        container.registerConfig(ModConfig.Type.SERVER, ItemConfig.SPEC, "unendables-items-server.toml");
        modEventBus.addListener(Unendables::registerCapabilities);
        modEventBus.addListener(ModuleOverviewPayload::register);
        modEventBus.addListener(TotemCooldownPayload::register);
        modEventBus.addListener(TrackingPayload::register);
        modEventBus.addListener(ModuleControllerActionPayload::register);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Energy.BLOCK, PROXIMITY_ENERGY_CELL_ENTITY.get(), (cell, side) -> cell.energy);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, UNSTABLE_ENERGY_CELL_ENTITY.get(), (cell, side) -> cell.energy);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, STABILIZED_ENERGY_CELL_ENTITY.get(), (cell, side) -> cell.energy);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, PERFECTED_ENERGY_CELL_ENTITY.get(), (cell, side) -> cell.energy);
        event.registerBlockEntity(Capabilities.Item.BLOCK, STABILIZED_REPLICATOR_ENTITY.get(), (generator, side) -> generator.output);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, PERFECTED_FLUID_REPLICATOR_ENTITY.get(), (replicator, side) -> replicator.fluids);
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new UnendingBucketFluidHandler(access, UNENDING_WATER_BUCKET.get(), Fluids.WATER), UNENDING_WATER_BUCKET.get());
        event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new UnendingBucketFluidHandler(access, UNENDING_LAVA_BUCKET.get(), Fluids.LAVA), UNENDING_LAVA_BUCKET.get());
    }
}
