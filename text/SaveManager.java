package text;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.Arrays;

public class SaveManager {

    // 改成 saves.dat，用来保存「账号名 -> Player」的 Map
    private static final String SAVE_FILE = "saves.dat";

    @SuppressWarnings("unchecked")
    private static Map<String, Player> loadAllInternal() {
        File f = new File(SAVE_FILE);
        if (!f.exists()) {
            return new HashMap<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof Map) {
                return (Map<String, Player>) obj;
            } else {
                System.out.println("存档文件格式不正确，将忽略旧存档。");
                return new HashMap<>();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("读取存档列表失败：" + e.getMessage());
            return new HashMap<>();
        }
    }

    private static void saveAllInternal(Map<String, Player> map) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(map);
        }
    }

    /** 判断某个名字的账号是否已经存在 */
    public static boolean exists(String name) {
        Map<String, Player> map = loadAllInternal();
        return map.containsKey(name);
    }

    /** 保存/更新某个账号 */
    public static void savePlayer(Player p) {
        Map<String, Player> map = loadAllInternal();
        map.put(p.name, p);
        try {
            saveAllInternal(map);
            System.out.println("账号【" + p.name + "】保存成功。");
        } catch (IOException e) {
            System.out.println("保存失败：" + e.getMessage());
        }
    }

    /** 按名字加载账号 */
    public static Player loadPlayerByName(String name) {
        Map<String, Player> map = loadAllInternal();
        Player p = map.get(name);
        if (p == null) {
            System.out.println("没有找到名字为【" + name + "】的存档。");
        } else {
            System.out.println("加载账号【" + name + "】成功。");
        }
        return p;
    }

    /** 列出所有已有账号名（排序后返回） */
    public static String[] listAllPlayerNames() {
        Map<String, Player> map = loadAllInternal();
        Set<String> keys = map.keySet();
        String[] arr = keys.toArray(new String[0]);
        Arrays.sort(arr);
        return arr;
    }
}
