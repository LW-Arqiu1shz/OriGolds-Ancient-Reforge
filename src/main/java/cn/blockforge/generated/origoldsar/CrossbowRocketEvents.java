package cn.blockforge.generated.origoldsar;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.UUID;

/**
 * 弩射烟花火箭的本模组部分（1.3.2）。
 *
 * <p>伤害按弩面板算、只在撞到方块 / 生物时爆炸、5 格溅射、飞满 128 格熄灭，这些原版机制改动
 * 由父模组金源工艺 1.1.4 起负责（CrossbowRocketModule），数据在烟花持久化数据的
 * {@value #PARENT_TAG} 复合标签里。本模组只做三件事：</p>
 * <ul>
 *   <li>发射时（父模组写完标签之后）追加攻击力词条倍率 {@code DamageMultiplier}
 *       和暴击伤害词条 {@code CritBonus}，父模组爆炸时读取；</li>
 *   <li>穿透词条：本模组自己的标签里记穿透值，受伤时按比例削减护甲和附魔减伤；</li>
 *   <li>钩爪弩炮：烟花移除时读父模组写的 {@code Exploded}，交给钩爪确定目标。</li>
 * </ul>
 */
@EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class CrossbowRocketEvents {
    private CrossbowRocketEvents() {}

    /** 父模组的标签（CrossbowRocketModule.TAG）。 */
    private static final String PARENT_TAG = "origolds_crossbow_rocket";
    private static final String TAG = "origolds_ar_crossbow_rocket";

    /** 父模组在 NORMAL 优先级写标签，这里用 LOW 在它之后追加。 */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof FireworkRocketEntity rocket)) {
            return;
        }
        CompoundTag persistent = rocket.getPersistentData();
        if (!persistent.contains(PARENT_TAG) || persistent.contains(TAG)
                || !(rocket.getOwner() instanceof Player player)) {
            return;
        }
        ItemStack weapon = player.getMainHandItem().getItem() instanceof CrossbowItem
                ? player.getMainHandItem() : player.getOffhandItem();
        int penetration = 0;
        if (weapon.getItem() instanceof CrossbowItem
                && TraitLibrary.isGildedAtLeast(weapon, 3) && TraitLibrary.isInfused(weapon)) {
            CompoundTag parent = persistent.getCompoundOrEmpty(PARENT_TAG);
            parent.putFloat("DamageMultiplier",
                    1.0F + TraitLibrary.getTraitValue(weapon, TraitLibrary.ATTACK_TRAIT) / 10000.0F);
            parent.putFloat("CritBonus", TraitLibrary.getTraitValue(weapon, TraitLibrary.CRIT_DAMAGE_TRAIT) / 10000.0F);
            persistent.put(PARENT_TAG, parent);
            penetration = TraitLibrary.getTraitValue(weapon, TraitLibrary.PENETRATION_TRAIT);
        }
        // 没有词条也写一个空标签，表示已经处理过，存档重进时不会重复追加
        CompoundTag data = new CompoundTag();
        data.putInt("Penetration", penetration);
        persistent.put(TAG, data);
    }

    /** 钩爪弩炮：父模组爆炸时、移除前写下 Exploded（爆炸位置、是否命中方块、命中的生物）。 */
    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getEntity() instanceof FireworkRocketEntity rocket)
                || !(event.getLevel() instanceof ServerLevel level)
                || !rocket.getPersistentData().contains(PARENT_TAG)
                || !(rocket.getOwner() instanceof ServerPlayer shooter)) {
            return;
        }
        CompoundTag parent = rocket.getPersistentData().getCompoundOrEmpty(PARENT_TAG);
        if (!parent.contains("Exploded")) {
            return;
        }
        CompoundTag exploded = parent.getCompoundOrEmpty("Exploded");
        Vec3 pos = new Vec3(exploded.getDoubleOr("X", 0.0), exploded.getDoubleOr("Y", 0.0), exploded.getDoubleOr("Z", 0.0));
        UUID targetId = exploded.read("Target", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        Vec3 targetPos = pos;
        if (targetId != null && level.getEntity(targetId) instanceof Entity target) {
            targetPos = target.position();
        }
        GrapnelManager.recordRocketExplosion(shooter.getUUID(), rocket.getUUID(), pos, targetId, targetPos);
    }

    /** 穿透词条：与箭矢相同，按比例削减护甲和附魔减伤。 */
    @SubscribeEvent
    public static void applyPenetration(LivingIncomingDamageEvent event) {
        Entity direct = event.getSource().getDirectEntity();
        if (!(direct instanceof FireworkRocketEntity) || !direct.getPersistentData().contains(TAG)) {
            return;
        }
        int value = direct.getPersistentData().getCompoundOrEmpty(TAG).getIntOr("Penetration", 0);
        if (value <= 0) {
            return;
        }
        float penetration = Math.max(0.0F, Math.min(1.0F, value / 10000.0F));
        event.addReductionModifier(DamageContainer.Reduction.ARMOR,
                (container, reduction) -> reduction * (1.0F - penetration));
        event.addReductionModifier(DamageContainer.Reduction.ENCHANTMENTS,
                (container, reduction) -> reduction * (1.0F - penetration));
    }
}
