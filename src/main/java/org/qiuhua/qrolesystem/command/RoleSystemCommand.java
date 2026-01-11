package org.qiuhua.qrolesystem.command;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.modules.ui.RoleSystemUiHandler;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.ArrayList;
import java.util.List;

public class RoleSystemCommand implements CommandExecutor, TabExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        switch (strings[0]){
            case "reload":
                if(commandSender.hasPermission("rolesystem.reload")){
                    Main.plugin.reloadConfig();
                }
                break;
            case "open":
                if(commandSender instanceof Player player && strings.length == 1){
                    RoleSystemUiHandler.open(player);
                }else if (commandSender instanceof ConsoleCommandSender && strings.length == 2){
                    Player player = Bukkit.getPlayer(strings[1]);
                    if(player != null){
                        RoleSystemUiHandler.open(player);
                    }
                }
                break;
            case "exp":
                if (commandSender.hasPermission("rolesystem.exp") && strings.length == 4){
                    Player player = Bukkit.getPlayer(strings[1]);
                    Integer exp = Integer.valueOf(strings[2]);
                    String roleId = strings[3];
                    if(player != null){
                        PlayerData playerData = PlayerDataManager.getPlayerData(player);
                        if(playerData.getIsUnlocked()){
                            playerData.addExp(roleId, exp);
                        }
                    }
                }
                break;
            case "skillPoints":
                if (commandSender.hasPermission("rolesystem.skillpoints") && strings.length == 4){
                    Player player = Bukkit.getPlayer(strings[1]);
                    Integer skillPoints = Integer.valueOf(strings[2]);
                    String roleId = strings[3];
                    if(player != null){
                        PlayerData playerData = PlayerDataManager.getPlayerData(player);
                        if(playerData.getIsUnlocked()){
                            playerData.addSkillPoints(roleId, skillPoints);
                        }
                    }
                }


        }

        return true;
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if(commandSender instanceof Player player){
            List<String> result = new ArrayList<>();
            if(strings.length == 1){
                if (player.hasPermission("rolesystem.reload")){
                    result.add("reload");
                }
                result.add("open");
                if (player.hasPermission("rolesystem.exp")){
                    result.add("exp");
                }
                if (player.hasPermission("rolesystem.skillpoints")){
                    result.add("skillPoints");
                }
                return result;
            }
            if(strings.length == 3){
                if (player.hasPermission("rolesystem.exp") && strings[0].equalsIgnoreCase("exp")){
                    result.add("经验值");
                }
                if (player.hasPermission("rolesystem.skillpoints") && strings[0].equalsIgnoreCase("skillPoints")){
                    result.add("技能点数");
                }
                return result;
            }
            if(strings.length == 4){
                if (player.hasPermission("rolesystem.exp") && strings[0].equalsIgnoreCase("exp")){
                    result.addAll(FileManager.roleFileConfiguration.keySet());
                }
                if (player.hasPermission("rolesystem.skillpoints") && strings[0].equalsIgnoreCase("skillPoints")){
                    result.addAll(FileManager.roleFileConfiguration.keySet());
                }
                return result;
            }

        }
        return null;
    }
}
