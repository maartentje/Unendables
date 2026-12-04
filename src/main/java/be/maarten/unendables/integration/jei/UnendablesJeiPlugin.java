package be.maarten.unendables.integration.jei;

import be.maarten.unendables.AvailabilityConfig;
import be.maarten.unendables.BlockGeneratorBlockEntity;
import be.maarten.unendables.PerfectedFluidReplicatorBlockEntity;
import be.maarten.unendables.Unendables;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

@JeiPlugin
public final class UnendablesJeiPlugin implements IModPlugin {
    private static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    private IJeiRuntime runtime;
    private long revision;
    private List<ReplicationCategory.Page> replicationPages = List.of();
    private List<FluidReplicationCategory.Page> fluidReplicationPages = List.of();

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(Unendables.MODID, "availability");
    }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ReplicationCategory(gui), new FluidReplicationCategory(gui));
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (AvailabilityConfig.isEnabled(Unendables.STABILIZED_REPLICATOR_ITEM))
            registration.addCraftingStation(ReplicationCategory.TYPE, Unendables.STABILIZED_REPLICATOR_ITEM.get());
        if (AvailabilityConfig.isEnabled(Unendables.PERFECTED_REPLICATOR_ITEM))
            registration.addCraftingStation(ReplicationCategory.TYPE, Unendables.PERFECTED_REPLICATOR_ITEM.get());
        if (AvailabilityConfig.isEnabled(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM))
            registration.addCraftingStation(FluidReplicationCategory.TYPE, Unendables.PERFECTED_FLUID_REPLICATOR_ITEM.get());
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        buildPages();
        registration.addRecipes(ReplicationCategory.TYPE, replicationPages);
        registration.addRecipes(FluidReplicationCategory.TYPE, fluidReplicationPages);
    }

    private void buildPages() {
        List<Item> basic = taggedItems(BlockGeneratorBlockEntity.BASIC);
        var basicSet = java.util.Set.copyOf(basic);
        List<Item> advanced = taggedItems(BlockGeneratorBlockEntity.ADVANCED).stream().filter(item -> !basicSet.contains(item)).toList();
        revision++;
        boolean stabilized = AvailabilityConfig.isEnabled(Unendables.STABILIZED_REPLICATOR_ITEM);
        boolean perfected = AvailabilityConfig.isEnabled(Unendables.PERFECTED_REPLICATOR_ITEM);
        List<ReplicationCategory.Page> result = new ArrayList<>();
        if (stabilized || perfected) addPages(result, false, basic, stabilized, perfected, revision);
        if (perfected) addPages(result, true, advanced, stabilized, true, revision);
        replicationPages = List.copyOf(result);
        buildFluidPages();
    }

    private void buildFluidPages() {
        if (!AvailabilityConfig.isEnabled(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM)) {
            fluidReplicationPages = List.of();
            return;
        }
        List<Fluid> tagged = BuiltInRegistries.FLUID.listElements()
                .filter(holder -> holder.is(PerfectedFluidReplicatorBlockEntity.ALLOWED_FLUIDS))
                .map(holder -> holder.value())
                .sorted(Comparator.comparing(fluid -> BuiltInRegistries.FLUID.getKey(fluid).toString())).toList();
        var allowed = java.util.Set.copyOf(tagged);
        List<Fluid> fluids = new ArrayList<>();
        for (Fluid fluid : tagged) {
            if (fluid.isSource(fluid.defaultFluidState())) fluids.add(fluid);
            else if (!(fluid instanceof FlowingFluid flowing && allowed.contains(flowing.getSource())))
                LOGGER.warn("JEI cannot display non-source fluid {} from the Perfected Fluid Replicator tag as a native fluid ingredient", BuiltInRegistries.FLUID.getKey(fluid));
        }
        List<FluidReplicationCategory.Page> pages = new ArrayList<>();
        for (int start = 0; start < fluids.size(); start += FluidReplicationCategory.PER_PAGE) {
            pages.add(new FluidReplicationCategory.Page(pages.size(), revision,
                    List.copyOf(fluids.subList(start, Math.min(start + FluidReplicationCategory.PER_PAGE, fluids.size())))));
        }
        fluidReplicationPages = List.copyOf(pages);
    }

    private static List<Item> taggedItems(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.listElements().filter(holder -> holder.is(tag)).map(holder -> holder.value())
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString())).toList();
    }

    private static void addPages(List<ReplicationCategory.Page> pages, boolean advanced, List<Item> items,
            boolean stabilized, boolean perfected, long revision) {
        int size = ReplicationCategory.PER_PAGE;
        int count = (items.size() + size - 1) / size;
        for (int i = 0; i < count; i++) {
            int start = i * size;
            pages.add(new ReplicationCategory.Page(advanced, i, revision, stabilized, perfected, slice(items, start, size)));
        }
    }

    private static List<Item> slice(List<Item> items, int start, int size) {
        return start >= items.size() ? List.of() : List.copyOf(items.subList(start, Math.min(start + size, items.size())));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        this.runtime = runtime;
        NeoForge.EVENT_BUS.register(this);
        List<ItemStack> disabled = AvailabilityConfig.configurableItems().stream()
                .filter(item -> item == Unendables.UNENDING_GOLDEN_CARROT.get() || !AvailabilityConfig.isEnabled(item))
                .map(item -> item.getDefaultInstance())
                .toList();
        if (!disabled.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, disabled);
        }
    }

    @Override public void onRuntimeUnavailable() {
        NeoForge.EVENT_BUS.unregister(this);
        runtime = null;
    }

    @SubscribeEvent
    public void onTagsUpdated(TagsUpdatedEvent.ClientPacketReceived event) {
        if (runtime == null) return;
        var manager = runtime.getRecipeManager();
        manager.hideRecipes(ReplicationCategory.TYPE, replicationPages);
        manager.hideRecipes(FluidReplicationCategory.TYPE, fluidReplicationPages);
        buildPages();
        manager.addRecipes(ReplicationCategory.TYPE, replicationPages);
        manager.addRecipes(FluidReplicationCategory.TYPE, fluidReplicationPages);
    }
}
