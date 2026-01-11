package org.qiuhua.qrolesystem;



import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.qiuhua.qrolesystem.command.RoleSystemCommand;
import org.qiuhua.qrolesystem.database.DatabaseManager;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.hook.*;
import org.qiuhua.qrolesystem.hook.MythicHook;
import org.qiuhua.qrolesystem.hook.itemsearchdeduction.ItemSearchDeduction;
import org.qiuhua.qrolesystem.hook.mythicmobs.AXModelBullet;
import org.qiuhua.qrolesystem.hook.mythicmobs.PlaceholderManager;
import org.qiuhua.qrolesystem.listeners.*;
import org.qiuhua.qrolesystem.modules.buff.BuffManager;
import org.qiuhua.qrolesystem.modules.condition.ConditionManager;
import org.qiuhua.qrolesystem.modules.condition.LoreCondition;
import org.qiuhua.qrolesystem.modules.condition.NameCondition;
import org.qiuhua.qrolesystem.modules.hud.HUDListener;
import org.qiuhua.qrolesystem.modules.hud.RoleSystemHUDHandler;
import org.qiuhua.qrolesystem.modules.skill.SkillDataManager;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;



public class Main extends JavaPlugin {
    public static Main plugin;
    //启动时运行
    @Override
    public void onEnable(){
        plugin = this;
        FileManager.saveAllConfig();
        FileManager.reload();

        RoleSystemUiHandler.registerUi();
        RoleSystemHUDHandler.registerUi();
        AttributeHook.register();
        EconomyHook.register();
        KetherFactoryHook.register();
        NeigeItemsHook.register();
        PointsHook.register();
        SkillDataManager.register();
        ItemSearchDeduction.register();
        EquipSlotMappingListener.register();
        DrawBowListener.register();
        PlaceholderManager.register();
        BuffManager.init();
        MythicHook.registerAXModelBullet();

        ConditionManager.register("lore", new LoreCondition());
        ConditionManager.register("name", new NameCondition());

        DatabaseManager.load();
        DatabaseManager.createTables();
        DatabaseManager.autoSave();
        Bukkit.getPluginCommand("QRoleSystem").setExecutor(new RoleSystemCommand());
        //注册基础事件
        BasicListener.register();
        SkillCastListener.register();
        ButtonSwitchListener.register();
        HUDListener.register();


    }

    //关闭时运行
    @Override
    public void onDisable(){
        Bukkit.getOnlinePlayers().forEach(player -> {
            AttributeHook.attribute.removeAttribute(player, "RoleSystem_Role");
            BuffManager.clearBuff(player);
            AttributeHook.attribute.update(player);
            PlayerDataManager.removePlayerData(player);
        });
    }


    //执行重载命令时运行
    @Override
    public void reloadConfig(){
        FileManager.reload();
        SkillDataManager.register();
        RoleSystemUiHandler.reload();
        RoleSystemHUDHandler.reload();
        Bukkit.getOnlinePlayers().forEach(player -> {
            AttributeHook.attribute.removeAttribute(player, "RoleSystem_Role");
            BuffManager.clearBuff(player);
            AttributeHook.attribute.update(player);
            PlayerDataManager.removePlayerData(player);
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            PlayerDataManager.loadPlayerRoleData(player.getUniqueId());
            playerData.setIsUnlocked(true);
            Main.plugin.getLogger().info("玩家 " + player.getName() + " 数据重新加载完成");
        });


    }

    public static void log(String str){
        if(FileManager.deBug){
            Main.plugin.getLogger().info(str);
        }
    }

    public static void logError(String str){
        Main.plugin.getLogger().warning(str);
    }










}