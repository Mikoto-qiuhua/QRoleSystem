package org.qiuhua.qrolesystem.file;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.hook.attributesystem.AttributeParser;
import org.qiuhua.qrolesystem.modules.suit.Suit;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;

public class FileManager {

    public static Boolean deBug;

    public static FileConfiguration config;

    public static FileConfiguration suit;

    public static YamlConfiguration ui;

    public static YamlConfiguration hud;

    public static final ConcurrentHashMap<String, FileConfiguration> roleFileConfiguration = new ConcurrentHashMap<>();

    public static final ConcurrentHashMap<String, FileConfiguration> skillFileConfiguration = new ConcurrentHashMap<>();

    private static final File roleFolder = new File(Main.plugin.getDataFolder(), "Role");

    private static final File skillFolder = new File(Main.plugin.getDataFolder(), "Skill");

    //重新加载全部文件
    public static void reload() {
        config = loadFile(new File(Main.plugin.getDataFolder (),"Config.yml"));
        ui = loadFile(new File(Main.plugin.getDataFolder(), "Ui.yml"));
        suit = loadFile(new File(Main.plugin.getDataFolder (),"Suit.yml"));
        hud = loadFile(new File(Main.plugin.getDataFolder(), "HUD.yml"));
        PluginConfig.reload(config);
        AttributeParser.reload(config);
        deBug = config.getBoolean("Debug", false);
        roleFileConfiguration.clear();
        skillFileConfiguration.clear();
        loadSkillFiles(skillFolder);
        loadRoleFiles(roleFolder);
        Suit.register();
    }




    /**
     * 加载skill文件夹中的yml
     * @param folder
     */
    public static void loadSkillFiles(File folder){
        // 检查文件夹是否存在且是一个文件夹
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            // 遍历文件夹中的所有文件和文件夹
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        // 如果是文件夹，则递归调用该方法，传入文件夹作为参数
                        loadSkillFiles(file);
                    } else if (file.isFile() && file.getName().endsWith(".yml")) {
                        // 检查文件是否是一个文件且以 .yml 结尾
                        // 加载文件的配置
                        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                        String fileName = file.getName().replace(".yml", "");
                        // 将加载的配置存入 Map 中，键为文件名（去除 .yml 后缀），值为配置对象
                        skillFileConfiguration.put(fileName, config);
                    }
                }
            }
        }
    }

    /**
     * 加载role文件夹中的yml
     * @param folder
     */
    public static void loadRoleFiles(File folder){
        // 检查文件夹是否存在且是一个文件夹
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            // 遍历文件夹中的所有文件和文件夹
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        // 如果是文件夹，则递归调用该方法，传入文件夹作为参数
                        loadRoleFiles(file);
                    } else if (file.isFile() && file.getName().endsWith(".yml")) {
                        // 检查文件是否是一个文件且以 .yml 结尾
                        // 加载文件的配置
                        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                        String fileName = file.getName().replace(".yml", "");
                        // 将加载的配置存入 Map 中，键为文件名（去除 .yml 后缀），值为配置对象
                        roleFileConfiguration.put(fileName, config);
                    }
                }
            }
        }
        Main.plugin.getLogger().info("已加载角色配置 " + roleFileConfiguration.size() + " 个");
    }

    /**
     * 创建配置文件
     */
    public static void saveAllConfig(){
        //创建一个插件文件夹路径为基础的 并追加下一层。所以此时的文件应该是Config.yml
        //exists 代表是否存在
        if (!(new File(Main.plugin.getDataFolder() ,"Config.yml").exists())){
            Main.plugin.saveResource("Config.yml", false);
        }
        if (!(new File(Main.plugin.getDataFolder() ,"Suit.yml").exists())){
            Main.plugin.saveResource("Suit.yml", false);
        }
        if (!(new File(Main.plugin.getDataFolder() ,"Ui.yml").exists())){
            Main.plugin.saveResource("Ui.yml", false);
        }

        if (!(new File(Main.plugin.getDataFolder() ,"HUD.yml").exists())){
            Main.plugin.saveResource("HUD.yml", false);
        }
        //如果文件夹不在 才生成
        if (!(new File (Main.plugin.getDataFolder() ,"Role").exists())){
            Main.plugin.saveResource("Role/示例角色.yml", false);
        }
        if (!(new File (Main.plugin.getDataFolder() ,"Skill").exists())){
            Main.plugin.saveResource("Skill/示例角色技能-普通攻击.yml", false);
        }
    }

    public static YamlConfiguration loadFile (File file)
    {
        return YamlConfiguration.loadConfiguration(file);
    }

}
