package text;

import java.util.Random;
import java.util.Scanner;

public class GameMain {

    private Player player;
    private Scanner in = new Scanner(System.in);
    private Random rand = new Random();

    public static void main(String[] args) {
        new GameMain().run();
    }

    private void run() {
        System.out.println("=========== Java MUD Demo ===========");
        System.out.println("1. 开启新游戏");
        System.out.println("2. 读档");
        System.out.println("3. 退出");
        System.out.print("请选择: ");

        int choice = readInt(1, 3);
        if (choice == 1) {
            newGame();  // 开启新游戏
        } else if (choice == 2) {
            loadExistingAccount();  // 读档
            if (player == null) {
                System.out.println("未成功加载任何账号，将开始新游戏。");
                newGame();
            }
        } else {
            System.out.println("游戏结束。");
            return;
        }

        mainLoop();  // 进入主菜单循环
    }

    /** 新建账号：名字不能与已有存档重复 */
    private void newGame() {
        String name;
        while (true) {
            System.out.print("请输入你的名字: ");
            name = in.nextLine().trim();
            if (name.isEmpty()) {
                name = "无名侠客";
            }
            if (SaveManager.exists(name)) {
                System.out.println("已经存在名为【" + name + "】的存档，请换一个名字。");
            } else {
                break;
            }
        }
        player = new Player(name);
        System.out.println("欢迎你，" + player.name + "！");
    }

    /** 读档：列出所有账号，让玩家选择 */
    private void loadExistingAccount() {
        String[] names = SaveManager.listAllPlayerNames();
        if (names.length == 0) {
            System.out.println("当前没有任何存档。");
            player = null;
            return;
        }

        System.out.println("当前已有存档账号：");
        for (int i = 0; i < names.length; i++) {
            System.out.println((i + 1) + ". " + names[i]);
        }
        System.out.print("请选择要加载的账号序号: ");
        int choice = readInt(1, names.length);
        String selectedName = names[choice - 1];
        player = SaveManager.loadPlayerByName(selectedName);
    }

    private void mainLoop() {
        boolean running = true;
        while (running) {
            System.out.println("\n=========== 主菜单 ===========");
            System.out.println("1. 查看状态");
            System.out.println("2. 进入练功场");
            System.out.println("3. 寻找敌人战斗");
            System.out.println("4. 保存游戏");
            System.out.println("5. 切换账号（读档）");
            System.out.println("6. 开启新游戏"); // 新加的“开启新游戏”
            System.out.println("7. 退出游戏");
            System.out.print("请选择: ");

            int choice = readInt(1, 7);
            switch (choice) {
                case 1:
                    player.showStatus();
                    break;
                case 2:
                    PracticeScene.enter(player, in);
                    break;
                case 3:
                    startBattle();
                    break;
                case 4:
                    SaveManager.savePlayer(player);
                    break;
                case 5:
                    loadExistingAccount();
                    if (player == null) {
                        System.out.println("没有成功切换账号，保留当前角色。");
                    }
                    break;
                case 6:
                    newGame(); // 切换新游戏功能
                    break;
                case 7:
                    running = false;
                    System.out.println("再见，" + player.name + "！");
                    break;
            }
        }
    }

    private void startBattle() {
        NPC npc = NPC.generateForPlayer(player, rand);
        Battle battle = new Battle(player, npc);
        battle.fight(in);
    }

    private int readInt(int min, int max) {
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
