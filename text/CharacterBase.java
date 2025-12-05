package text;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class CharacterBase implements Serializable {
    private static final long serialVersionUID = 1L;

    public String name;
    public int level;
    public int maxHp;
    public int hp;
    public int attack;
    public int defense;
    public int inner; // 当前内力
    public int maxInner;
    public List<Skill> skills = new ArrayList<>();

    public boolean isAlive() {
        return hp > 0;
    }

    public void takeDamage(int d) {
        hp = Math.max(0, hp - d);
    }

    public void healToFull() {
        hp = maxHp;
        inner = maxInner;
    }

    public double calcPower() {
        // 简单战力公式，可调
        double avgSkill = 0;
        if (!skills.isEmpty()) {
            double sum = 0;
            for (Skill s : skills) {
                sum += s.baseDamage * (1 + s.proficiency * s.growth);
            }
            avgSkill = sum / skills.size();
        }
        return maxHp * 0.4 + attack * 0.3 + defense * 0.2 + avgSkill * 0.1;
    }

    public void addSkill(Skill s) {
        skills.add(s);
    }

    public void showSkills() {
        if (skills.isEmpty()) {
            System.out.println("暂无技能。");
            return;
        }
        for (int i = 0; i < skills.size(); i++) {
            System.out.println((i + 1) + ". " + skills.get(i));
        }
    }
}

