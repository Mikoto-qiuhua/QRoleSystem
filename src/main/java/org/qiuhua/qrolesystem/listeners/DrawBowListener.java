package org.qiuhua.qrolesystem.listeners;

import net.minecraft.server.level.EntityPlayer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_20_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.qiuhua.qrolesystem.Main;
import org.qiuhua.qrolesystem.api.event.BowForceEvent;
import org.qiuhua.qrolesystem.file.PluginConfig;
import org.qiuhua.qrolesystem.modules.role.RoleData;
import org.qiuhua.qrolesystem.playerdata.PlayerData;
import org.qiuhua.qrolesystem.playerdata.PlayerDataManager;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DrawBowListener implements Listener {

    private static final ConcurrentHashMap<UUID, Long> startShoot = new ConcurrentHashMap<>();

    public static void register() {
        if(PluginConfig.drawBow.isEnable()){
            Bukkit.getPluginManager().registerEvents(new DrawBowListener(), Main.plugin);
            Main.plugin.getLogger().info("已启用拉弓无需箭矢");
        }
    }


    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteractEvent(PlayerInteractEvent event){
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        PlayerData playerData = PlayerDataManager.getPlayerData(player);
        RoleData roleData = playerData.getUseRoleData();
        if(roleData == null) return;
        //如果启用了拿武器才能放技能
        if(PluginConfig.skillRelease.isUseArms()){
            //当前手持槽位不对
            if(PluginConfig.equipSlotMapping.getMap().get("QRoleSystemMainHand") != player.getInventory().getHeldItemSlot()){
                return;
            }
            //或者当前主手物品是null
            if(roleData.getEquipMap().get("QRoleSystemMainHand").getItemStack() == null){
                return;
            }
        }
        //右键
        if((event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)
                || event.getHand() != EquipmentSlot.HAND
                || event.getItem() == null
                || (event.getItem().getType() != Material.BOW
                && event.getItem().getType() != Material.CROSSBOW)
        ) return;
        CraftPlayer craftPlayer = (CraftPlayer) player;
        EntityPlayer nmsPlayer = craftPlayer.getHandle();
        nmsPlayer.fO().d = true;
        startShoot.put(player.getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityShootBowEvent(EntityShootBowEvent event){
        if(event.getEntity() instanceof Player player){
            if (player.getGameMode() == GameMode.CREATIVE) {
                return;
            }

            CraftPlayer craftPlayer = (CraftPlayer) player;
            EntityPlayer nmsPlayer = craftPlayer.getHandle();
            if(event.getBow().getType() != Material.BOW && event.getBow().getType() != Material.CROSSBOW){
                nmsPlayer.fO().d = false;
                return;
            }
            nmsPlayer.fO().d = false;
            if(startShoot.containsKey(player.getUniqueId())){
                double force = (System.currentTimeMillis() - startShoot.get(player.getUniqueId())) / 1000.0;
                startShoot.remove(player.getUniqueId());
                double maxForce = PluginConfig.drawBow.getMaxForce();
                if(force > maxForce){
                    force = maxForce;
                }
                BowForceEvent bowForceEvent = new BowForceEvent(player, force);
                Bukkit.getServer().getPluginManager().callEvent(bowForceEvent);
                Main.log("本次蓄力拉弓值 -> " + bowForceEvent.getForce());
            }
        }
    }




    @EventHandler
    public void onPlayerQuitEvent(PlayerQuitEvent event){
        Player player = event.getPlayer();
        startShoot.remove(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerItemHeldEvent (PlayerItemHeldEvent event){
        Player player = event.getPlayer();
        if (startShoot.containsKey(player.getUniqueId())){
            CraftPlayer craftPlayer = (CraftPlayer) player;
            EntityPlayer nmsPlayer = craftPlayer.getHandle();
            //直接设置拉弓
            nmsPlayer.fO().d = false;
        }
    }



}
