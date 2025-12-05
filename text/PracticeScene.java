package text;

import java.util.Scanner;

public class PracticeScene {

    public static void enter(Player player, Scanner in) {
        System.out.println("你来到了练功场，可以反复练习技能。");
        boolean running = true;
        while (running) {
            System.out.println("===== 练功场 =====");
            player.showSkills();
            System.out.println((player.skills.size() + 1) + ". 返回主菜单");
            System.out.print("选择要练习的技能序号: ");

            int choice = readInt(in, 1, player.skills.size() + 1);
            if (choice == player.skills.size() + 1) {
                running = false;
            } else {
                player.practiceSkill(choice - 1);
            }
        }
    }

    private static int readInt(Scanner in, int min, int max) {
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

