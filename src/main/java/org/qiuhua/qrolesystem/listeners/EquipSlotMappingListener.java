package org.qiuhua.qrolesystem.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.RoleEquipUpdateEvent;
import org.qiuhua.qrolesystem.api.event.RoleSwitchAfterEvents;
import org.qiuhua.qrolesystem.api.event.RoleSwitchBeforeEvents;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.modules.role.SlotData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;
import priv.seventeen.artist.arcartx.util.ItemStackUtils;

import java.util.ArrayList;
import java.util.List;

public class EquipSlotMappingListener implements Listener {

    public static void register() {
        if(PluginConfig.equipSlotMapping.getEnable()) {
            Bukkit.getPluginManager().registerEvents(new EquipSlotMappingListener(), Main.plugin);
            Main.plugin.getLogger().info("已启用槽位映射");
        }
    }


    /**
     * 玩家进服事件 设置默认占位物品
     * @param event 事件对象
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, ()->{
            ItemStack fillItem = PluginConfig.equipSlotMapping.getFillItem();
            if(fillItem == null) return;
            PluginConfig.equipSlotMapping.getMap().values().forEach(slotId -> {
                player.getInventory().setItem(slotId, fillItem);
            });
        });
    }


    /**
     * 玩家将物品切换到副手事件 用来避免玩家移动武器
     * @param event
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event){
        //如果主手或者副手设置了槽位 那就不给切换
        if(PluginConfig.equipSlotMapping.getMap().containsKey("QRoleSystemMainHand") || PluginConfig.equipSlotMapping.getMap().containsKey("QRoleSystemOffHand") ){
            event.setCancelled(true);
        }

    }




    /**
     * 玩家与实体交互事件
     * @param event
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteractEntityEvent(PlayerInteractEntityEvent event){
        EntityType entityType = event.getRightClicked().getType();
        //如果是和展示框交互 并且是用的不可交互的物品 还有盔甲架
        if(entityType == EntityType.ITEM_FRAME || entityType == EntityType.GLOW_ITEM_FRAME || entityType == EntityType.ARMOR_STAND){
            //如果主手或者副手设置了槽位 那就取消事件
            if(PluginConfig.equipSlotMapping.getMap().containsValue(event.getPlayer().getInventory().getHeldItemSlot())){
                event.setCancelled(true);
            }
        }
    }

    /**
     * 玩家丢弃物品事件
     * @param event
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDropItemEvent(PlayerDropItemEvent event){
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
        if(item.isSimilar(PluginConfig.equipSlotMapping.getFillItem())){
            event.setCancelled(true);
            return;
        }

        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        if (checkRoleEquipItem(roleData, item)) {
            event.setCancelled(true);
            return;
        }
    }


    /**
     * 物品栏点击事件
     * @param event
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClickEvent(InventoryClickEvent event){
        Player player = (Player) event.getWhoClicked();
        if(event.getClickedInventory() == event.getWhoClicked().getInventory()){
            if(PluginConfig.equipSlotMapping.getMap().containsValue(event.getHotbarButton()) || (PluginConfig.equipSlotMapping.getMap().containsValue(event.getSlot()))){
                event.setCancelled(true);
                return;
            }
        }
    }


    /**
     * 玩家切换角色之后
     * @param events
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRoleSwitchAfterEvents(RoleSwitchAfterEvents events){
        RoleData roleData = events.getAfter();
        Player player = events.getPlayer();
        ItemStack fillItem = PluginConfig.equipSlotMapping.getFillItem();
        if(roleData == null){
            if(fillItem == null) return;
            PluginConfig.equipSlotMapping.getMap().values().forEach(slotId -> {
                player.getInventory().setItem(slotId, fillItem);
            });

        }else {
            List<String> lore = new ArrayList<>();
            PluginConfig.equipSlotMapping.getMap().forEach((equip, slotId) -> {
                SlotData slotData = roleData.getEquipMap().get(equip);
                if(slotData != null){
                    if(slotData.getItemStack() == null){
                        player.getInventory().setItem(slotId, fillItem);
                    }else {
                        ItemStack itemStack = slotData.getItemStack().clone();
                        if(PluginConfig.equipSlotMapping.getRemoveLore()){
                            ItemMeta itemMeta = itemStack.getItemMeta();
                            itemMeta.setLore(lore);
                            itemStack.setItemMeta(itemMeta);
                        }
                        player.getInventory().setItem(slotId, itemStack);
                    }
                }
            });

        }

    }


    /**
     * 在玩家调整装备的时候更新映射
     * @param event
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRoleEquipUpdateEvent(RoleEquipUpdateEvent event){
        if(event.isCancelled()) return;
        Player player = event.getPlayer();
        RoleData roleData = event.getRoleData();
        if(PlayerDataManager.getPlayerData(player).getUseRoleData() != roleData) return;
        SlotData slotData = event.getSlot();
        if (slotData == null) return;
        if(PluginConfig.equipSlotMapping.getMap().containsKey(slotData.getSlotId())){
            Integer slotId = PluginConfig.equipSlotMapping.getMap().get(slotData.getSlotId());
            if(event.getIsPut()){
                if(event.getItemStack() != null){
                    ItemStack itemStack = event.getItemStack().clone();
                    if(PluginConfig.equipSlotMapping.getRemoveLore()){
                        List<String> lore = new ArrayList<>();
                        ItemMeta itemMeta = itemStack.getItemMeta();
                        itemMeta.setLore(lore);
                        itemStack.setItemMeta(itemMeta);
                    }
                    player.getInventory().setItem(slotId, itemStack);
                }
            }else {
                player.getInventory().setItem(slotId, PluginConfig.equipSlotMapping.getFillItem());
            }

        }



    }




    /**
     * 对比角色数据指定槽位上的物品
     * @param roleData
     * @param itemStack
     * @return
     */
    public static Boolean checkRoleEquipItem(RoleData roleData, ItemStack itemStack){
        boolean a = true;
        for (String slotId : PluginConfig.equipSlotMapping.getMap().keySet()) {
            SlotData slotData = roleData.getEquipMap().get(slotId);
            if(slotData == null || slotData.getItemStack() == null) continue;
            ItemStack slotItem = slotData.getItemStack().clone();
            if(PluginConfig.equipSlotMapping.getRemoveLore()){
                List<String> lore = new ArrayList<>();
                ItemMeta itemMeta = slotItem.getItemMeta();
                itemMeta.setLore(lore);
                slotItem.setItemMeta(itemMeta);
            }
            a = slotItem.isSimilar(itemStack);
        }
        return a;
    }














}
