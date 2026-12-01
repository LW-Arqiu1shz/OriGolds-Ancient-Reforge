package cn.blockforge.generated.origoldsar;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;


/** 四枚符文（迅影 / 贪婪 / 收割 / 虹吸）的效果逻辑。 */
@EventBusSubscriber(modid = GeneratedMod.MOD_ID)
public final class RuneEvents {
    private RuneEvents() {}

    /** 迅影符文的移动速度加成 id（基础速度 ×1.15）。 */
    private static final Identifier SWIFT_SPEED_ID =
            Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, "swiftness_rune_speed");
    /** 迅影符文的移动效率加成 id：把通用移动效率提到 1.0，抵消灵魂沙等方块速度因子的减速。 */
    private static final Identifier SWIFT_EFFICIENCY_ID =
            Identifier.fromNamespaceAndPath(GeneratedMod.MOD_ID, "swiftness_rune_efficiency");
    /** 虹吸符文的内置冷却：0.45 秒 = 9 tick。 */
    private static final int SIPHON_COOLDOWN_TICKS = 9;
    private static final String SIPHON_LAST_HIT_KEY = "origolds_ar_siphon_last_hit";

    /** 符文是否在玩家背包中（含主手/副手）。野兽符文与永夜擢升之证视为持有所有符文。 */
    private static boolean hasRuneInInventory(Player player, Item rune) {
        return AbilityItems.hasRuneInInventory(player, rune);
    }

    // ------------------------------------------------------------------
    // 迅影符文：持有时基础移动速度 ×1.15，并免疫方块速度因子（灵魂沙等）与
    // 使用物品（举盾 / 拉弓 / 吃喝）带来的减速。方块因子通过移动效率属性抵消
    // （服务端加属性会自动同步到客户端），使用物品的减速由客户端事件补偿。
    // ------------------------------------------------------------------
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) {
            return;
        }
        boolean shouldApply = hasRuneInInventory(player, GeneratedMod.SWIFTNESS_RUNE.get());

        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean applied = speed.getModifier(SWIFT_SPEED_ID) != null;
            if (shouldApply && !applied) {
                speed.addTransientModifier(new AttributeModifier(
                        SWIFT_SPEED_ID, 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            } else if (!shouldApply && applied) {
                speed.removeModifier(SWIFT_SPEED_ID);
            }
        }

        // 移动效率加到 1.0：getBlockSpeedFactor() = lerp(移动效率, 方块速度因子, 1.0)，
        // 移动效率为 1.0 时恒等于 1.0，从而抵消灵魂沙（0.4）等方块的速度因子减速。
        AttributeInstance efficiency = player.getAttribute(Attributes.MOVEMENT_EFFICIENCY);
        if (efficiency != null) {
            boolean appliedEff = efficiency.getModifier(SWIFT_EFFICIENCY_ID) != null;
            if (shouldApply && !appliedEff) {
                efficiency.addTransientModifier(new AttributeModifier(
                        SWIFT_EFFICIENCY_ID, 1.0, AttributeModifier.Operation.ADD_VALUE));
            } else if (!shouldApply && appliedEff) {
                efficiency.removeModifier(SWIFT_EFFICIENCY_ID);
            }
        }
    }

    // ------------------------------------------------------------------
    // 收割符文：对生命值低于 75% 的目标伤害 +12.5%，低于 50% 再 +12.5%
    // ------------------------------------------------------------------
    @SubscribeEvent
    public static void onHarvestDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!hasRuneInInventory(player, GeneratedMod.REAPING_RUNE.get())) {
            return;
        }
        LivingEntity target = event.getEntity();
        float maxHealth = target.getMaxHealth();
        if (maxHealth <= 0.0F) {
            return;
        }
        float healthFraction = target.getHealth() / maxHealth;
        float multiplier;
        if (healthFraction < 0.5F) {
            multiplier = 1.25F;
        } else if (healthFraction < 0.75F) {
            multiplier = 1.125F;
        } else {
            return;
        }
        event.setNewDamage(event.getNewDamage() * multiplier);
    }

    // ------------------------------------------------------------------
    // 虹吸符文：攻击命中恢复生命上限 5%（暴击 7.5%），每 0.45 秒至多一次
    // ------------------------------------------------------------------
    @SubscribeEvent
    public static void onSiphonHit(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // 只对玩家自己的直接攻击生效，且本次伤害确实造成了伤害
        if (player != event.getSource().getDirectEntity() || event.getHealthDamage() <= 0.0F) {
            return;
        }
        if (!hasRuneInInventory(player, GeneratedMod.SIPHON_RUNE.get())) {
            return;
        }
        long gameTime = player.level().getGameTime();
        long lastHit = player.getPersistentData().getLongOr(SIPHON_LAST_HIT_KEY, 0L);
        if (gameTime - lastHit < SIPHON_COOLDOWN_TICKS) {
            return;
        }
        float fraction = isCriticalHit(player) ? 0.075F : 0.05F;
        player.heal(player.getMaxHealth() * fraction);
        player.getPersistentData().putLong(SIPHON_LAST_HIT_KEY, gameTime);
    }

    /** 近似原版的暴击判定条件（下落攻击且不处于禁用暴击的状态）。 */
    private static boolean isCriticalHit(Player player) {
        return player.fallDistance > 0.0F
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger()
                && !player.isSprinting();
    }

    // ------------------------------------------------------------------
    // 贪婪符文：经验翻倍 + 稀有掉落率 ×10 + 常见掉落“掉落后再判定一次”（期望翻倍）
    // ------------------------------------------------------------------
    @SubscribeEvent
    public static void onGreedExperience(LivingExperienceDropEvent event) {
        Player attacker = event.getAttackingPlayer();
        if (attacker == null || !hasRuneInInventory(attacker, GeneratedMod.GREED_RUNE.get())) {
            return;
        }
        event.setDroppedExperience(event.getDroppedExperience() * 2);
    }

    @SubscribeEvent
    public static void onGreedDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }
        if (!hasRuneInInventory(killer, GeneratedMod.GREED_RUNE.get())) {
            return;
        }
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        int looting = EnchantmentHelper.getEnchantmentLevel(
                killer.level().registryAccess().holderOrThrow(Enchantments.LOOTING), killer);
        // 凋零骷髅头本来就在凋零骷髅的战利品表里（稀有池），下面的补掷会把它按 10 倍处理，不用再单独掷。
        dropGreedBonusLoot(mob, level, killer, event.getSource(), looting);
    }

    /** 一个掉落池的补掷信息：池上的条件（用来算概率）+ 去掉概率条件后的单池战利品表（用来真正掷物品）。 */
    private record GreedPool(JsonArray conditions, LootTable roll) {
    }

    /**
     * 对生物战利品表的每个掉落池再补掷一次：
     * - 稀有池（概率条件 ≤ 0.2）：命中概率改为 10 倍，凋零骷髅头也走这里；
     * - 常见池（概率 &gt; 0.2 或没有概率条件）：按原概率再掷一次，叠加原版本身那次，期望翻倍。
     * 可叠加抢夺附魔。
     *
     * <p>概率条件由这里换算；其余条件（玩家击杀、「骑着鸡的小僵尸」「骑着僵尸马」、着火、
     * 条目和函数上的条件等）全部交给原版战利品系统按这只怪的真实情况判断，
     * 不满足就不掉。以前自己解析 JSON 时把这些条件当成「必中」，僵尸会一直掉《Lava Chicken》唱片。
     */
    private static void dropGreedBonusLoot(Mob mob, ServerLevel level, ServerPlayer killer,
            DamageSource source, int looting) {
        try {
            ResourceKey<LootTable> tableKey = mob.getLootTable().orElse(null);
            if (tableKey == null) {
                return;
            }
            LootTable table = level.getServer().reloadableRegistries().getLootTable(tableKey);
            if (table == null || table == LootTable.EMPTY) {
                return;
            }
            java.util.List<GreedPool> pools = cachedPools(table, level.getServer().registryAccess());
            if (pools.isEmpty()) {
                return;
            }
            // 和原版生物死亡掉落用同一套参数
            LootParams params = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, mob)
                    .withParameter(LootContextParams.ORIGIN, mob.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, source.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, source.getDirectEntity())
                    .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                    .withLuck(killer.getLuck())
                    .create(LootContextParamSets.ENTITY);
            for (GreedPool pool : pools) {
                if (mob.getRandom().nextDouble() >= greedPoolChance(pool.conditions(), looting)) {
                    continue;
                }
                // Raw：不再套一遍其他模组的全局战利品修改器，避免它们的额外掉落也被翻倍
                pool.roll().getRandomItemsRaw(params, stack -> {
                    if (!stack.isEmpty()) {
                        spawnSplit(mob, stack);
                    }
                });
            }
        } catch (Exception ignored) {
            // 战利品表结构不符合预期时静默跳过，不影响正常掉落
        }
    }

    /**
     * 每张战利品表只拆一次。键是 LootTable 对象本身、弱引用：数据包 /reload 会生成新的表对象，
     * 旧缓存自然失效。值里不引用原表对象，不会阻止回收。
     */
    private static final java.util.Map<LootTable, java.util.List<GreedPool>> POOL_CACHE =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private static java.util.List<GreedPool> cachedPools(LootTable table, net.minecraft.core.HolderLookup.Provider registries) {
        java.util.List<GreedPool> cached = POOL_CACHE.get(table);
        if (cached == null) {
            cached = splitPools(table, registries);
            POOL_CACHE.put(table, cached);
        }
        return cached;
    }

    private static final java.util.Set<String> CHANCE_CONDITIONS = java.util.Set.of(
            "minecraft:random_chance",
            "minecraft:random_chance_with_looting",
            "minecraft:random_chance_with_enchanted_bonus");

    /** 把表序列化成 JSON，按池拆开；每个池去掉概率条件后单独做成一张表。失败的池跳过。 */
    private static java.util.List<GreedPool> splitPools(LootTable table, net.minecraft.core.HolderLookup.Provider registries) {
        java.util.List<GreedPool> result = new java.util.ArrayList<>();
        try {
            var ops = net.minecraft.resources.RegistryOps.create(JsonOps.INSTANCE, registries);
            @SuppressWarnings("unchecked")
            com.mojang.serialization.Codec<LootTable> codec = (com.mojang.serialization.Codec<LootTable>) LootTable.DIRECT_CODEC;
            JsonElement encoded = codec.encodeStart(ops, table).result().orElse(null);
            if (encoded == null || !encoded.isJsonObject()
                    || !(encoded.getAsJsonObject().get("pools") instanceof JsonArray pools)) {
                return java.util.List.of();
            }
            for (JsonElement poolElement : pools) {
                if (!poolElement.isJsonObject()) {
                    continue;
                }
                JsonObject pool = poolElement.getAsJsonObject().deepCopy();
                JsonArray conditions = poolConditions(pool);
                JsonArray kept = new JsonArray();
                for (JsonElement condition : conditions) {
                    if (!condition.isJsonObject() || !CHANCE_CONDITIONS.contains(conditionType(condition.getAsJsonObject()))) {
                        kept.add(condition);
                    }
                }
                // 按原来的格式写回：旧格式是 "conditions" 列表；26.3 起是单个 "condition"，多个时包进 all_of
                boolean singleField = pool.has("condition");
                pool.remove("conditions");
                pool.remove("condition");
                if (!kept.isEmpty()) {
                    if (!singleField) {
                        pool.add("conditions", kept);
                    } else if (kept.size() == 1) {
                        pool.add("condition", kept.get(0));
                    } else {
                        JsonObject allOf = new JsonObject();
                        allOf.addProperty("type", "minecraft:all_of");
                        allOf.add("terms", kept);
                        pool.add("condition", allOf);
                    }
                }
                JsonObject single = new JsonObject();
                single.addProperty("type", "minecraft:entity");
                JsonArray onePool = new JsonArray();
                onePool.add(pool);
                single.add("pools", onePool);
                codec.parse(ops, single).result()
                        .ifPresent(roll -> result.add(new GreedPool(conditions, roll)));
            }
        } catch (Exception ignored) {
            return java.util.List.of();
        }
        return java.util.List.copyOf(result);
    }

    /** 条件的类型：旧格式写在 "condition" 字段，26.3 起写在 "type" 字段。 */
    private static String conditionType(JsonObject condition) {
        JsonElement type = condition.has("condition") ? condition.get("condition") : condition.get("type");
        return type != null && type.isJsonPrimitive() ? type.getAsString() : "";
    }

    /** 池上的全部条件，摊平成列表（兼容旧的 "conditions" 列表和 26.3 的单个 "condition" / all_of）。 */
    private static JsonArray poolConditions(JsonObject pool) {
        JsonArray out = new JsonArray();
        if (pool.get("conditions") instanceof JsonArray array) {
            out.addAll(array);
        }
        if (pool.get("condition") instanceof JsonObject single) {
            if ("minecraft:all_of".equals(conditionType(single)) && single.get("terms") instanceof JsonArray terms) {
                out.addAll(terms);
            } else {
                out.add(single);
            }
        }
        return out;
    }

    /**
     * 本次补掷中该池允许命中的概率（只看概率条件，其他条件由原版判断）。
     * - 没有概率条件 → 1.0，再掷一次（真正掉不掉还要看其他条件）；
     * - 概率 ≤ 0.2 → 稀有池，概率 ×10；
     * - 概率 &gt; 0.2 → 常见池，保持原概率。
     */
    private static double greedPoolChance(JsonArray conditions, int looting) {
        if (conditions == null || conditions.isEmpty()) {
            return 1.0;
        }
        Double chance = poolChance(conditions, looting);
        if (chance == null) {
            return 1.0;
        }
        if (chance <= 0.2) {
            return Math.min(1.0, chance * 10.0);
        }
        return chance;
    }

    /**
     * 从条件数组中提取控制概率的条件（random_chance / random_chance_with_looting /
     * random_chance_with_enchanted_bonus），返回考虑抢夺后的基础概率。
     * 返回 null 表示该池没有概率条件（非概率条件如 killed_by_player 照常允许）。
     */
    private static Double poolChance(JsonArray conditions, int looting) {
        Double chance = null;
        for (JsonElement conditionElement : conditions) {
            JsonObject condition = conditionElement.getAsJsonObject();
            String type = conditionType(condition);
            switch (type) {
                case "minecraft:random_chance" -> {
                    if (condition.get("chance") == null) {
                        return null;
                    }
                    chance = condition.get("chance").getAsDouble();
                }
                case "minecraft:random_chance_with_looting" -> {
                    if (condition.get("chance") == null || condition.get("looting_chance_multiplier") == null) {
                        return null;
                    }
                    double value = condition.get("chance").getAsDouble();
                    chance = Math.min(1.0, value
                            + condition.get("looting_chance_multiplier").getAsDouble() * looting);
                }
                case "minecraft:random_chance_with_enchanted_bonus" -> {
                    // 1.21.1 各大生物稀有掉落池的标准条件：无抢夺时按 unenchanted_chance，
                    // 有抢夺时按 enchanted_chance（线性/常量 LevelBasedValue）取该抢夺等级下的概率。
                    if (condition.get("unenchanted_chance") == null) {
                        return null;
                    }
                    double unenchanted = condition.get("unenchanted_chance").getAsDouble();
                    if (looting <= 0) {
                        chance = unenchanted;
                        break;
                    }
                    Double value = evalEnchantedChance(condition.get("enchanted_chance"), looting);
                    chance = value != null ? value : unenchanted;
                }
                default -> {
                    // killed_by_player / weather_check / entity_properties 等非概率条件照常允许
                }
            }
        }
        return chance;
    }

    /** 解析 random_chance_with_enchanted_bonus 的 enchanted_chance（LevelBasedValue），返回给定抢夺等级下的概率。 */
    private static Double evalEnchantedChance(JsonElement enchantedJson, int looting) {
        if (enchantedJson == null) {
            return null;
        }
        try {
            LevelBasedValue value = LevelBasedValue.CODEC.parse(JsonOps.INSTANCE, enchantedJson).result().orElse(null);
            if (value == null) {
                return null;
            }
            return (double) value.calculate(looting);
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * 补掷数量可能超过一组（数据包里的大数量、高等级抢夺）。超过上限的单个物品堆
     * 存盘时编码会失败，所以按最大堆叠拆成多组再掉，并设个总量上限防刷屏。
     */
    private static void spawnSplit(Mob mob, ItemStack stack) {
        int max = Math.max(1, stack.getMaxStackSize());
        int remaining = Math.min(stack.getCount(), max * 16);
        while (remaining > 0) {
            int count = Math.min(max, remaining);
            spawnDrop(mob, stack.copyWithCount(count));
            remaining -= count;
        }
    }

    private static void spawnDrop(Mob mob, ItemStack stack) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 pos = mob.position();
        net.minecraft.world.entity.item.ItemEntity drop =
                new net.minecraft.world.entity.item.ItemEntity(level, pos.x, pos.y + 0.5, pos.z, stack);
        drop.setPickUpDelay(10);
        level.addFreshEntity(drop);
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F,
                ((mob.getRandom().nextFloat() - mob.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
    }
}
