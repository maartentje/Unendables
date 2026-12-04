package be.maarten.unendables;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/** Shaped Unending Bucket recipes with recipe-specific consumed bucket inputs. */
public final class UnendingWaterBucketRecipe extends ShapedRecipe {
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = createSerializer(false);
    public static final RecipeSerializer<ShapedRecipe> LAVA_SERIALIZER = createSerializer(true);

    private final ItemStackTemplate output;
    private final boolean lava;

    public UnendingWaterBucketRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                     ShapedRecipePattern pattern, ItemStackTemplate output) {
        this(commonInfo, bookInfo, pattern, output, false);
    }

    private UnendingWaterBucketRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                     ShapedRecipePattern pattern, ItemStackTemplate output, boolean lava) {
        super(commonInfo, bookInfo, pattern, output);
        this.output = output;
        this.lava = lava;
    }

    private static RecipeSerializer<ShapedRecipe> createSerializer(boolean lava) {
        MapCodec<UnendingWaterBucketRecipe> codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
                CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
                ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.output)
        ).apply(instance, (common, book, pattern, output) -> new UnendingWaterBucketRecipe(common, book, pattern, output, lava)));
        StreamCodec<RegistryFriendlyByteBuf, UnendingWaterBucketRecipe> stream = StreamCodec.composite(
                Recipe.CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
                CraftingRecipe.CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
                ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
                ItemStackTemplate.STREAM_CODEC, recipe -> recipe.output,
                (common, book, pattern, output) -> new UnendingWaterBucketRecipe(common, book, pattern, output, lava));
        return new RecipeSerializer<>(codec.xmap(recipe -> recipe, recipe -> (UnendingWaterBucketRecipe) recipe),
                stream.map(recipe -> recipe, recipe -> (UnendingWaterBucketRecipe) recipe));
    }

    @Override public RecipeSerializer<ShapedRecipe> getSerializer() { return lava ? LAVA_SERIALIZER : SERIALIZER; }

    @Override public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (lava ? stack.is(Items.LAVA_BUCKET) || stack.is(Unendables.UNENDING_WATER_BUCKET.get()) : stack.is(Items.WATER_BUCKET))
                remaining.set(i, ItemStack.EMPTY);
        }
        return remaining;
    }
}
