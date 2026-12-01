package cn.blockforge.generated.origoldsar;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

/**
 * 钩爪弩炮（Grapnel Ballista）：外形与使用方式都是一把弩，
 * 在弩的基础上额外把“主动射出的那根主箭”标记出来，供钩爪绑定系统追踪。
 *
 * <p>继承 {@link CrossbowItem} 即自动获得弩的全部行为：蓄力时长、装填音效、
 * 附魔台可附魔、只吃箭、以及多重射击/穿透等弩能接受的附魔效果；
 * 每根射出的箭上都带有本物品作为 {@code firedFromWeapon}，据此识别。
 */
public class GrapnelBallista extends CrossbowItem {
    /** 箭矢持久数据里标记“本根是主动射出的主箭（多重射击的附加箭不算）”的键。 */
    public static final String MAIN_ARROW_TAG = "origolds_ar_grapnel_main";

    public GrapnelBallista(Properties properties) {
        super(properties);
    }

    /** 基础附魔能力：15，让附魔台能为本物品附出较好的弩类附魔。 */
    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 15;
    }

    /**
     * 只给齐射里编号 0 的射弹（正前方的主射弹）打上主箭标记，真正绑定发生在
     * {@code EntityJoinLevelEvent} 里。原版按 创建 → 瞄准（本方法）→ 加入世界 的顺序逐根处理，
     * 所以标记在加入世界前就已打好；多重射击的附加射弹编号为 1、2…，不带标记。
     */
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity,
            float inaccuracy, float angle, LivingEntity target) {
        super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle, target);
        if (index == 0) {
            projectile.getPersistentData().putBoolean(MAIN_ARROW_TAG, true);
        }
    }

    public static boolean isMarkedMainArrow(net.minecraft.world.entity.Entity entity) {
        return entity.getPersistentData().getBoolean(MAIN_ARROW_TAG);
    }

    public static void clearMainArrowMark(net.minecraft.world.entity.Entity entity) {
        entity.getPersistentData().remove(MAIN_ARROW_TAG);
    }
}
