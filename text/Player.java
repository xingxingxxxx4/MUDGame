package text;

public class Player extends CharacterBase {
    private static final long serialVersionUID = 1L;

    public int exp;

    public Player(String name) {
        this.name = name;
        this.level = 1;
        this.maxHp = 100;
        this.hp = maxHp;
        this.attack = 15;
        this.defense = 8;
        this.maxInner = 50;
        this.inner = maxInner;
        this.exp = 0;

        // 默认给两个基础技能
        addSkill(new Skill("基础拳法", "最简单的拳法", 12, 5, 0.2, 0.6));
        addSkill(new Skill("基础剑法", "简单的剑法", 16, 8, 0.1, 0.7));
    }

    public void gainExp(int amount) {
        exp += amount;
        while (exp >= expToNextLevel()) {
            exp -= expToNextLevel();
            levelUp();
        }
    }

    private int expToNextLevel() {
        return level * 50;
    }

    private void levelUp() {
        level++;
        System.out.println("恭喜！你的等级提升到了 " + level + " 级！");
        maxHp += 15;
        attack += 4;
        defense += 2;
        maxInner += 8;
        healToFull();
        System.out.println("属性提升：HP/攻击/防御/内力上限均有所提升，并已恢复满状态。");
    }

    public void practiceSkill(int index) {
        if (index < 0 || index >= skills.size()) return;
        Skill s = skills.get(index);
        double old = s.proficiency;
        // 边际递减：越练越难提升
        double gain = 0.1 / (1 + s.proficiency * 3);
        s.proficiency = Math.min(1.0, s.proficiency + gain);
        System.out.println("你反复练习了技能【" + s.name + "】。熟练度从 "
                + String.format("%.2f", old) + " 提升到 "
                + String.format("%.2f", s.proficiency));
        gainExp(10);
    }

    public void showStatus() {
        System.out.println("======== 玩家状态 ========");
        System.out.println("名字：" + name);
        System.out.println("等级：" + level + "  经验：" + exp);
        System.out.println("HP：" + hp + "/" + maxHp);
        System.out.println("内力：" + inner + "/" + maxInner);
        System.out.println("攻击：" + attack + "  防御：" + defense);
        System.out.println("战力估算：" + String.format("%.1f", calcPower()));
        System.out.println("-------- 技能列表 --------");
        showSkills();
        System.out.println("==========================");
    }
}

