package cn.blockforge.generated.origoldsar;

import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;

/**
 * 玩家弓/弩取弹药的统一规则（1.3.2）：
 * <ul>
 *   <li>查找顺序：副手 → 异界行囊 1~9 格 → 快捷栏 1~9 格 → 背包 1~27 格，取最靠前的一个，
 *       不管是普通箭、药水箭还是烟花火箭；</li>
 *   <li>弩（含钩爪弩炮）背包里的烟花火箭也能用（原版只认手上的烟花）；</li>
 *   <li>虚空箭袋按它装的东西算：借出一个游离副本，箭袋和内容物都不消耗。
 *       借出的箭带 {@link DataComponents#INTANGIBLE_PROJECTILE}，射出后和无限附魔的箭一样捡不起来。</li>
 * </ul>
 * 什么都没找到时保留原版结果（创造模式的默认箭）。
 */
@EventBusSubscriber(modid = GeneratedMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class VoidQuiverEvents {
    private VoidQuiverEvents() {}

    @SubscribeEvent
    public static void onGetProjectile(LivingGetProjectileEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack weapon = event.getProjectileWeaponItemStack();
        Predicate<ItemStack> supported;
        if (weapon.getItem() instanceof CrossbowItem) {
            supported = ProjectileWeaponItem.ARROW_OR_FIREWORK;
        } else if (weapon.getItem() instanceof BowItem bow) {
            supported = bow.getAllSupportedProjectiles(weapon);
        } else {
            return;
        }
        ItemStack chosen = pick(player, supported);
        if (!chosen.isEmpty()) {
            event.setProjectileItemStack(chosen);
        }
    }

    private static ItemStack pick(Player player, Predicate<ItemStack> supported) {
        ItemStack found = check(player.getOffhandItem(), supported);
        if (!found.isEmpty()) {
            return found;
        }
        for (ItemStack stack : cn.blockforge.generated.origoldsar.purse.PurseData.contents(player)) {
            found = check(stack, supported);
            if (!found.isEmpty()) {
                return found;
            }
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < 36; slot++) {
            found = check(inventory.getItem(slot), supported);
            if (!found.isEmpty()) {
                return found;
            }
        }
        return ItemStack.EMPTY;
    }

    /** 这一格能当弹药就返回要用的堆栈：真弹药返回它本身（会被消耗），虚空箭袋返回借出的副本。 */
    private static ItemStack check(ItemStack stack, Predicate<ItemStack> supported) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (stack.is(GeneratedMod.VOID_QUIVER.get())) {
            ItemStack content = VoidQuiverItem.arrowOf(stack);
            if (content.isEmpty() || !supported.test(content)) {
                return ItemStack.EMPTY;
            }
            ItemStack borrowed = content.copyWithCount(1);
            if (VoidQuiverItem.isArrow(content)) {
                borrowed.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
            }
            return borrowed;
        }
        return supported.test(stack) ? stack : ItemStack.EMPTY;
    }
}
