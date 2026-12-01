package cn.blockforge.generated.origoldsar;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 测伤不愿者（1.3.2 彩蛋）：测伤志愿者被闪电劈了以后变成的样子。
 * 测伤功能和志愿者完全一样，只是长成女巫、叫声是女巫的，拆掉时返还「测伤不愿者」。
 */
public class UnvolunteerDummy extends VolunteerDummy {
    public UnvolunteerDummy(EntityType<? extends UnvolunteerDummy> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item dismantleItem() {
        return GeneratedMod.UNVOLUNTEER_DUMMY.get();
    }

    /** 已经被劈过了：再劈只是挨一下闪电伤害（照常显示读数），不会再变。 */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        this.hurtServer(level, this.damageSources().lightningBolt(), 5.0F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
}
