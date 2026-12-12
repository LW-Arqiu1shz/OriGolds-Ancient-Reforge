# 更新日志 / Changelog

## 1.3.4

- 加入对新版ArqiuCore的适配（游戏内/wiki 模组名称 跳出打开对应wiki页面的聊天栏对话，可以选择打开在线wiki或本地wiki。如果本地没有缓存对应wiki则本地wiki显示[本地Wiki未缓存]）

---

- Updated to the new Arqiu Core: typing /wiki <mod name> in game posts a chat message that opens this mod's wiki, online or the local copy. If the wiki isn't cached yet, the local option shows [本地Wiki未缓存] (local wiki not cached).

## 1.3.3

- 优化通用模组逻辑，转而使用通用库（阿秋模组核心 Arqiu Core，已内嵌进 jar，无需另装）而非重复代码。

---

- Common features now come from a shared library (Arqiu Core, bundled inside the jar — no separate install needed) instead of duplicated code.

## 1.3.2

- 修复虚空箭袋装烟花火箭时弩射不出去的问题；箭袋放在背包或异界行囊里都能用
- 虚空箭袋的提示框会显示里面烟花的飞行时间和烟火之星
- 装着烟花火箭的虚空箭袋可以对着方块右键燃放烟花，不消耗
- 弓、弩、钩爪弩炮取弹药统一按这个顺序：副手 → 异界行囊 1~9 格 → 快捷栏 1~9 格 → 背包 1~27 格，谁靠前用谁，不分普通箭、药水箭还是烟花（虚空箭袋按里面装的算）。弩现在也能用背包里的烟花
- 需要金源工艺 1.1.4 或更高版本
- 弩射烟花改由金源工艺 1.1.4 负责：伤害按弩的射弹伤害算（9 点，计入镀金和空中远程暴击），只在撞到方块或可攻击的生物时爆炸，带烟火之星的有 5 格溅射，飞出 128 格熄灭。本模组在这之上加攻击力、穿透、暴击伤害词条，钩爪弩炮射的烟花也一样
- 灵魂沙配方改为：紫水晶碎片 + 任意沙子/沙砾/泥土类方块（沙子、红沙、沙砾、泥土、砂土、缠根泥土、灰化土、菌丝体、草方块、泥巴）
- 修复钩爪弩炮射烟花时钩不住的问题：钩爪目标是烟花爆炸时命中的方块（爆炸点）或命中的那只生物；飞满 128 格熄灭则没钩到
- 彩蛋：测伤志愿者被闪电劈了不再变成普通女巫，而是变成「测伤不愿者」，长成女巫、照样能测伤，潜行右键拆下返还「测伤不愿者」
- 钩爪弩炮拉人改成平移：以前是把脚拉到钩点，人会比发射时高出一截；现在钩点对准的是发射高度
- 钩到墙上不再卡进墙里窒息，而是挂在墙上：潜行松手，跳跃跳开，射新箭也会松开
- 修复钩爪弩炮附魔多重射击后钩住的是最左边那发：现在钩的是正中间的主射弹
- 修复钩爪弩炮平射插进地面后拉不动：现在会拉到离钩点最近、站得下的位置（插地上就落在同一 xz 的地面上）
- 赋源词条保底改为“至少一条史诗或以上”：已经出了传说就不再触发，触发时只会往上升，不会把传说降成史诗
- 金源装配站的物品图标改为 3D 方块模型（和附魔台一样）
- 修复 26.3 上金源装配站点不了词条卡片（左键编号在 26.3 变了）
- 永恒药水喝的时间改成和原版一样 1.6 秒，26.x 喝的时候有咕嘟声了；冷却改为 30 秒（滞留型 60 秒）

---

- Fixed the Void Quiver not letting a crossbow fire its loaded fireworks; it now works from the inventory or the Otherworld Purse
- The Void Quiver's tooltip shows the loaded firework's flight duration and stars
- A Void Quiver loaded with fireworks can launch one by right-clicking a block, without being consumed
- Bows, crossbows and the Grapnel Ballista now pick ammo in one order: offhand → Otherworld Purse slots 1–9 → hotbar 1–9 → inventory 1–27, whichever comes first, whether it's a normal arrow, a tipped arrow or a firework (a Void Quiver counts as what it holds). Crossbows can now use fireworks from the inventory
- Requires OriGolds 1.1.4 or newer
- Crossbow fireworks are now handled by OriGolds 1.1.4: they deal the crossbow's projectile damage (9, with gilding and the airborne ranged crit), explode only on hitting a block or an attackable mob, splash within 5 blocks if they have stars, and fizzle after 128 blocks. This mod adds its attack, penetration and crit damage traits on top, including for fireworks from the Grapnel Ballista
- Soul Sand recipe: amethyst shard + any sand, gravel or dirt-type block (sand, red sand, gravel, dirt, coarse dirt, rooted dirt, podzol, mycelium, grass block, mud)
- Fixed the Grapnel Ballista not hooking when it shoots fireworks: the hook target is the block (explosion point) or the mob the firework hit when it exploded; a firework that fizzles after 128 blocks hooks nothing
- Easter egg: a Volunteer Dummy struck by lightning no longer turns into a plain witch but into an "Unvolunteer Dummy" that looks like a witch and still measures damage; sneak + right-click returns an Unvolunteer Dummy
- The Grapnel Ballista now pulls you level: it used to bring your feet to the hook point, leaving you higher than where you fired from; now the hook point lines up with your firing height
- Hooking a wall no longer pushes you into it to suffocate; you hang on the wall instead. Sneak to let go, jump to leap off, or fire a new shot
- Fixed the Grapnel Ballista with Multishot hooking the leftmost shot: it now hooks the middle (main) shot
- Fixed the Grapnel Ballista doing nothing after a flat shot into the ground: it now pulls you to the nearest spot you fit at (same x/z on the ground when the hook is in the floor)
- Infused Origold Parts trait guarantee is now "at least one Epic or better": a Legendary roll counts, and the guarantee only ever upgrades, never turns a Legendary into an Epic
- The OriGold Assembly Station item now shows its 3D block model (like the Enchanting Table)
- Fixed the OriGold Assembly Station trait cards not responding to clicks on 26.3 (the left mouse button id changed in 26.3)
- Eternal Potions now take 1.6 s to drink like vanilla and make the drinking sound on 26.x; cooldown is now 30 s (60 s for lingering)

