package cn.blockforge.generated.origoldsar;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

/**
 * 能在工作台配方书里看到的自定义配方。
 *
 * <p>原版把 {@link CustomRecipe} 当成「特殊配方」藏起来；这里给出一份固定的示例摆法，
 * 让配方书能显示、能一键摆放。真正的匹配和产物仍由子类的 matches / assemble 决定。
 * 示例要用到的物品（例如前置模组的魔金之核）缺失时，退回成特殊配方，不显示。
 *
 * <p>这些方法在配方加载期间就会被调用，那时物品的默认组件还没绑定，不能 new ItemStack；
 * 所以产物只给物品种类（显示成不带内容的虚空箭袋 / 永恒药水）。
 */
abstract class ShowcaseRecipe extends CustomRecipe {
    private static final Identifier MAGIGOLD_CORE_ID =
            Identifier.fromNamespaceAndPath("origolds", "magigold_core");

    /** 配方书里的示例：摆放信息 + 显示内容。 */
    protected record Showcase(PlacementInfo placement, List<RecipeDisplay> display) {
        static final Showcase NONE = new Showcase(PlacementInfo.NOT_PLACEABLE, List.of());
    }

    private Showcase showcase;

    /** 子类给出示例；在配方加载完成后才会被调用（此时物品已注册完）。 */
    protected abstract Showcase buildShowcase();

    private Showcase showcase() {
        if (showcase == null) {
            showcase = buildShowcase();
        }
        return showcase;
    }

    @Override
    public boolean isSpecial() {
        return showcase().display().isEmpty();
    }

    @Override
    public PlacementInfo placementInfo() {
        return showcase().placement();
    }

    @Override
    public List<RecipeDisplay> display() {
        return showcase().display();
    }

    static Optional<Ingredient> magigoldCore() {
        return BuiltInRegistries.ITEM.getOptional(MAGIGOLD_CORE_ID).map(Ingredient::of);
    }

    /** 3×3 有序摆法；{@code grid} 正好 9 格，空格用 {@link Optional#empty()}。 */
    static Showcase shaped(List<Optional<Ingredient>> grid, Item result) {
        PlacementInfo placement = PlacementInfo.createFromOptionals(grid);
        if (placement.isImpossibleToPlace()) {
            return Showcase.NONE;
        }
        List<SlotDisplay> slots = grid.stream()
                .map(slot -> slot.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE))
                .toList();
        return new Showcase(placement, List.of(new ShapedCraftingRecipeDisplay(
                3, 3, slots, resultDisplay(result), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE))));
    }

    /** 无序摆法。 */
    static Showcase shapeless(List<Ingredient> ingredients, Item result) {
        PlacementInfo placement = PlacementInfo.create(ingredients);
        if (placement.isImpossibleToPlace()) {
            return Showcase.NONE;
        }
        return new Showcase(placement, List.of(new ShapelessCraftingRecipeDisplay(
                ingredients.stream().map(Ingredient::display).toList(),
                resultDisplay(result), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE))));
    }

    private static SlotDisplay resultDisplay(Item result) {
        return new SlotDisplay.ItemSlotDisplay(result);
    }
}
