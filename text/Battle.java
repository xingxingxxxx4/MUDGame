package text;

import java.util.Random;
import java.util.Scanner;

public class Battle {
    private Player player;
    private NPC enemy;
    private Random rand = new Random();

    private double missProb = 0.08;       // 8% miss
    private double critProb = 0.06;       // 6% crit
    private double critMultiplier = 1.6;  // 暴击倍率

    public Battle(Player player, NPC enemy) {
        this.player = player;
        this.enemy = enemy;
    }

    // 交互式战斗
    public boolean fight(Scanner in) {
        System.out.println("你遇到了 " + enemy.name + "！");
        player.healToFull();
        enemy.healToFull();

        boolean playerTurnFirst = rand.nextBoolean();
        System.out.println(playerTurnFirst ? "你抢占了先手！" : "对方抢占了先手……");

        while (player.isAlive() && enemy.isAlive()) {
            if (playerTurnFirst) {
                playerTurn(in);
                if (!enemy.isAlive()) break;
                enemyTurn();
            } else {
                enemyTurn();
                if (!player.isAlive()) break;
                playerTurn(in);
            }
        }

        if (player.isAlive()) {
            System.out.println("你战胜了 " + enemy.name + "！");
            int expGain = 40 + enemy.level * 10;
            if (enemy.isElite) {
                expGain += 30;
            }
            System.out.println("你获得了 " + expGain + " 点经验。");
            player.gainExp(expGain);
            return true;
        } else {
            System.out.println("你被 " + enemy.name + " 打败了……");
            return false;
        }
    }

    private void playerTurn(Scanner in) {
        System.out.println("===== 你的回合 =====");
        System.out.println("你的 HP: " + player.hp + "/" + player.maxHp
                + "  内力: " + player.inner + "/" + player.maxInner);
        System.out.println("敌人 HP: " + enemy.hp + "/" + enemy.maxHp);
        System.out.println("1. 使用技能");
        System.out.println("2. 防御（减少本回合受到的伤害）");
        System.out.print("请选择操作: ");

        int choice = readInt(in, 1, 2);

        if (choice == 1) {
            if (player.skills.isEmpty()) {
                System.out.println("你还没有技能，只能干瞪眼……");
                return;
            }
            System.out.println("请选择要使用的技能：");
            player.showSkills();
            System.out.print("输入序号: ");
            int idx = readInt(in, 1, player.skills.size()) - 1;
            Skill s = player.skills.get(idx);
            castSkill(player, enemy, s, true);
        } else {
            System.out.println("你摆出防御姿态，本回合受到的下一次攻击将减少伤害。");
            // 用一个简单的方式实现：在 enemyTurn 中检查一个 flag
            defending = true;
        }
    }

    private boolean defending = false;

    private void enemyTurn() {
        System.out.println("===== 敌人回合 =====");
        if (!enemy.isAlive()) return;

        Skill best = chooseBestSkill(enemy, player);
        castSkill(enemy, player, best, false);
    }

    private Skill chooseBestSkill(CharacterBase actor, CharacterBase target) {
        Skill best = actor.skills.get(0);
        double bestVal = -1;
        for (Skill s : actor.skills) {
            double v = s.expectedDamageAgainst(target, missProb, critProb, critMultiplier);
            if (v > bestVal) {
                bestVal = v;
                best = s;
            }
        }
        return best;
    }

    private void castSkill(CharacterBase actor, CharacterBase target, Skill s, boolean isPlayer) {
        if (actor.inner < s.innerCost) {
            System.out.println((isPlayer ? "你" : "敌人") + "内力不足，普通攻击代替！");
            // 普攻
            normalAttack(actor, target, isPlayer);
            return;
        }
        actor.inner -= s.innerCost;
        System.out.println((isPlayer ? "你使出了" : "敌人使出了") + "【" + s.name + "】！");

        if (rand.nextDouble() < missProb) {
            System.out.println("但是被对方闪开了！");
            return;
        }

        boolean crit = rand.nextDouble() < critProb;
        double raw = s.baseDamage * (1.0 + s.proficiency * s.growth) + actor.attack * 0.3;
        double afterDef = Math.max(0, raw - target.defense);
        if (defending && !isPlayer) {
            // 玩家防御时减少伤害
            afterDef *= 0.5;
            defending = false;
            System.out.println("你成功格挡，伤害减半！");
        }
        int damage = (int) Math.round(afterDef * (crit ? critMultiplier : 1.0));

        target.takeDamage(damage);
        if (crit) {
            System.out.println("暴击！造成了 " + damage + " 点伤害！");
        } else {
            System.out.println("造成了 " + damage + " 点伤害。");
        }
        if (!target.isAlive()) {
            System.out.println((isPlayer ? "敌人" : "你") + "倒下了。");
        }
    }

    private void normalAttack(CharacterBase actor, CharacterBase target, boolean isPlayer) {
        if (rand.nextDouble() < missProb) {
            System.out.println((isPlayer ? "你" : "敌人") + "的普通攻击被闪开了！");
            return;
        }
        double raw = actor.attack;
        double afterDef = Math.max(0, raw - target.defense * 0.5);
        if (defending && !isPlayer) {
            afterDef *= 0.5;
            defending = false;
            System.out.println("你成功格挡，伤害减半！");
        }
        int damage = (int) Math.round(afterDef);
        target.takeDamage(damage);
        System.out.println((isPlayer ? "你" : "敌人") + "的普通攻击造成了 " + damage + " 点伤害。");
    }

    private int readInt(Scanner in, int min, int max) {
        while (true) {
            String line = in.nextLine();
            try {
                int v = Integer.parseInt(line.trim());
                if (v < min || v > max) {
                    System.out.print("请输入 " + min + "~" + max + " 之间的数字: ");
                } else {
                    return v;
                }
            } catch (Exception e) {
                System.out.print("请输入数字: ");
            }
        }
    }
}
