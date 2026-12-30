package net.yak.mononym.recipe;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.yak.mononym.Mononym;
import org.jetbrains.annotations.Nullable;

public class RenameItemRecipe extends CustomRecipe {

    public static final RenameItemRecipe INSTANCE = new RenameItemRecipe();
    public static final MapCodec<RenameItemRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, RenameItemRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<RenameItemRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public RenameItemRecipe() {
        super();
    }

    @Nullable
    private Pair<ItemStack, ItemStack> findPair(CraftingInput input) {
        ItemStack itemStack = null;
        ItemStack itemStack2 = null;

        for(int i = 0; i < input.size(); ++i) {
            ItemStack itemStack3 = input.getItem(i);
            if (!itemStack3.isEmpty()) {
                if (itemStack == null) {
                    itemStack = itemStack3;
                }
                else {
                    if (itemStack2 != null) {
                        return null;
                    }

                    itemStack2 = itemStack3;
                }
            }
        }

        if (itemStack != null && itemStack2 != null && canCombineStacks(itemStack, itemStack2)) {
            return Pair.of(itemStack, itemStack2);
        }
        return null;
    }

    private static boolean canCombineStacks(ItemStack first, ItemStack second) {
        return ((first.is(Items.NAME_TAG) && first.has(DataComponents.CUSTOM_NAME)) || (second.is(Items.NAME_TAG) && second.has(DataComponents.CUSTOM_NAME))) && !(first.is(Items.NAME_TAG) && second.is(Items.NAME_TAG));
    }

    @Override
    public boolean matches(CraftingInput craftingRecipeInput, Level world) {
        return this.findPair(craftingRecipeInput) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        Pair<ItemStack, ItemStack> pair = this.findPair(input);
        if (pair == null) {
            return ItemStack.EMPTY;
        }
        ItemStack targetStack = pair.getFirst(); // item
        ItemStack nameTagStack = pair.getSecond(); // name tag
        if (targetStack.is(Items.NAME_TAG) && targetStack.has(DataComponents.CUSTOM_NAME)) {
            targetStack = pair.getSecond(); // defaults to first and second, swaps if second meets conditions for first
            nameTagStack = pair.getFirst();
        }
        ItemStack resultStack = targetStack.copyWithCount(1);
        resultStack.set(DataComponents.CUSTOM_NAME, nameTagStack.getHoverName());
        return resultStack;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}
