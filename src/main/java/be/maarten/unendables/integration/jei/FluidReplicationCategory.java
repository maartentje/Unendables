package be.maarten.unendables.integration.jei;

import be.maarten.unendables.PerfectedFluidReplicatorBlockEntity;
import be.maarten.unendables.Unendables;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

final class FluidReplicationCategory implements IRecipeCategory<FluidReplicationCategory.Page> {
    static final IRecipeType<Page> TYPE = IRecipeType.create(Unendables.MODID, "fluid_replication", Page.class);
    static final int COLUMNS = 9;
    static final int PER_PAGE = COLUMNS * 6;

    record Page(int number, long revision, List<Fluid> fluids) {}

    private final IDrawable icon;

    FluidReplicationCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemLike(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM.get());
    }

    @Override public IRecipeType<Page> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.unendables.fluid_replication"); }
    @Override public int getWidth() { return 162; }
    @Override public int getHeight() { return 130; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public Identifier getIdentifier(Page page) {
        return Identifier.fromNamespaceAndPath(Unendables.MODID, "/fluid_replication/" + page.number());
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Page page, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 1, 1).add(Unendables.PERFECTED_FLUID_REPLICATOR_ITEM.get());
        for (int i = 0; i < page.fluids().size(); i++) {
            builder.addOutputSlot(1 + i % COLUMNS * 18, 22 + i / COLUMNS * 18)
                    .setStandardSlotBackground().add(page.fluids().get(i), PerfectedFluidReplicatorBlockEntity.TEMPLATE_CAPACITY);
        }
    }

    @Override public void createRecipeExtras(IRecipeExtrasBuilder builder, Page page, IFocusGroup focuses) {
        builder.addText(Component.translatable("jei.unendables.replicable_fluids"), 140, 10).setPosition(22, 4);
    }
}