## 1.3.1

- 新增三个原版物品的配方：附魔之瓶（水瓶 + 青金石块 + 绿宝石块）、不死图腾、灵魂沙（紫水晶碎片 + 泥土）
- 本模组的所有配方在拿到第一个金锭后全部解锁，可以在工作台的配方书里找到（含虚空箭袋、永恒药水和它们的换内容配方）
- 修复：贪婪符文的补掷不再忽略掉落条件。以前僵尸会一直掉《Lava Chicken》唱片（本来只有骑鸡的小僵尸才掉）；26.3 上稀有掉落的 10 倍也没生效，现在已修好。凋零骷髅头不再被重复掷两次，概率回到设计的 10 倍

---

- Added recipes for three vanilla items: Bottle o' Enchanting (water bottle + lapis block + emerald block), Totem of Undying and Soul Sand (amethyst shard + dirt)
- All recipes from this mod unlock when you get your first gold ingot and show up in the crafting table's recipe book (including the Void Quiver, Eternal Potions and their swap recipes)
- Fixed: the Rune of Greed's bonus roll no longer ignores loot conditions. Zombies used to drop the Lava Chicken disc every time (it should only come from a baby zombie riding a chicken), and on 26.3 the 10× rare-drop bonus didn't apply at all. Wither skeleton skulls are no longer rolled twice, so their chance is back to the intended 10×

## 1.3.0

- 加入异界行囊：9 格随身储物，可以装备到物品栏界面上；行囊和里面的物品死亡时都不会掉落
- 装备着的异界行囊算作物品栏的一部分：里面的勋章、符文、复苏图腾、虚空箭袋都照常生效
- 异界行囊可以 Shift+右键放在地上，右键打开；放在地上的行囊不怕爆炸，空手就能挖起来
- 刺客勋章的合成配方改为使用火药（替换原来的幻翼膜）
- 补上自循环附魔之瓶的物品提示

---

- Added the Otherworld Purse: 9 slots of portable storage that can be equipped to the inventory screen; the purse and its contents are kept on death
- An equipped Otherworld Purse counts as part of your inventory: medallions, runes, Totems of Resurrection and the Void Quiver inside it all work
- The Otherworld Purse can be placed with Shift+right-click and opened with right-click; a placed purse is blast-proof and can be picked up by hand
- The Assassin Medallion recipe now uses gunpowder instead of a phantom membrane
- Added the missing tooltip for the Self-Circulating Bottle o' Enchanting

## 1.2.2

- 优化模组性能表现和双语适配
- 修复大量在特定异常条件下会导致游戏崩溃、卡死、数据丢失的问题
- 修复与月亮行者勋章、永恒药水、钩爪弩炮相关的 bug

---

- Better performance, and bilingual (Chinese / English) mod-list name, search and description
- Fixed many issues that could crash or freeze the game, or lose data, under certain unusual conditions
- Fixed bugs with the Moonwalker Medallion, Eternal Potions and the Grapnel Ballista

## 1.2.1

- 略微修改月亮行者勋章的贴图，补上获取它的进度
- 修复语言文件中进度描述英文翻译错误的问题
- 修复测伤志愿者的物品提示不显示的问题（仅 26.1.2 / 26.3）

---

- Slightly updated the Moonwalker Medallion texture and added the missing advancement for getting it
- Fixed wrong English translations in advancement descriptions
- Fixed the Volunteer Dummy's item tooltip not showing (26.1.2 / 26.3 only)

## 1.2.0

- 加入无线红石道具与系统
- 添加与附属模组《金源工艺：工业时代》的接口适配

---

- Added wireless redstone items and the wireless redstone system
- Added integration with the add-on OriGolds: Industrialized Age

## 1.1.0

- 加入大量装备

---

- Added lots of new equipment

## 1.0.0

- 加入赋源系统

---

- Added the infusion system
