package cn.blockforge.generated.origoldsar;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 能在工作台配方书里看到的自定义配方。
 *
 * <p>原版把 {@link CustomRecipe} 当成「特殊配方」藏起来；子类的 {@link #getIngredients()}
 * 给出一份固定的示例摆法（有序配方按 3×3 九格排列，空格用 {@link Ingredient#EMPTY}），
 * 配方书据此显示、一键摆放。真正的匹配和产物仍由子类的 matches / assemble 决定。
 */
abstract class ShowcaseRecipe extends CustomRecipe {
    protected ShowcaseRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean isSpecial() {
        return false;
    }

    /** 同原版有序配方：空格不算缺原料。 */
    @Override
    public boolean isIncomplete() {
        NonNullList<Ingredient> ingredients = getIngredients();
        return ingredients.isEmpty()
                || ingredients.stream().filter(ingredient -> !ingredient.isEmpty()).anyMatch(Ingredient::hasNoItems);
    }
}
