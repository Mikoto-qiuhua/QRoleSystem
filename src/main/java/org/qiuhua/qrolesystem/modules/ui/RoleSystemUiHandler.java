package org.qiuhua.qrolesystem.modules.ui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import org.bukkit.inventory.ItemStack;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.file.FileManager;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.role.SlotData;
import org.qiuhua.qrolesystem.modules.state.UnlockedState;
import org.qiuhua.qrolesystem.modules.state.UseState;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.api.ArcartXAPI;
import priv.seventeen.artist.arcartx.core.ui.adapter.ArcartXUI;
import priv.seventeen.artist.arcartx.core.ui.adapter.CallBackType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RoleSystemUiHandler {


    //界面配置对象
    public static ArcartXUI arcartXUI;


    /**
     * 在ax内注册ui以及回调函数
     */
    public static void registerUi(){
        arcartXUI = ArcartXAPI.getUIRegistry().register("RoleSystem:角色界面", FileManager.ui);
        arcartXUI.registerCallBack(CallBackType.CLOSE, callData -> {
            Player player = callData.player();
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            if(playerData.getTargetPlayerData() != null && player == playerData.getTargetPlayerData().getPlayer()){
                Main.log("玩家关闭自身界面 更新属性");
                RoleData roleData = playerData.getUseRoleData();
                if(roleData != null){
                    playerData.addRoleAttributeData(roleData);
                }
            }
            playerData.setCurrentLookRoleId(null);
            playerData.setTargetPlayerData(null);
        });



        //回调函数 包处理
        arcartXUI.registerCallBack(CallBackType.PACKET, callData -> {
            //包头
            String identifier = callData.identifier().toLowerCase();
            //数据合集
            List<String> data = callData.data();
            Player player = callData.player();
            UUID uuid = player.getUniqueId();
            //获取当前玩家查看的玩家数据 通常来说查看的数据也是玩家自己  但如果玩家查看的是他人数据 那playerdata则是他人的
            PlayerData playerData = PlayerDataManager.getPlayerData(player).getTargetPlayerData();
            if(data.isEmpty() || playerData == null) return;
            if(identifier.equalsIgnoreCase("rolesystem")){
                Main.log("[UI系统] " + "收到包 " + identifier + " | " + data);
                switch (data.get(0)){
                    //升级技能 只有操作的玩家和玩家数据是同一人才执行
                    case "upSkillLevel":
                        if(data.size() == 2 && player == playerData.getPlayer() && playerData.getIsUnlocked()){
                            String skillId = data.get(1);
                            //获取角色信息
                            RoleData roleData = playerData.getCurrentLookRoleData();
                            if(roleData != null && roleData.upSkillLevel(skillId)){
                                sendRoleSkillInfo(player, playerData, roleData.getRoleId());
                            }
                        }
                        break;
                    //降级技能 只有操作的玩家和玩家数据是同一人才执行
                    case "reduceSkillLevel":
                        if(data.size() == 2 && player == playerData.getPlayer() && playerData.getIsUnlocked()){
                            String skillId = data.get(1);
                            //获取角色信息
                            RoleData roleData = playerData.getCurrentLookRoleData();
                            if(roleData != null && roleData.reduceSkillLevel(skillId)){
                                sendRoleSkillInfo(player, playerData, roleData.getRoleId());
                            }
                        }
                        break;

                    //请求角色列表
                    case "getRoleList":
                        if(data.size() == 1 && playerData.getIsUnlocked()){
                            arcartXUI.sendPacket(player, "RoleSystemOpenPacket", getOpenPacket(playerData));
                        }
                        break;
                    //请求角色信息
                    case "getRoleInfo":
                        if(data.size() == 2 && playerData.getIsUnlocked()){
                            String roleId = data.get(1);
                            PlayerDataManager.getPlayerData(player).setCurrentLookRoleId(roleId);
                            sendRoleInfo(player, playerData, roleId);
                        }
                        break;
                    //当玩家点击槽位时 只有操作的玩家和玩家数据是同一人才执行
                    case "slotItem":
                        if(data.size() == 2 && player == playerData.getPlayer() && playerData.getIsUnlocked()){
                            String slotId = data.get(1);
                            //获取光标物品
                            ItemStack cursorItem = player.getItemOnCursor();
                            //获取角色信息
                            RoleData roleData = playerData.getCurrentLookRoleData();
                            if(roleData == null) break;
                            SlotData slotData = roleData.getEquipMap().get(slotId);
                            if(slotData == null) break;
                            ItemStack slotItem = slotData.getItemStack();
                            //如果槽位上没物品 并且光标上的物品不是空气
                            if(slotItem == null && cursorItem.getType() != Material.AIR){
                                //尝试放入物品 如果放入成功 那就清理光标物品
                                if(roleData.putEquipItem(cursorItem, slotId)){
                                    player.setItemOnCursor(null);
                                    sendRoleEquipInfo(player, playerData, roleData.getRoleId(), slotId);
                                    Main.log("清理光标物品");
                                }
                                //如果槽位上有物品
                            }else if (slotItem != null && cursorItem.getType() != Material.AIR){
                                //尝试放入物品 如果放入成功 那就替换槽位物品
                                if(roleData.putEquipItem(cursorItem, slotId)){
                                    player.setItemOnCursor(slotItem);
                                    sendRoleEquipInfo(player, playerData, roleData.getRoleId(), slotId);
                                    Main.log("替换光标物品");
                                }
                                //如果槽位上有物品 光标上没物品
                            }else if(slotItem != null && cursorItem.getType() == Material.AIR){
                                ItemStack itemStack = roleData.takeEquipItem(slotId);
                                if(itemStack != null){
                                    player.setItemOnCursor(itemStack);
                                    sendRoleEquipInfo(player, playerData, roleData.getRoleId(), slotId);
                                    Main.log("添加光标物品");
                                }

                            }

                        }
                        break;
                    //只有操作的玩家和玩家数据是同一人才执行 将当前查看的角色放到使用列表
                    case "useRole":
                        if(data.size() == 1 && player == playerData.getPlayer() && playerData.getIsUnlocked()){
                            //获取角色信息
                            RoleData roleData = playerData.getCurrentLookRoleData();
                            if(roleData == null) return;
                            if(roleData.getUseState() == UseState.Activate){
                                playerData.removeUseRole(roleData.getRoleId());
                            }else {
                                playerData.addUseRole(roleData.getRoleId());
                            }
                            sendRoleInfo(player, playerData, roleData.getRoleId());
                        }
                        break;

                }
            }

        });
        Main.plugin.getLogger().info("已注册角色界面UI | ID: RoleSystem:角色界面");
    }


    public static void open(Player player){
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        if(!playerData.getIsUnlocked()){
            Main.log("数据未加载完成");
            return;
        }
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
            arcartXUI.open(player, ()->{
                Main.log("玩家 " + player.getName() + " 查看了自己的角色信息");
                playerData.setTargetPlayerData(playerData);
                arcartXUI.sendPacket(player, "RoleSystemOpenPacket", getOpenPacket(playerData));
            });
        });
    }






    /**
     * 向玩家发送角色信息的包 包含内容
     * level 角色当前等级
     * levelMax 角色最大等级
     * levelExp 当前升级需要的经验
     * levelExpMax 当前升级需要的最大经验
     * health 当前角色生命值
     * healthMax 当前角色最大生命值
     * unlockedState 角色的解锁状态
     * useState 角色的使用状态
     * healthState 角色的健康状态
     * roleId 角色名称
     * testModel 是否是测试模式角色
     * equip 是当前装备的槽位信息 key是槽位id  value是一个map
     *    包含的信息
     *    use 是否可以使用 true/false
     *    condition 物品条件列表
     * attribute 当前角色的属性情况 包含角色自身提供以及装备上面的 key是捕获的属性id value是属性值 注意这里不是数字而是字符串 因为有百分号存在
     * suit 当前的套装合集 key是套装名称 value是套装数量
     * @param player
     * @param playerData
     * @param roleId
     */
    public static void sendRoleInfo(Player player, PlayerData playerData, String roleId){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            RoleData roleData = playerData.getRoleDataMap().get(roleId);
            if(roleData == null) return;
            Map<String, Object> packet = new HashMap<>(roleData.getPacket());
            //清理槽位缓存
            ArcartXAPI.getEntityManager().getPlayer(player).removeSlotItemStackOnlyClient("QRoleSystemOther_", true);
            ArcartXAPI.getEntityManager().getPlayer(player).removeSlotItemStackOnlyClient("QRoleSystemMainHand", false);
            ArcartXAPI.getEntityManager().getPlayer(player).removeSlotItemStackOnlyClient("QRoleSystemOffHand", false);

            packet.put("level", roleData.getLevel().toString());
            packet.put("levelMax", roleData.getLevelExpDataMap().lastKey().toString());
            packet.put("levelExp", roleData.getExp().toString());
            packet.put("levelExpMax", roleData.getExpMax().toString());

            packet.put("health", roleData.getCurrentHealth().toString());
            packet.put("healthMax", roleData.getMaxHealth().toString());
            packet.put("unlockedState", roleData.getUnlockedState().toString());
            packet.put("useState", roleData.getUseState().toString());
            packet.put("healthState", roleData.getHealthState().toString());
            packet.put("roleId", roleData.getRoleId());
            packet.put("testModel", roleData.getTestModel());
            packet.put("skillPoints", roleData.getSkillPoints());

            //这里开始是获取equip数据包 顺带发送槽位数据
            Map<String, Object> equip = new HashMap<>();
            roleData.getEquipMap().forEach((s, slotData) -> {
                Map<String, Object> map = new HashMap<>();
                Boolean use = slotData.checkCondition(playerData.getPlayer());
                if(roleData.getUnlockedState() == UnlockedState.NotUnlocked){
                    use = false;
                }
                List<String> itemCondition = slotData.getItemCondition();
                map.put("use", use);
                map.put("condition", itemCondition);
                equip.put(s, map);
                ItemStack itemStack = slotData.getItemStack();
                if(itemStack != null){
                    //这里顺带发送槽位信息
                    ArcartXAPI.getEntityManager().getPlayer(player).setSlotItemStackOnlyClient(s, itemStack);
                }

            });
            packet.put("equip", equip);

            //处理角色属性map
            Map<String, String> roleAttributesMap = roleData.getRoleAttributesMap();
            packet.put("attribute", roleAttributesMap);

            //处理套装map
            Map<String, Integer> suitMap = roleData.getEquipSuit();
            packet.put("suit", suitMap);

            //处理角色技能
            Map<String, Object> skill = new HashMap<>();
            roleData.getSkillMap().forEach((skillId, roleSkillData) -> {
                skill.put(skillId, roleSkillData.getPacket(player));

            });
            packet.put("skill", skill);
            arcartXUI.sendPacket(player, "RoleSystemRoleInfoPacket", packet);

        });



    }


    /**
     * 仅包含装备变动发送的数据
     * @param player
     * @param playerData
     * @param roleId
     * @param slotId
     */
    public static void sendRoleEquipInfo(Player player, PlayerData playerData, String roleId, String slotId){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            RoleData roleData = playerData.getRoleDataMap().get(roleId);
            if(roleData == null) return;
            SlotData slotData = roleData.getEquipMap().get(slotId);
            if(slotData == null) return;
            //清理这个装备的缓存
            ArcartXAPI.getEntityManager().getPlayer(player).removeSlotItemStackOnlyClient(slotId, false);
            //重新发送装备
            ItemStack itemStack = slotData.getItemStack();
            if(itemStack != null){
                ArcartXAPI.getEntityManager().getPlayer(player).setSlotItemStackOnlyClient(slotId, itemStack);
            }

            Map<String, Object> packet = new HashMap<>();
            //处理角色属性map
            Map<String, String> roleAttributesMap = roleData.getRoleAttributesMap();
            packet.put("attribute", roleAttributesMap);

            //处理套装map
            Map<String, Integer> suitMap = roleData.getEquipSuit();
            packet.put("suit", suitMap);

            arcartXUI.sendPacket(player, "RoleSystemRoleEquipInfoPacket", packet);
        });

    }


    /**
     * 仅发送这个角色的技能信息
     * @param player
     * @param playerData
     * @param roleId
     */
    public static void sendRoleSkillInfo(Player player, PlayerData playerData, String roleId){
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()-> {
            RoleData roleData = playerData.getRoleDataMap().get(roleId);
            if(roleData == null) return;
            Map<String, Object> packet = new HashMap<>();
            roleData.getSkillMap().forEach((skillId, roleSkillData) -> {
                packet.put(skillId, roleSkillData.getPacket(player));

            });
            arcartXUI.sendPacket(player, "RoleSystemRoleSkillInfoPacket", packet);
        });

    }


















    /**
     * 获取打开界面时发送的包 包含的内容 key为角色名称 value是另外一个map
     *  角色map内包含的内容
     *  level 角色当前等级
     *  levelMax 角色最大等级
     *  levelExp 当前升级需要的经验
     *  levelExpMax 当前升级需要的最大经验
     *  health 当前角色生命值
     *  healthMax 当前角色最大生命值
     *  unlockedState 角色的解锁状态
     *  useState 角色的使用状态
     *  healthState 角色的健康状态
     *  packet 角色配置里面的信息包
     *
     *
     * @param playerData
     */
    public static Map<String, Object> getOpenPacket(PlayerData playerData){
        Map<String, Object> packet = new HashMap<>();
        playerData.getRoleDataMap().forEach((id, roleData) -> {
            if(roleData.getHide() && !playerData.getPlayer().isOp()) return; //如果角色隐藏的并且玩家不是op 就不管他
            Map<String, Object> map = new HashMap<>();
            map.put("level", roleData.getLevel().toString());
            map.put("levelMax", roleData.getLevelExpDataMap().lastKey().toString());
            map.put("levelExp", roleData.getExp().toString());
            map.put("levelExpMax", roleData.getExpMax().toString());
            map.put("health", roleData.getCurrentHealth().toString());
            map.put("healthMax", roleData.getMaxHealth().toString());
            map.put("unlockedState", roleData.getUnlockedState().toString());
            map.put("useState", roleData.getUseState().toString());
            map.put("healthState", roleData.getHealthState().toString());
            map.putAll(roleData.getPacket());
            packet.put(id, map);
        });
        return packet;
    }





    /**
     * 重新加载ui
     */
    public static void reload(){
        ArcartXAPI.getUIRegistry().reload("RoleSystem:角色界面", FileManager.ui);
        Main.plugin.getLogger().info("重新加载角色界面UI | ID: RoleSystem:角色界面");
    }

}
