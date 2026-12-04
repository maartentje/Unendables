package be.maarten.unendables.integration.jei;

import be.maarten.unendables.Unendables;
import be.maarten.unendables.AvailabilityConfig;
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
import net.minecraft.world.item.Item;

final class ReplicationCategory implements IRecipeCategory<ReplicationCategory.Page> {
    static final IRecipeType<Page> TYPE = IRecipeType.create(Unendables.MODID, "replication", Page.class);
    static final int COLUMNS = 9;
    static final int PER_PAGE = COLUMNS * 6;

    record Page(boolean advanced, int number, long revision, boolean stabilizedEnabled, boolean perfectedEnabled, List<Item> items) {}

    private final IDrawable icon;

    ReplicationCategory(IGuiHelper gui) {
        this.icon = gui.createDrawableItemLike(AvailabilityConfig.isEnabled(Unendables.STABILIZED_REPLICATOR_ITEM)
                ? Unendables.STABILIZED_REPLICATOR_ITEM.get() : Unendables.PERFECTED_REPLICATOR_ITEM.get());
    }

    @Override public IRecipeType<Page> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.unendables.replication"); }
    @Override public int getWidth() { return 162; }
    @Override public int getHeight() { return 130; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public Identifier getIdentifier(Page page) {
        return Identifier.fromNamespaceAndPath(Unendables.MODID, "/replication/" + (page.advanced() ? "advanced/" : "basic/") + page.number());
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Page page, IFocusGroup focuses) {
        int x = 1;
        if (!page.advanced() && page.stabilizedEnabled()) {
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, x, 1).add(Unendables.STABILIZED_REPLICATOR_ITEM.get());
            x += 18;
        }
        if (page.perfectedEnabled()) {
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, x, 1).add(Unendables.PERFECTED_REPLICATOR_ITEM.get());
        }
        for (int i = 0; i < page.items().size(); i++) {
            builder.addOutputSlot(1 + i % COLUMNS * 18, 22 + i / COLUMNS * 18)
                    .setStandardSlotBackground().add(page.items().get(i));
        }
    }

    @Override public void createRecipeExtras(IRecipeExtrasBuilder builder, Page page, IFocusGroup focuses) {
        int x = !page.advanced() && page.stabilizedEnabled() && page.perfectedEnabled() ? 40 : 22;
        builder.addText(Component.translatable(page.advanced() ? "jei.unendables.advanced_resources" : "jei.unendables.basic_resources"), 162 - x, 10).setPosition(x, 4);
    }
}
