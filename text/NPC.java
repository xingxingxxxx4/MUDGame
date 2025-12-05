package text;

import java.util.Random;

public class NPC extends CharacterBase {
    private static final long serialVersionUID = 1L;

    public boolean isElite;

    public NPC() {
    }

    // 根据玩家生成战力接近的 NPC
    public static NPC generateForPlayer(Player p, Random rand) {
        NPC npc = new NPC();
        npc.level = p.level + rand.nextInt(3) - 1; // -1~+1
        if (npc.level < 1) npc.level = 1;

        double playerPower = p.calcPower();

        // 在玩家战力的 ±10% 区间内随机
        double factor = 0.9 + rand.nextDouble() * 0.2; // 0.9~1.1
        double targetPower = playerPower * factor;

        // 简单分配：HP、攻、防、内力跟等级相关
        npc.maxHp = (int) (80 + npc.level * 18 + rand.nextInt(20));
        npc.attack = 12 + npc.level * 3 + rand.nextInt(6);
        npc.defense = 6 + npc.level * 2 + rand.nextInt(4);
        npc.maxInner = 40 + npc.level * 5 + rand.nextInt(10);

        npc.hp = npc.maxHp;
        npc.inner = npc.maxInner;
        npc.isElite = rand.nextDouble() < 0.2;

        npc.name = npc.isElite
                ? "精英强敌 Lv." + npc.level
                : "普通敌人 Lv." + npc.level;

        // 给 NPC 若干技能
        npc.skills.add(new Skill("横扫", "横扫一片", 14 + npc.level * 2, 6, 0.3, 0.5));
        npc.skills.add(new Skill("重击", "蓄力一击", 20 + npc.level * 2, 10, 0.2, 0.6));
        if (npc.isElite) {
            npc.skills.add(new Skill("必杀技", "强力必杀", 28 + npc.level * 3, 14, 0.1, 0.8));
        }

        // 微调一下面板，使战力更贴近目标
        double actualPower = npc.calcPower();
        double ratio = targetPower / (actualPower + 1e-6);
        // 把 HP 和攻击按比例缩放，控制在 +-20%
        double clampRatio = Math.max(0.8, Math.min(1.2, ratio));
        npc.maxHp = (int) (npc.maxHp * clampRatio);
        npc.attack = (int) (npc.attack * clampRatio);
        npc.hp = npc.maxHp;
        npc.inner = npc.maxInner;

        return npc;
    }
}

