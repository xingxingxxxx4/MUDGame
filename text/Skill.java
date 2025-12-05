package text;

import java.io.Serializable;

public class Skill implements Serializable {
    private static final long serialVersionUID = 1L;

    public String name;
    public String description;
    public int baseDamage;
    public int innerCost;
    public double proficiency; // 熟练度 0~1
    public double growth;      // 熟练度成长系数

    public Skill(String name, String description, int baseDamage, int innerCost,
                 double proficiency, double growth) {
        this.name = name;
        this.description = description;
        this.baseDamage = baseDamage;
        this.innerCost = innerCost;
        this.proficiency = proficiency;
        this.growth = growth;
    }

    // 计算对目标的期望伤害（不考虑随机暴击，只用于估算）
    public double expectedDamageAgainst(CharacterBase target,
                                        double missProb,
                                        double critProb,
                                        double critMultiplier) {
        double raw = baseDamage * (1.0 + proficiency * growth);
        double afterDef = Math.max(0, raw - target.defense);
        double ed = afterDef * (1 - missProb) * (1 + critProb * (critMultiplier - 1));
        return ed;
    }

    @Override
    public String toString() {
        return name + "（基础伤害:" + baseDamage +
                " 内力消耗:" + innerCost +
                " 熟练度:" + String.format("%.2f", proficiency) + "）";
    }
}
